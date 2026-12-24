# Conception raffinée — B1 mis à jour (phase 3)

La phase 3 a confirmé l'architecture de B1 (C4 niveau 3) et l'a précisée avec
les **paquets réels du code** (`phase3/application/src/main/java/ca/udem/ift2255/planif`).
Chaque composant de B1 correspond à un paquet ou à une classe du code.

## Correspondance B1 → paquets du code

| ID | Composant B1 | Paquet / classe Java |
|---|---|---|
| C-01 | ProfilControleur | `controleur.ProfilControleur` |
| C-02 | OffreControleur | `controleur.OffreControleur` |
| C-03 | DemandeControleur | `controleur.DemandeControleur` |
| C-04 | PlanControleur | `controleur.PlanControleur` |
| C-05 | ProfilService | `service.ProfilService` |
| C-06 | OffreService | `service.OffreService` |
| C-07 | DemandeService | `service.DemandeService` |
| C-08 | PlanService | `service.PlanService` |
| C-09 | ContrainteService | `service.ContrainteService` |
| C-10 | Dépôts de données | `depot.DepotDonnees` |
| C-11 | RepertoireClient | `client.Repertoire` (interface) + `client.RepertoireClient` |
| C-12 | InscriptionClient | `client.InscriptionClient` |
| C-13 | CalendrierClient | `client.CalendrierClient` |
| C-14 | NotificationClient | `client.NotificationClient` |
| — | (transport HTTP) | `client.PlanifiumHttpClient` + `client.HttpCoursClient` |
| — | Modèle du domaine | `modele.*` (Cours, Section, Session, PlanSession, …) |

## Précisions apportées par l'implémentation

1. **Frontend web, pas de bureau** — Le client de bureau JavaFX du C4 niveau 2 est
   remplacé par un frontend web statique (HTML/CSS/JS, un fichier `.js` par cas
   d'utilisation) servi par Spring Boot. Le backend expose une API REST sous `/api`.

2. **`RepertoireClient` scindé** — Pour tester sans réseau (B3, DS-8), le composant
   C-11 est scindé en une interface `Repertoire` (remplaçable par un bouchon) et
   l'implémentation `RepertoireClient`, qui délègue le transport à `PlanifiumHttpClient`.

3. **Les règles regroupées dans `ContrainteService`** — Les vérificateurs du prototype
   (`VerificateurAdmissibilite`, `VerificateurRegles`) sont repris dans `ContrainteService`
   (`verifierPrealables`, `verifierHoraire`, `verifierPlafond`, `verifierBlocs`,
   `estTempsPlein`), comme prévu par B2.

4. **Copie datée du catalogue** — `RepertoireClient` gère la panne de Planifium
   (délai de 5 s, une reprise, puis copie datée) conformément à H1 et H2.

La source du diagramme de composants est dans `diagrammes/B1_composants_code.puml`.
