package ca.udem.ift2255.planif.controleur;

import ca.udem.ift2255.planif.modele.Etudiant;
import ca.udem.ift2255.planif.service.ProfilService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class ProfilControleur {
    private final ProfilService profilService;

    public ProfilControleur(ProfilService profilService) {
        this.profilService = profilService;
    }

    @GetMapping("/profil/{matricule}")
    public Etudiant getProfil(@PathVariable String matricule) {
        return profilService.getProfil(matricule);
    }

    public record Import(String texte) {}

    @PutMapping("/profil/{matricule}/releve")
    public Etudiant importerReleve(@PathVariable String matricule, @RequestBody Import fichier) {
        return profilService.importerReleve(matricule, fichier.texte());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> invalide(IllegalArgumentException e) {
        return Map.of("message", e.getMessage());
    }
}
