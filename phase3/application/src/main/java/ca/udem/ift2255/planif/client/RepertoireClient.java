package ca.udem.ift2255.planif.client;

import ca.udem.ift2255.planif.modele.Cours;
import ca.udem.ift2255.planif.modele.Section;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Adaptateur vers l'API Planifium (B1, C-11 ; B2, RepertoireClient).
 *
 * <p>Panne gérée (E12) :</p>
 * <ul>
 *   <li>chaque requête a un délai de 5 secondes (H1, porté par {@link PlanifiumHttpClient}) ;</li>
 *   <li>une reprise est tentée avant d'abandonner l'appel direct ;</li>
 *   <li>en cas d'échec, le catalogue est relu dans une copie datée ;</li>
 *   <li>une copie de plus de 24 h est signalée « donnée périmée » (H2).</li>
 * </ul>
 */
public class RepertoireClient implements Repertoire {

    private static final String UTF8 = java.nio.charset.StandardCharsets.UTF_8.name();

    private final HttpCoursClient http;
    private final String baseUrl;
    private final Path fichierCopie;
    private final Clock clock;
    private final ObjectMapper mapper;
    private final int fraicheurHeures;

    /** Origine des données du dernier appel (Planifium ou copie datée). */
    private volatile SourceDonnees derniere = new SourceDonnees(false, null, false);

    public RepertoireClient(HttpCoursClient http, String baseUrl, Path fichierCopie,
                            Clock clock, ObjectMapper mapper, int fraicheurHeures) {
        this.http = http;
        this.baseUrl = baseUrl;
        this.fichierCopie = fichierCopie;
        this.clock = clock;
        this.mapper = mapper;
        this.fraicheurHeures = fraicheurHeures;
    }

    /** Deux tentatives d'un GET ; retourne le corps ou {@code null} si l'API est muette. */
    private String getAvecReprise(String url) {
        for (int tentative = 1; tentative <= 2; tentative++) {
            try {
                return http.get(url);
            } catch (IOException | InterruptedException e) {
                // panne : on retente une fois, puis on abandonne l'appel direct
                if (Thread.currentThread().isInterrupted()) {
                    Thread.currentThread().interrupt();
                    return null;
                }
            }
        }
        return null;
    }

    @Override
    public Catalogue obtenirCatalogue() {
        // Une copie fraîche (moins de 24 h) est servie sans toucher à l'API (H2).
        Catalogue copie = chargerCopie();
        if (copie != null && !copie.perimee()) {
            return copie;
        }

        // Pagination : l'API limite chaque page (jusqu'à 500 cours par requête).
        List<Cours> tous = new ArrayList<>();
        int skip = 0;
        while (true) {
            String json = getAvecReprise(baseUrl + "/courses?limit=500&skip=" + skip);
            if (json == null) break; // panne : on s'arrête, on complète avec la copie
            List<Cours> page = parseListeCours(json);
            tous.addAll(page);
            if (page.size() < 500) break; // dernière page atteinte
            skip += 500;
        }

        if (!tous.isEmpty()) {
            enregistrerCopie(tous);
            derniere = new SourceDonnees(false, LocalDateTime.now(clock), false);
            return new Catalogue(List.copyOf(tous), LocalDateTime.now(clock), false, false);
        }

        // Rabat sur la copie datée (H1, H2)
        if (copie != null) {
            derniere = new SourceDonnees(true, copie.dateCopie(), copie.perimee());
            return copie;
        }
        derniere = new SourceDonnees(true, null, true);
        return new Catalogue(List.of(), null, true, true);
    }

    @Override
    public Optional<Cours> obtenirCours(String sigle) {
        String code = sigle == null ? "" : sigle.trim().toUpperCase();
        if (code.isEmpty()) return Optional.empty();
        String json = getAvecReprise(baseUrl + "/courses/" + code);
        if (json != null) {
            Cours cours = parseCours(premierNoeud(json));
            if (cours != null) {
                derniere = new SourceDonnees(false, LocalDateTime.now(clock), false);
                enregistrerCoursDansCopie(cours);
                return Optional.of(cours);
            }
            return Optional.empty();
        }
        // Rabat sur la copie datée
        Catalogue copie = chargerCopie();
        if (copie != null) {
            derniere = new SourceDonnees(true, copie.dateCopie(), copie.perimee());
            return copie.cours().stream()
                    .filter(c -> c.code().equalsIgnoreCase(code))
                    .findFirst();
        }
        return Optional.empty();
    }

    @Override
    public List<Cours> rechercherParNom(String terme) {
        if (terme == null || terme.isBlank()) return List.of();
        String json = getAvecReprise(baseUrl + "/courses?name=" + encoder(terme));
        if (json != null) {
            derniere = new SourceDonnees(false, LocalDateTime.now(clock), false);
            return parseListeCours(json);
        }
        Catalogue copie = chargerCopie();
        if (copie != null) {
            derniere = new SourceDonnees(true, copie.dateCopie(), copie.perimee());
            String cible = terme.toLowerCase();
            return copie.cours().stream()
                    .filter(c -> c.titre().toLowerCase().contains(cible))
                    .toList();
        }
        return List.of();
    }

    @Override
    public List<Section> obtenirHoraire(String sigle, String session) {
        String url = baseUrl + "/courses/" + sigle
                + "?include_schedule=true&schedule_semester=" + session;
        String json = getAvecReprise(url);
        if (json == null) {
            // On conserve la source du dernier appel (ex. la copie déjà signalée par obtenirCours).
            return List.of();
        }
        derniere = new SourceDonnees(false, LocalDateTime.now(clock), false);
        return parseHoraire(json, sigle, session);
    }

    @Override
    public SourceDonnees derniereSource() {
        return derniere;
    }

    private static String encoder(String valeur) {
        return URLEncoder.encode(valeur, StandardCharsets.UTF_8);
    }

    // ---------------------------------------------------------------------
    // Parsing du JSON de Planifium (Jackson)
    // ---------------------------------------------------------------------

    private JsonNode premierNoeud(String json) {
        try {
            return mapper.readTree(json);
        } catch (IOException e) {
            return null;
        }
    }

    private List<Cours> parseListeCours(String json) {
        List<Cours> cours = new ArrayList<>();
        try {
            JsonNode noeud = mapper.readTree(json);
            if (noeud.isArray()) {
                for (JsonNode n : noeud) {
                    Cours c = parseCours(n);
                    if (c != null) cours.add(c);
                }
            } else {
                Cours c = parseCours(noeud);
                if (c != null) cours.add(c);
            }
        } catch (IOException e) {
            // JSON illisible : catalogue vide plutôt qu'une erreur
        }
        return cours;
    }

    private Cours parseCours(JsonNode n) {
        if (n == null || !n.hasNonNull("id")) return null;
        String code = n.get("id").asText();
        String titre = n.path("name").asText("");
        int credits = n.path("credits").asInt(0);
        String description = n.path("description").asText("");
        List<String> prealables = null;
        if (n.has("prerequisite_courses") && !n.get("prerequisite_courses").isNull()) {
            prealables = new ArrayList<>();
            for (JsonNode p : n.get("prerequisite_courses")) {
                prealables.add(p.asText());
            }
        }
        return new Cours(code, titre, credits, prealables, description);
    }

    private List<Section> parseHoraire(String json, String sigle, String session) {
        List<Section> sections = new ArrayList<>();
        Cours cours = parseCours(premierNoeud(json));
        JsonNode racine = premierNoeud(json);
        if (racine == null || !racine.has("schedules") || racine.get("schedules").isNull()) {
            return sections;
        }
        for (JsonNode horaire : racine.get("schedules")) {
            JsonNode listeSections = horaire.get("sections");
            if (listeSections == null || !listeSections.isArray()) continue;
            for (JsonNode section : listeSections) {
                String nomSection = section.path("name").asText("");
                int places = section.path("capacity").asInt(0);
                int inscrits = section.path("enrolled").asInt(0);
                JsonNode meetings = section.get("meetings");
                if (meetings == null || !meetings.isArray()) continue;
                for (JsonNode meeting : meetings) {
                    DayOfWeek jour = jourDepuis(meeting);
                    String debut = meeting.path("start_time").asText("");
                    String fin = meeting.path("end_time").asText("");
                    if (jour == null || debut.isEmpty() || fin.isEmpty()) continue;
                    String kind = meeting.path("kind").asText("C");
                    String local = localDepuis(meeting);
                    String id = section.path("id").asText(nomSection) + "-" + kind;
                    sections.add(new Section(id, cours, session, jour,
                            LocalTime.parse(debut), LocalTime.parse(fin),
                            kind, local, places, inscrits));
                }
            }
        }
        return sections;
    }

    private DayOfWeek jourDepuis(JsonNode meeting) {
        if (meeting.hasNonNull("weekday")) {
            int wd = meeting.get("weekday").asInt(0);
            if (wd >= 1 && wd <= 7) return DayOfWeek.of(wd);
        }
        String jour = meeting.path("day").asText("");
        return switch (jour) {
            case "Lu" -> DayOfWeek.MONDAY;
            case "Ma" -> DayOfWeek.TUESDAY;
            case "Me" -> DayOfWeek.WEDNESDAY;
            case "Je" -> DayOfWeek.THURSDAY;
            case "Ve" -> DayOfWeek.FRIDAY;
            case "Sa" -> DayOfWeek.SATURDAY;
            case "Di" -> DayOfWeek.SUNDAY;
            default -> null;
        };
    }

    private String localDepuis(JsonNode meeting) {
        JsonNode periods = meeting.get("periods");
        if (periods == null || !periods.isArray() || periods.isEmpty()) return "";
        JsonNode location = periods.get(0).get("location");
        if (location == null) return "";
        String building = location.path("building").asText("");
        String room = location.path("room").asText("");
        return (building.isBlank() ? "" : building + " ") + room;
    }

    // ---------------------------------------------------------------------
    // Copie datée du catalogue
    // ---------------------------------------------------------------------

    /** Ajoute (ou remplace) un cours dans la copie datée, sans toucher aux autres. */
    private void enregistrerCoursDansCopie(Cours cours) {
        List<Cours> existants = new ArrayList<>();
        Catalogue copie = chargerCopie();
        if (copie != null) {
            existants.addAll(copie.cours());
        }
        existants.removeIf(c -> c.code().equalsIgnoreCase(cours.code()));
        existants.add(cours);
        enregistrerCopie(existants);
    }

    private void enregistrerCopie(List<Cours> cours) {
        try {
            ObjectNode racine = mapper.createObjectNode();
            racine.put("dateCopie", LocalDateTime.now(clock).toString());
            ArrayNode arr = racine.putArray("cours");
            for (Cours c : cours) {
                arr.add(coursVersJson(c));
            }
            if (fichierCopie.getParent() != null) {
                Files.createDirectories(fichierCopie.getParent());
            }
            Files.writeString(fichierCopie, mapper.writerWithDefaultPrettyPrinter().writeValueAsString(racine));
        } catch (IOException e) {
            // la copie n'a pas pu être écrite : on continue sans elle
        }
    }

    private ObjectNode coursVersJson(Cours c) {
        ObjectNode n = mapper.createObjectNode();
        n.put("id", c.code());
        n.put("name", c.titre());
        n.put("credits", c.credits());
        n.put("description", c.description());
        if (c.prealables() == null) {
            n.putNull("prerequisite_courses");
        } else {
            ArrayNode arr = n.putArray("prerequisite_courses");
            c.prealables().forEach(arr::add);
        }
        return n;
    }

    private Catalogue chargerCopie() {
        if (!Files.exists(fichierCopie)) return null;
        try {
            JsonNode racine = mapper.readTree(Files.readString(fichierCopie, java.nio.charset.StandardCharsets.UTF_8));
            List<Cours> cours = new ArrayList<>();
            if (racine.has("cours") && racine.get("cours").isArray()) {
                for (JsonNode n : racine.get("cours")) {
                    Cours c = parseCours(n);
                    if (c != null) cours.add(c);
                }
            }
            LocalDateTime dateCopie = racine.hasNonNull("dateCopie")
                    ? LocalDateTime.parse(racine.get("dateCopie").asText())
                    : LocalDateTime.MIN;
            boolean perimee = dateCopie.plusHours(fraicheurHeures).isBefore(LocalDateTime.now(clock));
            return new Catalogue(cours, dateCopie, perimee, true);
        } catch (IOException | RuntimeException e) {
            return null;
        }
    }
}
