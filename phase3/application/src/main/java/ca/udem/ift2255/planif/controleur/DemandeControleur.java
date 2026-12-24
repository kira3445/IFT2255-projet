package ca.udem.ift2255.planif.controleur;

import ca.udem.ift2255.planif.modele.OffreEncadrement;
import ca.udem.ift2255.planif.modele.StatutDemande;
import ca.udem.ift2255.planif.service.DemandeService;
import ca.udem.ift2255.planif.service.DemandeService.Candidature;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class DemandeControleur {
    private final DemandeService demandeService;

    public DemandeControleur(DemandeService demandeService) {
        this.demandeService = demandeService;
    }

    @GetMapping("/demandes")
    public List<Candidature> getDemandes(@RequestParam("matricule") String matricule) {
        return demandeService.getDemandes(matricule);
    }

    @GetMapping("/encadrements")
    public List<OffreEncadrement> offres() {
        return demandeService.offres();
    }

    @PostMapping("/demandes")
    public Candidature soumettreDemande(@RequestParam String matricule, @RequestParam int idOffre) {
        return demandeService.soumettreDemande(matricule, idOffre);
    }

    @PostMapping("/demandes/{id}/reponse")
    public Candidature repondre(
            @PathVariable int id, @RequestParam String matricule, @RequestParam StatutDemande statut) {
        return demandeService.repondre(matricule, id, statut);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> invalide(IllegalArgumentException e) {
        return Map.of("message", e.getMessage());
    }
}
