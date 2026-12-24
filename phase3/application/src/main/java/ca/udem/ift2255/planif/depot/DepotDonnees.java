package ca.udem.ift2255.planif.depot;

import ca.udem.ift2255.planif.modele.PlanSession;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Lit et enregistre les données conservées (B1, C-10 ; B2, DepotDonnees).
 * Dans cette phase, les plans sont gardés en mémoire (voir le tableau des écarts, D5).
 */
@Repository
public class DepotDonnees {

    private final Map<String, PlanSession> plans = new ConcurrentHashMap<>();

    public PlanSession trouverPlan(String matricule, String codeSession) {
        return plans.computeIfAbsent(matricule + "/" + codeSession,
                cle -> new PlanSession(plans.size() + 1, matricule, codeSession));
    }

    public void enregistrerPlan(PlanSession plan) {
        plans.put(plan.getMatricule() + "/" + plan.getSession(), plan);
    }
}
