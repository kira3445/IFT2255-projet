package ca.udem.ift2255.planif.modele;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Le plan de session : sections confirmées pour une session (B2, composant PlanService).
 * « persistant » : conservé sur le serveur par DepotDonnees.
 */
public class PlanSession {

    private final int id;
    private final String matricule;
    private final String session;
    private final List<Section> sections = new ArrayList<>();

    public PlanSession(int id, String matricule, String session) {
        this.id = id;
        this.matricule = matricule;
        this.session = session;
    }

    public int getId() { return id; }
    public String getMatricule() { return matricule; }
    public String getSession() { return session; }

    public List<Section> getSections() { return Collections.unmodifiableList(sections); }

    public int getCredits() { return sections.stream().mapToInt(s -> s.getCours().credits()).sum(); }

    public boolean contient(String idSection) {
        return sections.stream().anyMatch(s -> s.getId().equals(idSection));
    }

    public void ajouter(Section section) { sections.add(section); }

    public void retirer(Section section) { sections.removeIf(s -> s.getId().equals(section.getId())); }
}
