package ca.udem.ift2255.planif.client;

import java.io.IOException;

/**
 * Abstraction du transport HTTP vers l'API Planifium.
 * Permet de remplacer le vrai réseau par un bouchon dans les tests (B3, DS-8).
 */
public interface HttpCoursClient {

    /**
     * Exécute un GET et retourne le corps de la réponse (UTF-8).
     *
     * @throws IOException si le réseau échoue (panne, délai dépassé, 404…)
     */
    String get(String url) throws IOException, InterruptedException;
}
