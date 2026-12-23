package ca.udem.ift2255.planif.modele;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;

import static ca.udem.ift2255.planif.JeuDeDonnees.ift2255;
import static ca.udem.ift2255.planif.JeuDeDonnees.section;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * T14 (E6, CA-6.1) : une section sans place est complète ; l'interface ne propose alors pas « Demander ».
 */
class SectionTest {

    @Test
    @DisplayName("T14 — une section sans place est complète")
    void t14_sectionSansPlace_estComplete() {
        Section complete = section("IFT2255-A", ift2255(), "A26", DayOfWeek.MONDAY, 9, 12, 40, 40);
        Section avecPlaces = section("IFT2255-B", ift2255(), "A26", DayOfWeek.TUESDAY, 9, 12, 40, 10);

        assertTrue(complete.estComplete());
        assertFalse(avecPlaces.estComplete());
    }
}
