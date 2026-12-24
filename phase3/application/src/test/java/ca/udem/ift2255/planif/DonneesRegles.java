package ca.udem.ift2255.planif;

import ca.udem.ift2255.planif.client.Catalogue;
import ca.udem.ift2255.planif.client.Repertoire;
import ca.udem.ift2255.planif.modele.*;
import ca.udem.ift2255.planif.service.ContrainteService;

import java.time.*;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Données des tests de règles et de plan (B3, DS-1 à DS-6), sans réseau ni heure réelle. */
public final class DonneesRegles {

    private static final ZoneId MONTREAL = ZoneId.of("America/Toronto");

    private DonneesRegles() { }

    public static Clock horloge(int mois, int jour, int heure, int minute) {
        return Clock.fixed(ZonedDateTime.of(2026, mois, jour, heure, minute, 0, 0, MONTREAL).toInstant(), MONTREAL);
    }

    public static ContrainteService service() {
        return new ContrainteService(horloge(9, 1, 12, 0));
    }

    public static Cours cours(String code) {
        return new Cours(code, code, 3, List.of(), "");
    }

    public static Section seance(String id, Cours cours, DayOfWeek jour, int debut, int fin) {
        return JeuDeDonnees.section(id, cours, "A26", jour, debut, fin, 40, 20);
    }

    /** Plan de 4 cours de 3 crédits, sans conflit, qui ne touche pas au lundi. */
    public static PlanSession plan12(Etudiant etudiant) {
        PlanSession plan = planVide(etudiant);
        plan.ajouter(seance("A-C", cours("IFT1227"), DayOfWeek.TUESDAY, 13, 16));
        plan.ajouter(seance("A-C", cours("IFT1575"), DayOfWeek.WEDNESDAY, 9, 12));
        plan.ajouter(seance("A-C", cours("IFT1005"), DayOfWeek.THURSDAY, 9, 12));
        plan.ajouter(seance("A-C", cours("IFT2105"), DayOfWeek.FRIDAY, 9, 12));
        return plan;
    }

    public static PlanSession planVide(Etudiant etudiant) {
        PlanSession plan = new PlanSession(1, etudiant.getMatricule(), "A26");
        plan.associer(etudiant);
        return plan;
    }

    /** Bouchon du répertoire des cours : des horaires programmés, aucun appel à Planifium. */
    public static Repertoire repertoire(Map<String, List<Section>> horaires) {
        return new Repertoire() {
            public Catalogue obtenirCatalogue() { return new Catalogue(List.of(), null, false, false); }
            public Optional<Cours> obtenirCours(String sigle) { return Optional.empty(); }
            public List<Section> obtenirHoraire(String sigle, String session) {
                return horaires.getOrDefault(sigle, List.of());
            }
            public List<Cours> rechercherParNom(String terme) { return List.of(); }
        };
    }
}
