package ca.udem.ift2255.planif.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static ca.udem.ift2255.planif.JeuDeDonnees.ift2255;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * T20 (E10, CA-10.1) : la charge d'un cours de 3 crédits est de 9 h par semaine
 * (45 h par crédit sur 15 semaines).
 */
class CalculateurChargeTest {

    private final CalculateurCharge calculateur = new CalculateurCharge();

    @Test
    @DisplayName("T20 — un cours de 3 crédits représente 9 h/semaine")
    void t20_calculerCharge_troisCredits() {
        assertEquals(9, calculateur.calculerCharge(ift2255()));
    }
}
