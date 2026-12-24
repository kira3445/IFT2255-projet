package ca.udem.ift2255.planif.modele;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;

/**
 * Le plan de session : sections confirmées pour une session (B2, composant PlanService).
 * « persistant » : conservé sur le serveur par DepotDonnees.
 */
public class PlanSession {

    private final int id;
    private final String matricule;
    private final String session;
    private final List<Section> sections = new ArrayList<>();
    private Etudiant etudiant;

    public PlanSession(int id, String matricule, String session) {
        this.id = id;
        this.matricule = matricule;
        this.session = session;
    }

    public int getId() { return id; }
    public String getMatricule() { return matricule; }
    public String getSession() { return session; }

    public List<Section> getSections() { return Collections.unmodifiableList(sections); }

    /** Un cours compte une seule fois, même s'il a plusieurs séances par semaine. */
    public int getCredits() { return getCours().stream().mapToInt(Cours::credits).sum(); }

    /** Les cours du plan, sans doublon. */
    public List<Cours> getCours() {
        Map<String, Cours> parCode = new LinkedHashMap<>();
        sections.forEach(s -> parCode.putIfAbsent(s.getCours().code(), s.getCours()));
        return List.copyOf(parCode.values());
    }

    /** Les séances du plan pour un cours. */
    public List<Section> getSeances(String codeCours) {
        return sections.stream().filter(s -> s.getCours().code().equals(codeCours)).toList();
    }

    public boolean contientCours(String codeCours) { return !getSeances(codeCours).isEmpty(); }

    /** La personne à qui appartient le plan (relevé et disponibilité à jour). */
    public Etudiant getEtudiant() { return etudiant; }

    public void associer(Etudiant etudiant) { this.etudiant = etudiant; }

    /** Copie de travail : la modifier ne touche pas au plan conservé. */
    public PlanSession copie() {
        PlanSession c = new PlanSession(id, matricule, session);
        c.etudiant = etudiant;
        c.sections.addAll(sections);
        return c;
    }

    public boolean contient(String idSection) {
        return sections.stream().anyMatch(s -> s.getId().equals(idSection));
    }

    public void ajouter(Section section) { sections.add(section); }

    /** Retirer une séance retire le cours au complet (cours magistral et travaux pratiques). */
    public void retirer(Section section) {
        sections.removeIf(s -> s.getCours().code().equals(section.getCours().code()));
    }
}
