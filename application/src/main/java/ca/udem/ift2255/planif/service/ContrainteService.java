package ca.udem.ift2255.planif.service;

import ca.udem.ift2255.planif.modele.Cours;
import ca.udem.ift2255.planif.modele.Etudiant;
import ca.udem.ift2255.planif.modele.PlanSession;
import ca.udem.ift2255.planif.modele.Programme;
import ca.udem.ift2255.planif.modele.Section;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Évalue les règles du programme, l'admissibilité aux activités et les échéances.
 * Composant B1 : ContrainteService (C-09).
 *
 * <p>Reprend, pour le modèle de B2, la logique des vérificateurs du prototype de la phase 1
 * (VerificateurAdmissibilite et VerificateurRegles) : préalables, conflits d'horaire,
 * plafond de crédits, temps plein, charge et dates limites. La règle officielle (bloquante)
 * reste distinguée du conseil personnel (avertissement).</p>
 */
@Service
public class ContrainteService {

    /** Programme par défaut (hypothèse H3 : temps plein = 12 crédits, plafond = 15). */
    private Programme programme = new Programme("117510", "Baccalauréat en informatique", 15, 12);

    public Programme getProgramme() { return programme; }

    public void setProgramme(Programme programme) { this.programme = programme; }

    /**
     * UC19 — Préalables (E1). Si la liste des préalables est absente des données,
     * le résultat est « non vérifié », jamais « satisfait » (T03).
     */
    public ResultatVerification verifierPrealables(Etudiant etudiant, Cours cours) {
        ResultatVerification r = new ResultatVerification();
        if (cours.prealables() == null) {
            r.marquerNonVerifie("Préalables de " + cours.code()
                    + " absents des données : admissibilité non vérifiée.");
            return r;
        }
        for (String prealable : cours.prealables()) {
            if (!etudiant.aReussi(prealable)) {
                r.ajouter(new Constat(Gravite.BLOQUANT,
                        "Préalable manquant : " + prealable + " ne figure pas dans votre relevé.",
                        "Suivre " + prealable + " d'abord, ou planifier " + cours.code()
                                + " pour une session future (UC12)."));
            }
        }
        return r;
    }

    /** UC19 — Conflit d'horaire (E2). Deux sections qui se touchent ne sont pas en conflit (T05). */
    public ResultatVerification verifierHoraire(PlanSession plan, Section section) {
        ResultatVerification r = new ResultatVerification();
        for (Section autre : plan.getSections()) {
            if (section.chevauche(autre)) {
                r.ajouter(new Constat(Gravite.BLOQUANT,
                        "Conflit d'horaire avec " + autre.getCours().code()
                                + " (" + autre.creneau() + ").",
                        "Choisir une autre section, ou demander une exception au département (UC11)."));
            }
        }
        return r;
    }

    /** UC20 — Plafond de crédits (E3). Les crédits engagés = confirmés + en attente (H6). */
    public ResultatVerification verifierPlafond(PlanSession plan, Cours cours) {
        ResultatVerification r = new ResultatVerification();
        int creditsApres = plan.getCredits() + cours.credits();
        if (creditsApres > programme.getPlafondCredits()) {
            r.ajouter(new Constat(Gravite.BLOQUANT,
                    "Plafond du programme dépassé : " + creditsApres + " crédits pour un maximum de "
                            + programme.getPlafondCredits() + ".",
                    "Retirer une activité du plan avant d'ajouter celle-ci (UC10)."));
        }
        return r;
    }

    /** UC20 — Blocs du programme (E3, T08). */
    public ResultatVerification verifierBlocs(PlanSession plan, Cours cours) {
        ResultatVerification r = new ResultatVerification();
        for (var bloc : programme.getBlocs()) {
            int creditsDansBloc = plan.getSections().stream()
                    .filter(s -> s.getCours().code().equals(cours.code()))
                    .mapToInt(s -> s.getCours().credits()).sum();
            if (creditsDansBloc + cours.credits() > bloc.getCreditsMax()) {
                r.ajouter(new Constat(Gravite.BLOQUANT,
                        "Le bloc « " + bloc.getNom() + " » est plein (maximum "
                                + bloc.getCreditsMax() + " crédits).",
                        "Choisir un autre cours hors de ce bloc."));
            }
        }
        return r;
    }

    /** UC20 — Temps plein (E4) : avertissement seulement. */
    public boolean estTempsPlein(PlanSession plan) {
        return plan.getCredits() >= programme.getSeuilTempsPlein();
    }

    /** UC20 — Charge hebdomadaire contre la disponibilité déclarée (E8) : avertissement. */
    public ResultatVerification verifierCharge(Etudiant etudiant, PlanSession plan, Section section) {
        ResultatVerification r = new ResultatVerification();
        int chargeApres = plan.getSections().stream()
                .mapToInt(s -> s.getCours().heuresParSemaine()).sum()
                + section.getCours().heuresParSemaine();
        if (chargeApres > etudiant.getDisponibiliteHeures()) {
            r.ajouter(new Constat(Gravite.AVERTISSEMENT,
                    "Charge estimée de " + chargeApres + " h/sem pour une disponibilité déclarée de "
                            + etudiant.getDisponibiliteHeures() + " h/sem (conseil personnel, pas une règle du programme).",
                    "Vérifier votre disponibilité réelle avant de confirmer."));
        }
        return r;
    }

    /** Regroupe toutes les vérifications d'un ajout (UC07 : vérifier AVANT d'envoyer, flux A2-1). */
    public ResultatVerification verifierAjout(Etudiant etudiant, PlanSession plan, Section section) {
        ResultatVerification r = new ResultatVerification();
        r.fusionner(verifierPrealables(etudiant, section.getCours()));
        r.fusionner(verifierHoraire(plan, section));
        r.fusionner(verifierPlafond(plan, section.getCours()));
        r.fusionner(verifierBlocs(plan, section.getCours()));
        r.fusionner(verifierCharge(etudiant, plan, section));
        return r;
    }

    /** Alias de B2 : les règles du programme regroupées pour un ajout. */
    public ResultatVerification verifierRegles(PlanSession plan, Section section) {
        ResultatVerification r = new ResultatVerification();
        r.fusionner(verifierPlafond(plan, section.getCours()));
        r.fusionner(verifierBlocs(plan, section.getCours()));
        return r;
    }

    /** UC10 — Conséquences d'un retrait (E4, E5). */
    public ResultatVerification verifierRetrait(PlanSession plan, Section section, int semaine,
                                                int semaineLimiteAbandon) {
        ResultatVerification r = new ResultatVerification();
        if (semaine > semaineLimiteAbandon) {
            r.ajouter(new Constat(Gravite.BLOQUANT,
                    "La date limite d'abandon (semaine " + semaineLimiteAbandon
                            + ") est passée : le retrait n'est plus possible.",
                    "Contacter l'administration de votre département."));
        }
        int creditsApres = plan.getCredits() - section.getCours().credits();
        if (creditsApres < programme.getSeuilTempsPlein()) {
            r.ajouter(new Constat(Gravite.AVERTISSEMENT,
                    "Après ce retrait, vous auriez " + creditsApres + " crédits, sous le seuil de temps plein ("
                            + programme.getSeuilTempsPlein() + "). Conséquences possibles sur les prêts et bourses.",
                    "Garder l'activité, ou la remplacer avant la date limite de modification."));
        }
        return r;
    }

    /** Message d'état du temps plein, affiché en permanence. */
    public String etatTempsPlein(PlanSession plan, int semaine, int semaineLimiteModification) {
        int manque = programme.getSeuilTempsPlein() - plan.getCredits();
        if (manque <= 0) {
            return "Temps plein atteint : " + plan.getCredits() + " crédits (seuil "
                    + programme.getSeuilTempsPlein() + ").";
        }
        if (semaine > semaineLimiteModification) {
            return "Temps plein impossible cette session : " + plan.getCredits() + " crédits sur "
                    + programme.getSeuilTempsPlein() + ", et la date limite de modification est passée.";
        }
        return "Sous le temps plein : " + plan.getCredits() + " crédits sur "
                + programme.getSeuilTempsPlein() + ". Ajoutez " + manque + " crédits d'ici la semaine "
                + semaineLimiteModification + ".";
    }
}
