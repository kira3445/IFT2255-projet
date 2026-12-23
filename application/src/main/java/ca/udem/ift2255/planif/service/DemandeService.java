package ca.udem.ift2255.planif.service;

import ca.udem.ift2255.planif.client.NotificationClient;
import ca.udem.ift2255.planif.modele.*;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Set;

import static ca.udem.ift2255.planif.modele.StatutDemande.*;

@EnableScheduling
@Service
public class DemandeService {
    private final DepotSamy depot;
    private final Clock horloge;
    private final NotificationClient notifications;

    @Autowired
    public DemandeService(DepotSamy depot) {
        this(depot, Clock.system(ZoneId.of("America/Toronto")), new NotificationClient("simulation") {
            @Override
            public void envoyerNotification(String message, List<String> destinataires) {
                System.out.println("Notification simulée • " + message);
            }
        });
    }

    public DemandeService(ObjectMapper json, String dossier, Clock horloge, NotificationClient client) {
        this(new DepotSamy(json, dossier), horloge, client);
    }

    private DemandeService(DepotSamy depot, Clock horloge, NotificationClient notifications) {
        this.depot = depot;
        this.horloge = horloge;
        this.notifications = notifications;
    }

    private LocalDate jour() {
        return LocalDate.now(horloge);
    }

    public synchronized List<Candidature> getDemandes(String matricule) {
        DepotSamy.matricule(matricule);
        return depot.demandes().stream().filter(demande -> matricule.equals(demande.getMatricule())).toList();
    }

    private List<OffreEncadrement> offres(List<Candidature> demandes) {
        int nombreAcceptations = (int) demandes.stream()
                .filter(demande -> Integer.valueOf(1).equals(demande.getIdOffre())
                        && demande.getStatut() == ACCEPTEE)
                .count();
        return List.of(new OffreEncadrement(1, "Projet de visualisation", 3, 2, nombreAcceptations),
                new OffreEncadrement(2, "Stage en robotique", 3, 2, 2));
    }

    public synchronized List<OffreEncadrement> offres() {
        return offres(depot.demandes());
    }

    public static void verifierPlace(OffreEncadrement offre) {
        if (offre.estComplete()) {
            throw new IllegalArgumentException("Offre complète. Aucune place disponible.");
        }
    }

    private OffreEncadrement disponible(List<Candidature> liste, int id) {
        OffreEncadrement offre = offres(liste)
                .stream()
                .filter(o -> o.getId() == id)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Offre inconnue."));
        verifierPlace(offre);
        return offre;
    }

    public synchronized Candidature soumettreDemande(String matricule, int id) {
        DepotSamy.matricule(matricule);
        actualiser();
        List<Candidature> liste = depot.demandes();
        OffreEncadrement offre = disponible(liste, id);
        if (liste.stream().anyMatch(demande -> matricule.equals(demande.getMatricule())
                            && Integer.valueOf(id).equals(demande.getIdOffre())
                            && (demande.getStatut() == EN_ATTENTE || demande.getStatut() == ACCEPTEE))) {
            throw new IllegalArgumentException("Une candidature active existe déjà.");
        }
        int numero = liste.stream().mapToInt(Candidature::getId).max().orElse(0) + 1;
        LocalDate date = jour();
        Candidature demande = new Candidature(
                numero, TypeDemande.ENCADREMENT, matricule, null, EN_ATTENTE, date, date.plusDays(14))
                .pourOffre(id, offre.getCredits());
        liste.add(demande);
        depot.enregistrerDemandes(liste);
        return demande;
    }

    public synchronized Candidature repondre(String matricule, int id, StatutDemande choix) {
        actualiser();
        List<Candidature> liste = depot.demandes();
        Candidature demande = liste.stream()
                .filter(a -> a.getId() == id && a.getMatricule().equals(matricule))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Demande inconnue."));
        if (demande.getStatut() != EN_ATTENTE) {
            throw new IllegalArgumentException("Cette demande est clôturée.");
        }
        if (choix == ACCEPTEE) {
            disponible(liste, demande.getIdOffre());
        }
        if (!Set.of(ACCEPTEE, REFUSEE, ANNULEE).contains(choix)) {
            throw new IllegalArgumentException("Réponse invalide.");
        }
        demande.changerStatut(choix);
        depot.enregistrerDemandes(liste);
        return demande;
    }

    public void traiterReponse(Demande demande, PlanSession plan, boolean accepter) {
        if (demande.getType() != TypeDemande.INSCRIPTION || demande.getStatut() != EN_ATTENTE
                || !plan.getMatricule().equals(demande.getMatricule()))
            throw new IllegalArgumentException("Inscription invalide.");
        Section section = plan.getSections()
                .stream()
                .filter(s -> s.getId().equals(demande.getIdSection()))
                .findFirst()
                .orElseThrow();
        if (!accepter) {
            plan.retirer(section);
        }
        demande.changerStatut(accepter ? ACCEPTEE : REFUSEE);
    }

    private void notifier(Demande demande, String message) {
        for (int i = 1; i <= 3; i++) {
            try {
                notifications.envoyerNotification(message, List.of(demande.getMatricule()));
                return;
            } catch (RuntimeException exception) {
                if (i == 3)
                    System.err.println("Notification abandonnée pour la demande " + demande.getId());
            }
        }
    }

    public boolean verifierExpirations(Candidature demande) {
        if (demande.getStatut() != EN_ATTENTE || demande.getDateExpiration() == null) {
            return false;
        }
        if (!jour().isBefore(demande.getDateExpiration())) {
            demande.changerStatut(EXPIREE);
            notifier(demande, "Demande expirée");
            return true;
        }
        if (!demande.isAverti() && !jour().isBefore(demande.getDateExpiration().minusDays(2))) {
            notifier(demande, "Échéance le " + demande.getDateExpiration());
            demande.marquerAverti();
            return true;
        }
        return false;
    }

    @Scheduled(fixedDelay = 60000)
    public synchronized void actualiser() {
        List<Candidature> liste = depot.demandes();
        boolean change = false;
        for (Candidature demande : liste) change |= verifierExpirations(demande);
        if (change) {
            depot.enregistrerDemandes(liste);
        }
    }

    public static class Candidature extends Demande {
        private Integer idOffre;
        private boolean averti;
        private int credits;

        @JsonCreator
        public Candidature(@JsonProperty("id") int id, @JsonProperty("type") TypeDemande type,
                @JsonProperty("matricule") String matricule, @JsonProperty("idSection") String section,
                @JsonProperty("statut") StatutDemande statut, @JsonProperty("dateEnvoi") LocalDate envoi,
                @JsonProperty("dateExpiration") LocalDate expiration) {
            super(id, type, matricule, section, statut, envoi, expiration);
        }

        @Override
        public void changerStatut(StatutDemande etat) {
            super.changerStatut(etat);
            if (etat != StatutDemande.EN_ATTENTE && etat != StatutDemande.ACCEPTEE) {
                credits = 0;
            }
        }

        public Integer getIdOffre() {
            return idOffre;
        }

        public int getCredits() {
            return credits;
        }

        public boolean isAverti() {
            return averti;
        }

        public void marquerAverti() {
            averti = true;
        }

        public Candidature pourOffre(int offre, int valeur) {
            idOffre = offre;
            credits = valeur;
            return this;
        }
    }
}
