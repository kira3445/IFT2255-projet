package ca.udem.ift2255.planif.service;

import ca.udem.ift2255.planif.modele.PlanSession;
import org.springframework.stereotype.Service;

/**
 * Construit et modifie le plan de session et produit les alertes (B1, C-08 ; B2, PlanService).
 * Squelette : l'ajout et le retrait de cours (UC05, UC07, UC10) sont repris par Moncef et Michel.
 */
@Service
public class PlanService {

    public PlanSession getPlan(String matricule, String session) {
        return new PlanSession(1, matricule, session);
    }
}
