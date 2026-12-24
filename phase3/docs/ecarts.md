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
| 9 | Section : un seul jour, `heureDebut`, `heureFin` (B2), et une section = un objet | Une section Planifium avec plusieurs rencontres donne plusieurs objets `Section` regroupés par identifiant ; `PlanSession` compte le cours une fois et le retrait enlève toutes ses séances | Dans Planifium, IFT2255 a trois rencontres par semaine à l'hiver 2027 | Conception (B2) |
| 10 | `ajouterCours(plan, section)` | `ajouterCours(matricule, codeSession, codeCours, idSection)` | Le client envoie des identifiants ; `PlanService` trouve la section et le plan | Conception (B2) |
| 11 | `DepotDonnees` : enregistrements seulement | Ajout de `trouverPlan(matricule, codeSession)` | Sans lecture, le plan ne peut pas être affiché ni modifié | Conception (B2) |
| 12 | Plafond de crédits fourni par une source externe (H-02) | Plafond et blocs lus dans `Programme`, avec des données de démonstration dans `ContrainteService` | La composition officielle du programme n'est pas disponible dans le projet | Conception (hypothèse H-02) |
| 13 | `EtatVerification` : VALIDE, AVERTISSEMENT, BLOQUANT, NON_VERIFIE | La gravité retenue est VALIDE, AVERTISSEMENT, NON_VERIFIE, BLOQUANT (dans `ResultatVerification.etat()`) | Un refus doit l'emporter sur une donnée non vérifiée | Code |
| 14 | `ContrainteService` sans date limite (B2) | `verifierDateLimite(session, operation)` | Tests T11 à T13, ajout et retrait | Conception (B2) |
| 15 | Pas de règle pour le temps plein après un retrait ni pour la charge (B2) | `verifierTempsPlein(plan, aRetirer, session)` et `verifierCharge(etudiant, cours)` | Tests T10 et T18 | Conception (B2) |
| 16 | Pas de validation du plan complet ni d'aperçu du retrait (B2) | `validerPlan` retourne un résultat par règle ; `apercuRetrait` montre les conséquences sans modifier | Cas « Valider un choix » et « Retirer un cours » | Conception (B2) |
| 17 | `PlanControleur` : `getPlan` et `modifierPlan` (B2) | Une route par action : plan, ajout, suggestions, validation, aperçu du retrait, retrait | Une réponse claire par action | Conception (B2) |
| 18 | Dates limites obtenues de `CalendrierClient` (B1) | `CalendrierClient` retourne des dates simulées ; celles d'Hiver 2027 (19 janvier et 12 mars) sont inventées pour la démonstration | Aucune source pour ces dates dans le projet | Code (à remplacer) |
| 19 | Noms de B3 : `ValidateurCredits`, `VerificateurPrealables`, `GenerateurPlan`, etc. | `ContrainteService`, `PlanService`, `PlanSession.ajouter` et `retirer` (voir `b3-revise.md`) | B3 n'utilisait pas les noms de B2 | Conception (B3) |
| 20 | T08 : bloc optionnel plein avec le relevé d'Ana (DS-1) | ECN1000 ajouté au relevé pour ce test | Sans lui, le refus attendu ne peut pas se produire | Conception (B3, DS-5) |
| 21 | T24 : 4 suggestions sans conflit avec DS-4 | Section IFT2015-B ajoutée le mardi ; le test compte les séances (IFT2255 en a deux) | IFT2015-A chevauche IFT2255-A dans DS-4 | Conception (B3, DS-4) |
| 22 | Profils et demandes conservés par `DepotDonnees` / PostgreSQL (B4) | Fichiers JSON dans `data/dossiers` (`DepotSamy`), volume Docker `dossiers` ; les plans restent en mémoire | Conserver le relevé et les demandes sans base de données | Conception (B4) |
| 23 | Notification et inscription par des services externes (B1) | Clients simulés | Aucun service réel disponible | Conception (B1) |
| 24 | B3 : 25 cas de test | 7 tests ajoutés dans `PlanServiceTest` (chemins normaux et d'échec pour ajouter, valider et retirer) | Couvrir un chemin normal et un chemin d'échec par cas | Conception (B3) |
