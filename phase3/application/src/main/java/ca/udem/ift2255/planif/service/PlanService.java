package ca.udem.ift2255.planif.service;

import ca.udem.ift2255.planif.client.CalendrierClient;
import ca.udem.ift2255.planif.depot.DepotDonnees;
import ca.udem.ift2255.planif.modele.*;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Construit et modifie le plan de session et produit les alertes (B1, C-08 ; B2, PlanService).
 */
@Service
public class PlanService {

    private final OffreService offre;
    private final ContrainteService contraintes;
    private final DepotDonnees depot;
    private final ProfilService profils;
    private final CalendrierClient calendrier;

    public PlanService(OffreService offre, ContrainteService contraintes, DepotDonnees depot,
                       ProfilService profils, CalendrierClient calendrier) {
        this.offre = offre;
        this.contraintes = contraintes;
        this.depot = depot;
        this.profils = profils;
        this.calendrier = calendrier;
    }

    public PlanSession getPlan(String matricule, String codeSession) {
        Etudiant etudiant = profils.getProfil(matricule); // vérifie aussi le matricule
        PlanSession plan = depot.trouverPlan(matricule, codeSession);
        plan.associer(etudiant);
        return plan;
    }

    // ---- Ajouter un cours -------------------------------------------------

    public ResultatVerification ajouterCours(String matricule, String codeSession,
                                             String codeCours, String idSection) {
        List<Section> seances = offre.trouverSection(codeCours, codeSession, idSection);
        if (seances.isEmpty()) {
            ResultatVerification r = new ResultatVerification();
            r.ajouterMessage("Section introuvable ou horaire indisponible (Planifium injoignable ?).",
                    EtatVerification.BLOQUANT);
            return r;
        }
        PlanSession plan = getPlan(matricule, codeSession);
        ResultatVerification r = contraintes.verifierDateLimite(
                calendrier.getSession(codeSession), TypeOperation.MODIFICATION);
        if (!r.estBloquant()) {
            r.fusionner(contraintes.verifierRegles(plan, seances));
        }
        if (r.estBloquant()) {
            return r;
        }
        seances.forEach(plan::ajouter);
        depot.enregistrerPlan(plan);
        return r;
    }

    /** Cours des blocs, pas encore réussis, sans aucun problème détecté. Ne modifie pas le plan. */
    public List<Section> suggererPlan(String matricule, String codeSession) {
        PlanSession essai = getPlan(matricule, codeSession).copie();
        List<Section> suggestions = new ArrayList<>();
        for (BlocCours bloc : contraintes.getProgramme().getBlocs()) {
            for (String code : bloc.getCodes()) {
                if (essai.getEtudiant().aReussi(code) || essai.contientCours(code)) continue;
                for (List<Section> groupe : groupes(offre.obtenirHoraires(code, codeSession))) {
                    if (contraintes.verifierRegles(essai, groupe).etat() == EtatVerification.VALIDE) {
                        groupe.forEach(essai::ajouter);
                        suggestions.addAll(groupe);
                        break;
                    }
                }
            }
        }
        return suggestions;
    }

    private static Collection<List<Section>> groupes(List<Section> seances) {
        Map<String, List<Section>> groupes = new LinkedHashMap<>();
        seances.forEach(s -> groupes.computeIfAbsent(OffreService.groupe(s.getId()),
                g -> new ArrayList<>()).add(s));
        return groupes.values();
    }

    // ---- Valider un choix -------------------------------------------------

    public List<ResultatRegle> validerPlan(String matricule, String codeSession) {
        PlanSession plan = getPlan(matricule, codeSession);
        Session session = calendrier.getSession(codeSession);
        ResultatVerification prealables = new ResultatVerification();
        ResultatVerification horaire = new ResultatVerification();
        ResultatVerification blocs = new ResultatVerification();
        ResultatVerification places = new ResultatVerification();
        Set<String> vus = new HashSet<>();
        for (Cours cours : plan.getCours()) {
            prealables.fusionner(contraintes.verifierPrealables(plan.getEtudiant(), cours));
            PlanSession sansLeCours = plan.copie();
            sansLeCours.retirer(plan.getSeances(cours.code()).get(0));
            ajouterUneFois(blocs, contraintes.verifierBlocs(sansLeCours, cours), vus);
            if (plan.getSeances(cours.code()).stream().anyMatch(Section::estComplete)) {
                places.ajouterMessage(cours.code() + " : section complète.", EtatVerification.AVERTISSEMENT);
            }
        }
        // chaque paire de cours est signalée une seule fois
        List<Section> seances = plan.getSections();
        for (int i = 0; i < seances.size(); i++) {
            for (int j = i + 1; j < seances.size(); j++) {
                Cours a = seances.get(i).getCours();
                Cours b = seances.get(j).getCours();
                if (!a.code().equals(b.code()) && seances.get(i).chevauche(seances.get(j))
                        && vus.add(a.code() + "/" + b.code())) {
                    horaire.ajouterMessage("Conflit d'horaire entre " + a.code() + " et " + b.code() + ".",
                            EtatVerification.BLOQUANT);
                }
            }
        }
        ResultatVerification plafond = new ResultatVerification();
        int maximum = contraintes.getProgramme().getPlafondCredits();
        if (plan.getCredits() > maximum) {
            plafond.ajouterMessage("Plafond dépassé : " + plan.getCredits() + " crédits, maximum " + maximum + ".",
                    EtatVerification.BLOQUANT);
        }
        return List.of(
                new ResultatRegle("Date limite",
                        contraintes.verifierDateLimite(session, TypeOperation.MODIFICATION)),
                new ResultatRegle("Préalables", prealables),
                new ResultatRegle("Horaire", horaire),
                new ResultatRegle("Plafond de crédits", plafond),
                new ResultatRegle("Blocs de cours", blocs),
                new ResultatRegle("Temps plein", contraintes.verifierTempsPlein(plan, null, session)),
                new ResultatRegle("Charge de travail",
                        contraintes.verifierCharge(plan.getEtudiant(), plan.getCours())),
                new ResultatRegle("Places", places));
    }

    private static void ajouterUneFois(ResultatVerification cible, ResultatVerification source, Set<String> vus) {
        for (Constat c : source.constats()) {
            if (vus.add(c.motif())) cible.ajouter(c);
        }
    }

    // ---- Retirer un cours -------------------------------------------------

    /** Conséquences d'un retrait, sans rien modifier : affichées avant la confirmation. */
    public ResultatVerification apercuRetrait(String matricule, String codeSession, String codeCours) {
        return consequences(getPlan(matricule, codeSession), codeCours);
    }

    public ResultatVerification retirerCours(String matricule, String codeSession, String codeCours) {
        PlanSession plan = getPlan(matricule, codeSession);
        ResultatVerification r = consequences(plan, codeCours);
        if (!r.estBloquant()) {
            plan.retirer(plan.getSeances(codeCours).get(0));
            depot.enregistrerPlan(plan);
        }
        return r;
    }

    private ResultatVerification consequences(PlanSession plan, String codeCours) {
        ResultatVerification r = new ResultatVerification();
        if (!plan.contientCours(codeCours)) {
            r.ajouterMessage(codeCours + " n'est pas dans le plan.", EtatVerification.BLOQUANT);
            return r;
        }
        Session session = calendrier.getSession(plan.getSession());
        r.fusionner(contraintes.verifierDateLimite(session, TypeOperation.ABANDON));
        if (r.estBloquant()) return r;
        r.fusionner(contraintes.verifierTempsPlein(plan, plan.getSeances(codeCours).get(0), session));
        if (contraintes.verifierDateLimite(session, TypeOperation.MODIFICATION).estBloquant()) {
            r.ajouterMessage("La date limite de modification est passée : ce retrait est un abandon.",
                    EtatVerification.AVERTISSEMENT);
        }
        return r;
    }
}
