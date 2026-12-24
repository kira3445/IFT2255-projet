package ca.udem.ift2255.planif.controleur;

import ca.udem.ift2255.planif.modele.Cours;
import ca.udem.ift2255.planif.modele.PlanSession;
import ca.udem.ift2255.planif.modele.Section;
import ca.udem.ift2255.planif.service.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/** Expose le plan de session (B1, C-04) : ajouter, valider, retirer. */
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
        List<Map<String, Object>> cours = plan.getCours().stream().map(c -> vue(plan, c)).toList();
        return Map.of(
                "matricule", matricule,
                "session", session,
                "credits", plan.getCredits(),
                "tempsPlein", contrainteService.estTempsPlein(plan),
                "cours", cours);
    }

    @PostMapping("/plans/{matricule}/{session}/cours")
    public ResponseEntity<Map<String, Object>> ajouterCours(@PathVariable("matricule") String matricule,
                                                            @PathVariable("session") String session,
                                                            @RequestParam("codeCours") String codeCours,
                                                            @RequestParam("idSection") String idSection) {
        ResultatVerification r = planService.ajouterCours(matricule, session, codeCours, idSection);
        return ResponseEntity.status(r.estBloquant() ? HttpStatus.UNPROCESSABLE_ENTITY : HttpStatus.OK)
                .body(vue(r));
    }

    @GetMapping("/plans/{matricule}/{session}/suggestions")
    public List<Map<String, Object>> suggestions(@PathVariable("matricule") String matricule,
                                                 @PathVariable("session") String session) {
        return planService.suggererPlan(matricule, session).stream()
                .map(s -> Map.<String, Object>of("code", s.getCours().code(), "titre", s.getCours().titre(),
                        "idSection", s.getId(), "horaire", s.creneau().toString()))
                .toList();
    }

    @GetMapping("/plans/{matricule}/{session}/validation")
    public List<Map<String, Object>> valider(@PathVariable("matricule") String matricule,
                                             @PathVariable("session") String session) {
        return planService.validerPlan(matricule, session).stream()
                .map(l -> {
                    Map<String, Object> ligne = vue(l.resultat());
                    ligne.put("regle", l.regle());
                    return ligne;
                })
                .toList();
    }

    @GetMapping("/plans/{matricule}/{session}/cours/{code}/apercu-retrait")
    public Map<String, Object> apercuRetrait(@PathVariable("matricule") String matricule,
                                             @PathVariable("session") String session,
                                             @PathVariable("code") String code) {
        return vue(planService.apercuRetrait(matricule, session, code));
    }

    @DeleteMapping("/plans/{matricule}/{session}/cours/{code}")
    public ResponseEntity<Map<String, Object>> retirerCours(@PathVariable("matricule") String matricule,
                                                            @PathVariable("session") String session,
                                                            @PathVariable("code") String code) {
        ResultatVerification r = planService.retirerCours(matricule, session, code);
        return ResponseEntity.status(r.estBloquant() ? HttpStatus.CONFLICT : HttpStatus.OK).body(vue(r));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> invalide(IllegalArgumentException e) {
        return Map.of("message", e.getMessage());
    }

    private static Map<String, Object> vue(ResultatVerification r) {
        Map<String, Object> vue = new java.util.HashMap<>();
        vue.put("etat", r.etat().name());
        vue.put("messages", r.constats().stream().map(Constat::motif).toList());
        return vue;
    }

    private static Map<String, Object> vue(PlanSession plan, Cours c) {
        List<String> horaire = plan.getSeances(c.code()).stream()
                .map(Section::creneau).map(Object::toString).toList();
        return Map.of("code", c.code(), "titre", c.titre(), "credits", c.credits(), "horaire", horaire);
    }
}
