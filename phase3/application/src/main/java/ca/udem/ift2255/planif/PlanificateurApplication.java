package ca.udem.ift2255.planif;

import ca.udem.ift2255.planif.client.CalendrierClient;
import ca.udem.ift2255.planif.client.HttpCoursClient;
import ca.udem.ift2255.planif.client.PlanifiumHttpClient;
import ca.udem.ift2255.planif.client.Repertoire;
import ca.udem.ift2255.planif.client.RepertoireClient;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.nio.file.Path;
import java.time.Clock;

/**
 * Point d'entrée du backend (conteneur « API/Backend » du C4 niveau 2).
 * Le client de bureau (JavaFX) de la phase 1 est remplacé par un frontend web
 * statique servi par Spring Boot (src/main/resources/static).
 */
@SpringBootApplication
public class PlanificateurApplication {

    public static void main(String[] args) {
        SpringApplication.run(PlanificateurApplication.class, args);
    }

    /** Dates limites des sessions (simulées dans cette phase). */
    @Bean
    public CalendrierClient calendrierClient() {
        return new CalendrierClient("simulation");
    }

    /** Client HTTP vers l'API Planifium : délai de 5 secondes par requête (hypothèse H1). */
    @Bean
    public HttpCoursClient httpCoursClient(@Value("${planifium.timeout-secondes:5}") int timeoutSecondes) {
        return new PlanifiumHttpClient(timeoutSecondes);
    }

    /**
     * Adaptateur vers l'API Planifium : une reprise, puis rabat sur la copie datée du catalogue (H1, H2).
     * « RepertoireClient » dans B1 (C-11).
     */
    @Bean
    public Repertoire repertoireClient(HttpCoursClient httpCoursClient,
                                       ObjectMapper objectMapper,
                                       @Value("${planifium.api-url:https://planifium-api.onrender.com/api/v1}") String apiUrl,
                                       @Value("${planifium.copie-catalogue:data/catalogue-copie.json}") String copie,
                                       @Value("${planifium.fraicheur-heures:24}") int fraicheurHeures) {
        return new RepertoireClient(httpCoursClient, apiUrl, Path.of(copie),
                Clock.systemDefaultZone(), objectMapper, fraicheurHeures);
    }
}
