package ca.udem.ift2255.planif.client;

import java.util.List;

/**
 * Envoie les alertes et avis au système de notification (B1, C-14).
 * Trois tentatives avant d'abandonner (H7). Simulé dans cette phase.
 */
public class NotificationClient {

    private final String url;

    public NotificationClient(String url) {
        this.url = url;
    }

    public void envoyerNotification(String message, List<String> destinataires) {
        // Simulé : trois tentatives, puis abandon (H7).
    }
}
