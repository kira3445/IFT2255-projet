package ca.udem.ift2255.planif.service;

import ca.udem.ift2255.planif.client.Catalogue;
import ca.udem.ift2255.planif.client.Repertoire;
import ca.udem.ift2255.planif.client.SourceDonnees;
import ca.udem.ift2255.planif.modele.Cours;
import ca.udem.ift2255.planif.modele.CoursOffert;
import ca.udem.ift2255.planif.modele.Section;
import ca.udem.ift2255.planif.modele.Session;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Consolide l'offre venant du répertoire des cours (B1, C-06 ; B2, OffreService).
 *
 * <p>Cas imposé « Chercher un cours et voir son détail » : recherche par sigle ou mot-clé,
 * puis fiche d'un cours avec préalables et horaires. Quand l'API Planifium est muette,
 * la recherche utilise la copie datée du catalogue (E12).</p>
 */
@Service
public class OffreService {

    private final Repertoire repertoire;

    public OffreService(Repertoire repertoire) {
        this.repertoire = repertoire;
    }

    /** Un sigle complet, ex. IFT2255 ou MAT1400. */
    private static final Pattern SIGLE = Pattern.compile("^[A-Z]{2,5}[0-9]{3,4}$");

    /** Recherche par sigle exact ou mot-clé du titre (insensible à la casse). */
    public List<Cours> rechercherCours(String terme) {
        if (terme == null || terme.isBlank()) return List.of();
        String code = terme.trim().toUpperCase();
        Map<String, Cours> resultats = new LinkedHashMap<>();

        // 1. Sigle exact (rapide, et message clair si inconnu)
        if (SIGLE.matcher(code).matches()) {
            repertoire.obtenirCours(code).ifPresent(c -> resultats.put(c.code(), c));
        }
        // 2. Mot-clé du titre (filtre serveur de l'API Planifium)
        for (Cours c : repertoire.rechercherParNom(terme.trim())) {
            resultats.putIfAbsent(c.code(), c);
        }
        return List.copyOf(resultats.values());
    }

    /** La fiche d'un cours par sigle (vide si le sigle est inconnu). */
    public Optional<Cours> obtenirCours(String sigle) {
        return repertoire.obtenirCours(sigle);
    }

    /** Les sections (horaires) d'un cours pour une session. */
    public List<Section> obtenirHoraires(String sigle, String session) {
        return repertoire.obtenirHoraire(sigle, session);
    }

    /**
     * UC02 — L'offre consolidée d'une session (E9, E11).
     * Un cours sans section pour la session est signalé « non offert ».
     */
    /** Toutes les séances du groupe auquel appartient idSection (« A-C », « A-TP » : groupe A). */
    public List<Section> trouverSection(String codeCours, String session, String idSection) {
        String groupe = groupe(idSection);
        return obtenirHoraires(codeCours, session).stream()
                .filter(s -> groupe(s.getId()).equals(groupe))
                .toList();
    }

    public static String groupe(String idSection) {
        int i = idSection.lastIndexOf('-');
        return i < 0 ? idSection : idSection.substring(0, i);
    }

    public List<CoursOffert> consulterOffre(Session session) {
        Catalogue catalogue = repertoire.obtenirCatalogue();
        List<CoursOffert> offre = new ArrayList<>();
        for (Cours cours : catalogue.cours()) {
            List<Section> sections = repertoire.obtenirHoraire(cours.code(), session.code());
            if (sections.isEmpty()) {
                offre.add(new CoursOffert(cours, null));
            } else {
                for (Section section : sections) {
                    offre.add(new CoursOffert(cours, section));
                }
            }
        }
        return offre;
    }

    /** Origine des données du dernier appel (Planifium ou copie datée). */
    public SourceDonnees derniereSource() {
        return repertoire.derniereSource();
    }
}
