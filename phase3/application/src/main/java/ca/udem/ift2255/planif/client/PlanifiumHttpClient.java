package ca.udem.ift2255.planif.client;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * Client HTTP réel vers l'API Planifium, avec un délai maximal de 5 secondes par requête (H1).
 */
public class PlanifiumHttpClient implements HttpCoursClient {

    private final HttpClient http;

    public PlanifiumHttpClient(int timeoutSecondes) {
        this.http = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(timeoutSecondes))
                .build();
    }

    @Override
    public String get(String url) throws IOException, InterruptedException {
        HttpRequest requete = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(5))
                .header("Accept", "application/json")
                .GET()
                .build();
        HttpResponse<String> reponse = http.send(requete, HttpResponse.BodyHandlers.ofString());
        int statut = reponse.statusCode();
        if (statut < 200 || statut >= 300) {
            throw new IOException("Planifium a répondu " + statut + " pour " + url);
        }
        return reponse.body();
    }
}
