package ca.udem.ift2255.planif.client;

import ca.udem.ift2255.planif.modele.Session;

import java.time.LocalDate;

/**
 * Récupère les dates limites du calendrier universitaire (B1, C-13).
 * Valeurs de démonstration : modification jusqu'au 16 septembre, abandon jusqu'au 6 novembre (DS-6).
 */
public class CalendrierClient {

    private final String url;

    public CalendrierClient(String url) {
        this.url = url;
    }

    public Session getSession(String code) {
        return new Session(code, LocalDate.of(2026, 9, 16), LocalDate.of(2026, 11, 6));
    }
}
