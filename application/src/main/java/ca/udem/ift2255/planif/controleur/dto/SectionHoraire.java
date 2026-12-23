package ca.udem.ift2255.planif.controleur.dto;

/** Une ligne d'horaire dans la fiche d'un cours. */
public record SectionHoraire(String id, String jour, String heureDebut, String heureFin,
                             String typeActivite, String local, int places, int inscrits,
                             boolean complet) {
}
