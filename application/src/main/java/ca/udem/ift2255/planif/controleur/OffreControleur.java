package ca.udem.ift2255.planif.controleur;

import ca.udem.ift2255.planif.client.SourceDonnees;
import ca.udem.ift2255.planif.controleur.dto.CoursResume;
import ca.udem.ift2255.planif.controleur.dto.FicheCours;
import ca.udem.ift2255.planif.controleur.dto.ResultatRecherche;
import ca.udem.ift2255.planif.controleur.dto.SectionHoraire;
import ca.udem.ift2255.planif.modele.Cours;
import ca.udem.ift2255.planif.modele.CoursOffert;
import ca.udem.ift2255.planif.modele.Section;
import ca.udem.ift2255.planif.modele.Session;
import ca.udem.ift2255.planif.service.OffreService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Expose le catalogue de l'offre et les demandes d'ajout d'offre (B1, C-02).
 * Cas imposé « Chercher un cours et voir son détail » (UC02, UC03).
 */
@RestController
@RequestMapping("/api")
public class OffreControleur {

    private static final DateTimeFormatter HORLOGE = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final OffreService offre;
    private final String sessionParDefaut;

    public OffreControleur(OffreService offre,
                           @Value("${planifium.session-par-defaut:A26}") String sessionParDefaut) {
        this.offre = offre;
        this.sessionParDefaut = sessionParDefaut;
    }

    /** Recherche de cours par sigle ou mot-clé (UC02). */
    @GetMapping("/cours")
    public ResultatRecherche rechercher(@RequestParam(value = "q", defaultValue = "") String q) {
        List<Cours> cours = offre.rechercherCours(q);
        SourceDonnees source = offre.derniereSource();
        return new ResultatRecherche(
                cours.stream().map(OffreControleur::resume).toList(),
                source.libelle(),
                source.dateCopie() == null ? null : source.dateCopie().format(HORLOGE),
                source.perimee());
    }

    /** Fiche d'un cours : préalables et horaires (UC03). 404 si le sigle est inconnu. */
    @GetMapping("/cours/{sigle}")
    public ResponseEntity<FicheCours> fiche(@PathVariable String sigle,
                                            @RequestParam(value = "session", required = false) String session) {
        String codeSession = session == null ? sessionParDefaut : session;
        Optional<Cours> resultat = offre.obtenirCours(sigle);
        if (resultat.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(null);
        }
        Cours cours = resultat.get();
        List<SectionHoraire> horaires = offre.obtenirHoraires(sigle, codeSession).stream()
                .map(OffreControleur::horaire)
                .toList();
        SourceDonnees source = offre.derniereSource();
        return ResponseEntity.ok(new FicheCours(
                cours.code(), cours.titre(), cours.credits(), cours.description(),
                cours.prealables(), horaires,
                source.libelle(),
                source.dateCopie() == null ? null : source.dateCopie().format(HORLOGE),
                source.perimee()));
    }

    /** L'offre consolidée d'une session (UC02) : les cours offerts et « non offerts ». */
    @GetMapping("/offre")
    public List<Map<String, Object>> offre(@RequestParam(value = "session", required = false) String session) {
        String codeSession = session == null ? sessionParDefaut : session;
        Session s = new Session(codeSession, null, null);
        return offre.consulterOffre(s).stream().map(this::offert).toList();
    }

    private Map<String, Object> offert(CoursOffert o) {
        Cours c = o.cours();
        Section sec = o.section();
        return Map.of(
                "code", c.code(),
                "titre", c.titre(),
                "credits", c.credits(),
                "offert", o.estOffert(),
                "sectionId", sec == null ? "" : sec.getId(),
                "jour", sec == null ? "" : nomJour(sec.getJour()),
                "heureDebut", sec == null ? "" : sec.getHeureDebut().toString(),
                "heureFin", sec == null ? "" : sec.getHeureFin().toString());
    }

    static CoursResume resume(Cours c) {
        return new CoursResume(c.code(), c.titre(), c.credits(), c.prealables(), c.description());
    }

    static SectionHoraire horaire(Section s) {
        return new SectionHoraire(
                s.getId(), nomJour(s.getJour()),
                s.getHeureDebut().toString(), s.getHeureFin().toString(),
                s.getTypeActivite(), s.getLocal(), s.getPlaces(), s.getInscrits(),
                s.estComplete());
    }

    static String nomJour(DayOfWeek jour) {
        return switch (jour) {
            case MONDAY -> "Lundi";
            case TUESDAY -> "Mardi";
            case WEDNESDAY -> "Mercredi";
            case THURSDAY -> "Jeudi";
            case FRIDAY -> "Vendredi";
            case SATURDAY -> "Samedi";
            case SUNDAY -> "Dimanche";
        };
    }
}
