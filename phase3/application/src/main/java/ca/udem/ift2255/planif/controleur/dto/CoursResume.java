package ca.udem.ift2255.planif.controleur.dto;

import java.util.List;

/** Résumé d'un cours dans un résultat de recherche. */
public record CoursResume(String code, String titre, int credits,
                          List<String> prealables, String description) {
}
