package ca.udem.ift2255.planif.client;

import ca.udem.ift2255.planif.modele.Cours;
import ca.udem.ift2255.planif.modele.Section;

import java.util.List;
import java.util.Optional;

/**
 * Source officielle des cours, des préalables et des horaires (B1, C-11).
 * « RepertoireClient » dans B2. L'interface permet de substituer un bouchon dans les tests.
 */
public interface Repertoire {

    /** Le catalogue complet, avec rabat sur la copie datée si l'API est muette. */
    Catalogue obtenirCatalogue();

    /** La fiche d'un cours par sigle. Vide si le sigle est inconnu. */
    Optional<Cours> obtenirCours(String sigle);

    /** Les sections (horaires) d'un cours pour une session donnée. */
    List<Section> obtenirHoraire(String sigle, String session);

    /** Recherche de cours par nom (filtre serveur de l'API Planifium). */
    List<Cours> rechercherParNom(String terme);

    /** Origine des données du dernier appel (Planifium ou copie datée). */
    default SourceDonnees derniereSource() {
        return new SourceDonnees(false, null, false);
    }
}
