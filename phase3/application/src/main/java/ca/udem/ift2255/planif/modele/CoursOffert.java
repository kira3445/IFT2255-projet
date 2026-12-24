package ca.udem.ift2255.planif.modele;

/**
 * Un cours tel que vu dans l'offre d'une session (E9, E11).
 * Si aucune section n'est offerte pour la session, {@code section} est null
 * et le cours est signalé « non offert » (T22).
 */
public record CoursOffert(Cours cours, Section section) {

    public boolean estOffert() { return section != null; }
}
