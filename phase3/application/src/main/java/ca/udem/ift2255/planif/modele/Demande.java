package ca.udem.ift2255.planif.modele;

import java.time.LocalDate;

/**
 * Une demande (inscription, encadrement ou exception) et son cycle de vie (B2, DemandeService).
 * « persistant » : conservé sur le serveur par DepotDonnees.
 */
public class Demande {

    private final int id;
    private final TypeDemande type;
    private final String matricule;
    private final String idSection;       // null pour une demande d'encadrement
    private StatutDemande statut;
    private final LocalDate dateEnvoi;
    private final LocalDate dateExpiration;

    public Demande(int id, TypeDemande type, String matricule, String idSection,
                   StatutDemande statut, LocalDate dateEnvoi, LocalDate dateExpiration) {
        this.id = id;
        this.type = type;
        this.matricule = matricule;
        this.idSection = idSection;
        this.statut = statut;
        this.dateEnvoi = dateEnvoi;
        this.dateExpiration = dateExpiration;
    }

    public int getId() { return id; }
    public TypeDemande getType() { return type; }
    public String getMatricule() { return matricule; }
    public String getIdSection() { return idSection; }
    public StatutDemande getStatut() { return statut; }
    public LocalDate getDateEnvoi() { return dateEnvoi; }
    public LocalDate getDateExpiration() { return dateExpiration; }

    public void changerStatut(StatutDemande nouveau) { this.statut = nouveau; }
}
