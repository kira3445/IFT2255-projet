package ca.udem.ift2255.planif;

import ca.udem.ift2255.planif.modele.Cours;
import ca.udem.ift2255.planif.modele.Etudiant;
import ca.udem.ift2255.planif.modele.Section;
import ca.udem.ift2255.planif.modele.Session;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * Jeu de données commun aux tests unitaires (B3, DS-1 à DS-8).
 * Les dépendances externes (API Planifium, notifications, horloge) sont remplacées par des bouchons.
 */
public final class JeuDeDonnees {

    private JeuDeDonnees() { }

    // ---- DS-3 : les cours ------------------------------------------------
    public static Cours ift2255() {
        return new Cours("IFT2255", "Génie logiciel", 3, List.of("IFT1025"),
                "Introduction au génie logiciel.");
    }

    public static Cours ift2015() {
        return new Cours("IFT2015", "Structures de données", 3, List.of("IFT1025", "IFT1065"),
                "Types abstraits pour les structures de données.");
    }

    public static Cours ift2035() {
        return new Cours("IFT2035", "Conception et analyse d'algorithmes", 3, List.of("IFT2015"),
                "Algorithmique avancée.");
    }

    /** STT2000 : la liste de préalables est absente des données (CA-1.3, T03). */
    public static Cours stt2000() {
        return new Cours("STT2000", "Statistique", 3, null, "Statistique.");
    }

    // ---- DS-1 et DS-2 : les étudiants ------------------------------------
    public static Etudiant ana() {
        return new Etudiant(1, "Ana", "ana@umontreal.ca", "1111111", 30,
                List.of("IFT1025", "IFT1015", "MAT1400"));
    }

    public static Etudiant ben() {
        return new Etudiant(2, "Ben", "ben@umontreal.ca", "2222222", 20, List.of());
    }

    // ---- DS-4 : les sections ---------------------------------------------
    public static Section section(String id, Cours cours, String session,
                                  DayOfWeek jour, int debutH, int finH, int places, int inscrits) {
        return new Section(id, cours, session, jour,
                LocalTime.of(debutH, 0), LocalTime.of(finH, 0),
                "C", "Salle " + id, places, inscrits);
    }

    // ---- DS-6 : la session -----------------------------------------------
    public static Session sessionAutomne() {
        return new Session("A26", LocalDate.of(2026, 9, 16), LocalDate.of(2026, 11, 6));
    }

    public static Session sessionFuture() {
        return new Session("H27", LocalDate.of(2027, 1, 15), LocalDate.of(2027, 3, 15));
    }

    public static ObjectMapper mapper() {
        return new ObjectMapper();
    }
}
