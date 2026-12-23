# Tableau des écarts (D5)

Une ligne par écart entre la conception de la phase 2 et le code livré.
Colonnes : **ce que la conception prévoyait · ce que le code fait · la raison ·
lequel a été corrigé** (conception ou code).

| # | Prévu (phase 2) | Fait (code) | Raison | Corrigé |
|---|---|---|---|---|
| 1 | Client de bureau JavaFX (C4 niveau 2) | Frontend web statique (HTML/CSS/JS) servi par Spring Boot ; backend REST sous `/api` | Forme d'application validée : « application web avec serveur » | Conception (B1 niveau 2) |
| 2 | B3 nomme la classe `ServiceOffre` | La classe s'appelle `OffreService` | Aligner le code sur B2 (`OffreService`) | Code (suit B2) |
| 3 | `OffreService.getOffre(session) : List<Section>` | `OffreService.consulterOffre(session) : List<CoursOffert>` (avec marqueur « non offert ») | T22 (E11) exige de signaler un cours « non offert » | Conception (B2, vue principale) |
| 4 | `ResultatVerification` avec `etat` et `messages` | `ResultatVerification` porte des `Constat` (gravité, motif, alternative) ; `etat()` dérivé ; `marquerNonVerifie()` | Reprendre les vérificateurs du prototype + état `NON_VERIFIE` (T03) | Conception (B2) |
| 5 | Deux classes `VerificateurAdmissibilite` et `VerificateurRegles` (prototype) | Logique reprise dans `ContrainteService` (`verifierPrealables`, `verifierHoraire`, `verifierPlafond`, `verifierBlocs`, `estTempsPlein`) | B2 centralise les règles dans une seule classe testable | Conception (B2) |
| 6 | Composant C-11 `RepertoireClient` unique | Interface `Repertoire` + implémentation `RepertoireClient` + `PlanifiumHttpClient` (transport HTTP) | Tester sans réseau (bouchon Planifium, DS-8) et séparer transport/logique | Conception (B1 niveau 3) |
| 7 | Catalogue lu en une requête | L'API Planifium pagine (`limit`/`skip`) : `obtenirCatalogue()` pagine et met en cache une copie datée ; la recherche utilise le sigle exact et le filtre `?name=` | L'endpoint `/courses` renvoie 100 cours par page par défaut | Code |
| 8 | Base PostgreSQL via `DepotDonnees` (B4) | Données en mémoire + copie datée JSON (`data/catalogue-copie.json`) | La phase 3 cible l'intégration Planifium ; PostgreSQL reporté | Conception (B4) |
