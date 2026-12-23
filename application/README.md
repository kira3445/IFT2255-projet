# Planificateur de session — application (phase 3)

Backend **Spring Boot** (API REST) et **frontend web statique** de la plateforme
de planification des études. Le backend interroge réellement l'**API Planifium**
et se comporte correctement quand elle fait défaut (copie datée du catalogue).

## 1. Démarrer l'application

### Avec Docker (un poste qui n'a que Docker)

```bash
docker compose up --build
```

Ouvrir ensuite : **http://localhost:8080**

### Sans Docker (Java 17 + Maven)

```bash
mvn -f application/pom.xml spring-boot:run
```

Ouvrir ensuite : **http://localhost:8080**

## 2. Lancer les tests

### Dans le conteneur

```bash
docker compose run --rm tests
```

### Sans Docker

```bash
mvn -f application/pom.xml test
```

Les tests unitaires couvrent B3 (style AAA, sans heure réelle ni service externe).
Les 5 tests de MHD : `T14` (`SectionTest`), `T19` et `T22` (`OffreServiceTest`),
`T20` (`CalculateurChargeTest`), `T23` (`RepertoireClientTest`).

## 3. Variables d'environnement

| Variable | Rôle | Valeur par défaut |
|---|---|---|
| `PLANIFIUM_API_URL` | URL de base de l'API Planifium | `https://planifium-api.onrender.com/api/v1` |
| `PLANIFIUM_TIMEOUT_SECONDS` | Délai maximal d'une requête (H1) | `5` |
| `COPIE_CATALOGUE` | Fichier de la copie datée du catalogue | `data/catalogue-copie.json` |
| `SESSION_PAR_DEFAUT` | Session courante (ex. `A26`) | `A26` |

Le fichier d'exemple est **`.env.example`** (copier en `.env` pour l'adapter).

## 4. Les six cas d'utilisation et comment les essayer

1. **Chercher un cours** (imposé, MHD) — onglet « 🔍 Chercher un cours » :
   saisir un sigle (ex. `IFT2255`) ou un mot-clé (ex. `génie logiciel`), puis
   cliquer sur un résultat pour voir la fiche (préalables, horaires, places).
   Un sigle inconnu affiche un message clair.
2. **Ajouter un cours** (imposé) — onglet « ➕ Ajouter un cours ».
3. **Valider un choix de cours** — onglet « ✅ Valider un choix ».
4. **Retirer un cours** — onglet « ➖ Retirer un cours ».
5. **Importer un relevé** — onglet « 📄 Importer un relevé ».
6. **Postuler à une offre** — onglet « 📨 Postuler à une offre ».

## 5. Sources des diagrammes de séquence

`docs/phase3/diagrammes/` — fichiers PlantUML (`.puml`) et exports PNG :

- `sequence-chercher-cours.puml` / `.png` — « Chercher un cours » (avec `alt`
  pour la panne de Planifium) ;
- `B1_composants_code.puml` / `.png` — B1 (C4 niveau 3) mis à jour.

## 6. Endpoints principaux

| Méthode | Endpoint | Description |
|---|---|---|
| `GET` | `/api/cours?q={terme}` | Recherche par sigle exact ou mot-clé |
| `GET` | `/api/cours/{sigle}` | Fiche d'un cours (404 si sigle inconnu) |
| `GET` | `/api/offre?session={code}` | Offre consolidée d'une session |
| `GET` | `/api/profil/{matricule}` | Profil de la personne étudiante |
| `GET` | `/api/plan?matricule=&session=` | Plan de session |
| `GET` | `/api/demandes?matricule=` | Demandes de la personne étudiante |
