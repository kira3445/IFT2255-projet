package ca.udem.ift2255.planif.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * T23 (E12, CA-12.1) : API muette deux fois de suite, copie de plus de 24 h.
 * La copie est renvoyée avec sa date et la mention « donnée périmée » (H1, H2).
 */
class RepertoireClientTest {

    /** Bouchon réseau : l'API Planifium ne répond jamais. */
    private static class PanneClient implements HttpCoursClient {
        int appels = 0;

        @Override
        public String get(String url) throws IOException {
            appels++;
            throw new IOException("réseau coupé");
        }
    }

    @TempDir
    Path repertoireTemporaire;

    @Test
    @DisplayName("T23 — API sans réponse deux fois : la copie datée périmée est renvoyée")
    void t23_apiMuette_copiePerimee() throws IOException {
        // Copie datée de 25 h (H2 : une copie est fraîche pendant 24 h)
        LocalDateTime dateCopie = LocalDateTime.of(2026, 9, 1, 10, 0);
        Instant maintenant = Instant.ofEpochSecond(
                dateCopie.plusHours(25).toEpochSecond(ZoneOffset.UTC));

        Path fichierCopie = repertoireTemporaire.resolve("catalogue-copie.json");
        Files.writeString(fichierCopie, """
                {
                  "dateCopie": "2026-09-01T10:00:00",
                  "cours": [
                    {"id": "IFT2255", "name": "Génie logiciel", "credits": 3,
                     "description": "Introduction au génie logiciel.",
                     "prerequisite_courses": ["IFT1025"]}
                  ]
                }
                """);

        PanneClient panne = new PanneClient();
        RepertoireClient client = new RepertoireClient(panne, "https://planifium.local/api/v1",
                fichierCopie, Clock.fixed(maintenant, ZoneOffset.UTC), new ObjectMapper(), 24);

        Catalogue catalogue = client.obtenirCatalogue();

        assertEquals(2, panne.appels, "une reprise doit être tentée avant le rabat sur la copie");
        assertTrue(catalogue.provientCopie());
        assertTrue(catalogue.perimee(), "la copie de 25 h doit être signalée « donnée périmée »");
        assertEquals(dateCopie, catalogue.dateCopie());
        assertEquals(1, catalogue.cours().size());
    }
}
