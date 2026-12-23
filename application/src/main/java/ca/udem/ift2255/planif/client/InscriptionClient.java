package ca.udem.ift2255.planif.client;

import ca.udem.ift2255.planif.modele.Demande;

/**
 * Transmet une demande d'inscription au système d'inscription officiel (B1, C-12).
 * Simulé dans cette phase : la logique complète est reprise par DemandeService (Samy).
 */
public class InscriptionClient {

    private final String url;

    public InscriptionClient(String url) {
        this.url = url;
    }

    public boolean transmettreDemande(Demande demande) {
        return true;
    }
}
