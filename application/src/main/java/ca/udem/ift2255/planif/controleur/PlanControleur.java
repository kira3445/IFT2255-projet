package ca.udem.ift2255.planif.controleur;

import ca.udem.ift2255.planif.modele.PlanSession;
import ca.udem.ift2255.planif.service.ContrainteService;
import ca.udem.ift2255.planif.service.PlanService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/** Expose le plan de session (B1, C-04). */
@RestController
@RequestMapping("/api")
public class PlanControleur {

    private final PlanService planService;
    private final ContrainteService contrainteService;

    public PlanControleur(PlanService planService, ContrainteService contrainteService) {
        this.planService = planService;
        this.contrainteService = contrainteService;
    }

    @GetMapping("/plan")
    public Map<String, Object> getPlan(@RequestParam("matricule") String matricule,
                                       @RequestParam(value = "session", defaultValue = "A26") String session) {
        PlanSession plan = planService.getPlan(matricule, session);
        return Map.of(
                "matricule", matricule,
                "session", session,
                "credits", plan.getCredits(),
                "tempsPlein", contrainteService.estTempsPlein(plan),
                "sections", List.of());
    }
}
