package ca.udem.ift2255.planif.modele;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Profil d'études (UC01) : relevé importé (UC16), disponibilité déclarée et programme.
 * « persistant » (B4) : conservé sur le serveur par DepotDonnees.
 * Composant B1 : ProfilService.
 */
public class Etudiant extends Utilisateur {

    private final String matricule;
    private final int disponibiliteHeures;
    private final List<String> releve;

    public Etudiant(int id, String nom, String courriel, String matricule,
                    int disponibiliteHeures, List<String> releve) {
        super(id, nom, courriel);
        this.matricule = matricule;
        this.disponibiliteHeures = disponibiliteHeures;
        this.releve = new ArrayList<>(releve);
    }

    public String getMatricule() { return matricule; }
    public int getDisponibiliteHeures() { return disponibiliteHeures; }
    public List<String> getReleve() { return Collections.unmodifiableList(releve); }

    public boolean aReussi(String codeCours) { return releve.contains(codeCours); }
}
