package ca.udem.ift2255.planif.service;

/** Le résultat d'une règle, affiché ligne par ligne par « Valider un choix ». */
public record ResultatRegle(String regle, ResultatVerification resultat) { }
