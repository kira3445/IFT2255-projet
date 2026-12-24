package ca.udem.ift2255.planif.service;

import ca.udem.ift2255.planif.modele.Etudiant;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
public class ProfilService {
    private final DepotSamy depot;

    public ProfilService(DepotSamy depot) {
        this.depot = depot;
    }

    public Etudiant getProfil(String matricule) {
        return depot.trouverProfil(matricule);
    }

    public static List<String> analyser(String texte) {
        if (texte == null || texte.length() > 100000) {
            throw new IllegalArgumentException("Relevé absent ou trop long.");
        }
        Set<String> vus = new HashSet<>();
        List<String> reussis = new ArrayList<>();
        int ligne = 0;
        for (String brut : texte.replace("\uFEFF", "").strip().split("\\R")) {
            ligne++;
            String contenu = brut.strip().toUpperCase(Locale.ROOT);
            if (contenu.isBlank() || (ligne == 1 && contenu.matches("SIGLE([,;] *NOTE)?"))) {
                continue;
            }
            String[] champs = contenu.split("[,;]", -1);
            String sigle = champs[0].strip();
            if (!sigle.matches("[A-Z]{3}[0-9]{4}[A-Z]?")) {
                throw new IllegalArgumentException(
                        "Ligne " + ligne + " — sigle invalide. Exemple valide : IFT1015.");
            }
            String note = champs.length == 1 ? "S" : champs[1].strip();
            if (champs.length > 2 || !note.matches("[A-D][+-]?|E|F|S")) {
                throw new IllegalArgumentException("Ligne " + ligne + " — note ou colonnes invalides.");
            }
            if (!vus.add(sigle)) {
                throw new IllegalArgumentException("Ligne " + ligne + " — cours en double.");
            }
            if (!note.equals("E") && !note.equals("F")) {
                reussis.add(sigle);
            }
        }
        if (vus.isEmpty()) {
            throw new IllegalArgumentException("Ajoutez au moins un cours.");
        }
        return reussis;
    }

    public Etudiant importerReleve(String matricule, String texte) {
        Etudiant etudiant = getProfil(matricule);
        Etudiant nouveau = new Etudiant(etudiant.getId(), etudiant.getNom(), etudiant.getCourriel(), matricule,
                etudiant.getDisponibiliteHeures(), analyser(texte));
        depot.enregistrerProfil(nouveau);
        return nouveau;
    }

    public static boolean peutPublier(Etudiant etudiant, String sigle) {
        return etudiant.aReussi(sigle);
    }
}

@Repository
class DepotSamy {
    private final ObjectMapper json;
    private final Path dossier;

    public DepotSamy(ObjectMapper mapper, @Value("${dossiers:data/dossiers}") String chemin) {
        json = mapper;
        dossier = chemin == null ? null : Path.of(chemin);
    }

    public static String matricule(String numero) {
        if (numero == null || !numero.matches("[0-9]{7,8}")) {
            throw new IllegalArgumentException("Le matricule doit contenir 7 ou 8 chiffres.");
        }
        return numero;
    }

    private synchronized<T> List<T> lire(String nom, Class<T> type, List<T> initial) {
        Path chemin = dossier.resolve(nom + ".json");
        if (!Files.exists(chemin)) {
            return new ArrayList<>(initial);
        }
        try {
            return json.readValue(
                    chemin.toFile(), json.getTypeFactory().constructCollectionType(ArrayList.class, type));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private synchronized void ecrire(String nom, List<?> valeurs) {
        try {
            Files.createDirectories(dossier);
            Path tmp = Files.createTempFile(dossier, "maj-", ".tmp");
            try {
                json.writeValue(tmp.toFile(), valeurs);
                Files.move(tmp, dossier.resolve(nom + ".json"), StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } finally {
                Files.deleteIfExists(tmp);
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public Etudiant trouverProfil(String numero) {
        List<String> initial = List.of("IFT1025", "IFT1015", "MAT1400");
        boolean ben = "2222222".equals(numero);
        List<String> cours = lire("profil-" + matricule(numero), String.class,
                numero.equals("20250001") || numero.equals("1111111") ? initial : List.of());
        return new Etudiant(ben ? 2 : 1, ben ? "Ben" : "Ana", "", numero, 30, cours);
    }

    public void enregistrerProfil(Etudiant profil) {
        ecrire("profil-" + matricule(profil.getMatricule()), profil.getReleve());
    }

    public List<DemandeService.Candidature> demandes() {
        return lire("demandes", DemandeService.Candidature.class, List.of());
    }

    public void enregistrerDemandes(List<DemandeService.Candidature> liste) {
        ecrire("demandes", liste);
    }
}
