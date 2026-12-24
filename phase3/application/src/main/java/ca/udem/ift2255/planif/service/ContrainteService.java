package ca.udem.ift2255.planif.service;

import ca.udem.ift2255.planif.modele.*;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Évalue les règles du programme, les préalables, les conflits et les échéances.
 * Composant B1 : ContrainteService (C-09). La règle officielle (bloquante) reste
 * distinguée du conseil (avertissement). Une donnée absente donne « non vérifié ».
 */
@Service
public class ContrainteService {

    private static final DateTimeFormatter DATE =
            DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.CANADA_FRENCH);

    private final Clock horloge;

    /** Programme par défaut (hypothèse H3 : temps plein = 12 crédits, plafond = 15). */
    private Programme programme = programmeParDefaut();

    public ContrainteService() {
        this(Clock.system(ZoneId.of("America/Toronto")));
    }

    public ContrainteService(Clock horloge) {
        this.horloge = horloge;
    }

    private static Programme programmeParDefaut() {
        Programme p = new Programme("117510", "Baccalauréat en informatique", 15, 12);
        // Blocs de démonstration : la composition officielle n'est pas fournie par le projet.
        p.ajouterBloc(new BlocCours("Cours exigés (démo)", 0, 12,
                List.of("IFT2255", "IFT2015", "IFT2035", "IFT1227")));
        p.ajouterBloc(new BlocCours("Bloc optionnel (démo)", 0, 3, List.of("ECN1000", "COM2001")));
        return p;
    }

    public Programme getProgramme() { return programme; }

    public void setProgramme(Programme programme) { this.programme = programme; }

    // ---- Toutes les règles d'un ajout -------------------------------------

    public ResultatVerification verifierRegles(PlanSession plan, Section section) {
        return verifierRegles(plan, List.of(section));
    }

    public ResultatVerification verifierRegles(PlanSession plan, List<Section> seances) {
        ResultatVerification r = new ResultatVerification();
        Section premiere = seances.get(0);
        Cours cours = premiere.getCours();
        if (plan.contientCours(cours.code())) {
            r.ajouterMessage(cours.code() + " est déjà dans le plan.", EtatVerification.BLOQUANT);
            return r;
        }
        r.fusionner(verifierPrealables(plan.getEtudiant(), cours));
        r.fusionner(verifierPlafond(plan, cours));
        r.fusionner(verifierBlocs(plan, cours));
        List<String> conflits = new ArrayList<>();
        for (Section seance : seances) {
            for (Constat c : verifierHoraire(plan, seance).constats()) {
                if (!conflits.contains(c.motif())) {
                    conflits.add(c.motif());
                    r.ajouter(c);
                }
            }
        }
        if (seances.stream().anyMatch(Section::estComplete)) {
            r.ajouterMessage("Section complète : " + premiere.getInscrits() + " inscrits pour "
                    + premiere.getPlaces() + " places.", EtatVerification.AVERTISSEMENT);
        }
        return r;
    }

    // ---- Préalables (E1) --------------------------------------------------

    public ResultatVerification verifierPrealables(Etudiant etudiant, Cours cours) {
        ResultatVerification r = new ResultatVerification();
        if (cours.prealables() == null) {
            r.marquerNonVerifie(cours.code() + " : préalables non vérifiés, la donnée est absente.");
            return r;
        }
        for (String code : cours.prealables()) {
            if (!etudiant.aReussi(code)) {
                r.ajouterMessage(cours.code() + " : préalable manquant " + code + ".", EtatVerification.BLOQUANT);
            }
        }
        return r;
    }

    // ---- Plafond et blocs (E3) --------------------------------------------

    public ResultatVerification verifierPlafond(PlanSession plan, Cours cours) {
        ResultatVerification r = new ResultatVerification();
        int total = plan.getCredits() + cours.credits();
        if (total > programme.getPlafondCredits()) {
            r.ajouterMessage("Plafond dépassé : " + total + " crédits, maximum "
                    + programme.getPlafondCredits() + ".", EtatVerification.BLOQUANT);
        }
        return r;
    }

    public ResultatVerification verifierBlocs(PlanSession plan, Cours cours) {
        ResultatVerification r = new ResultatVerification();
        for (BlocCours bloc : programme.getBlocs()) {
            if (!bloc.contient(cours.code())) continue;
            int total = cours.credits();
            for (String code : bloc.getCodes()) {
                if (code.equals(cours.code())) continue;
                if (plan.contientCours(code)) {
                    total += plan.getSeances(code).get(0).getCours().credits();
                } else if (plan.getEtudiant().aReussi(code)) {
                    total += 3; // le relevé ne donne que le sigle
                }
            }
            if (total > bloc.getCreditsMax()) {
                r.ajouterMessage("Bloc plein, " + bloc.getNom() + " : " + total + " crédits, maximum "
                        + bloc.getCreditsMax() + ".", EtatVerification.BLOQUANT);
            }
        }
        return r;
    }

    // ---- Conflit d'horaire (E2) -------------------------------------------

    /** Deux séances qui se touchent ne sont pas en conflit. */
    public ResultatVerification verifierHoraire(PlanSession plan, Section section) {
        ResultatVerification r = new ResultatVerification();
        String code = section.getCours().code();
        for (Section autre : plan.getSections()) {
            if (!autre.getCours().code().equals(code) && section.chevauche(autre)) {
                r.ajouterMessage("Conflit d'horaire entre " + code + " et " + autre.getCours().code() + ".",
                        EtatVerification.BLOQUANT);
            }
        }
        return r;
    }

    // ---- Dates limites (E5) -----------------------------------------------

    /** La date limite est incluse (hypothèse H4 : jusqu'à 23 h 59). */
    public ResultatVerification verifierDateLimite(Session session, TypeOperation operation) {
        ResultatVerification r = new ResultatVerification();
        boolean abandon = operation == TypeOperation.ABANDON;
        LocalDate limite = abandon ? session.dateLimiteAbandon() : session.dateLimiteModification();
        String nom = abandon ? "d'abandon" : "de modification";
        if (limite == null) {
            r.marquerNonVerifie("Date limite " + nom + " inconnue.");
        } else if (LocalDate.now(horloge).isAfter(limite)) {
            r.ajouterMessage("La date limite " + nom + " est passée (" + DATE.format(limite) + ").",
                    EtatVerification.BLOQUANT);
        }
        return r;
    }

    // ---- Temps plein (E4) -------------------------------------------------

    public boolean estTempsPlein(PlanSession plan) {
        return plan.getCredits() >= programme.getSeuilTempsPlein();
    }

    /** Avertissement seulement. aRetirer peut être nul (plan tel quel). */
    public ResultatVerification verifierTempsPlein(PlanSession plan, Section aRetirer, Session session) {
        ResultatVerification r = new ResultatVerification();
        int credits = plan.getCredits() - (aRetirer == null ? 0 : aRetirer.getCours().credits());
        int manque = programme.getSeuilTempsPlein() - credits;
        if (manque <= 0) return r;
        String texte = "Temps plein : il manque " + manque + " crédits";
        LocalDate limite = session == null ? null : session.dateLimiteModification();
        if (limite != null) {
            long jours = ChronoUnit.DAYS.between(LocalDate.now(horloge), limite);
            texte += jours < 0 ? " ; la date limite de modification est passée"
                    : " ; il reste " + jours + " jour(s) avant la date limite de modification";
        }
        r.ajouterMessage(texte + ".", EtatVerification.AVERTISSEMENT);
        return r;
    }

    // ---- Charge de travail (E8) -------------------------------------------

    public ResultatVerification verifierCharge(Etudiant etudiant, List<Cours> cours) {
        ResultatVerification r = new ResultatVerification();
        int heures = cours.stream().mapToInt(Cours::heuresParSemaine).sum();
        if (heures > etudiant.getDisponibiliteHeures()) {
            r.ajouterMessage("Charge estimée de " + heures + " h par semaine pour "
                    + etudiant.getDisponibiliteHeures() + " h de disponibilité (conseil, pas une règle).",
                    EtatVerification.AVERTISSEMENT);
        }
        return r;
    }
}
