# JobBoard — communication synchrone avec Eureka et OpenFeign

Projet d'atelier Spring Cloud : un candidat postule à une offre. Le service `candidature-service` vérifie les deux ressources par OpenFeign, en utilisant leurs noms Eureka (aucune URL de fournisseur codée en dur), puis enregistre la candidature dans sa propre base.

## Architecture

| Service | Port | Nom Eureka | Rôle | Swagger |
|---|---:|---|---|---|
| Eureka Server | 8761 | — | Registre des services | Tableau : <http://localhost:8761> |
| candidat-service | 8081 | `CANDIDAT-SERVICE` | Fournit les candidats | <http://localhost:8081/swagger-ui.html> |
| job-service | 8082 | `JOB-SERVICE` | Fournit et ferme les offres | <http://localhost:8082/swagger-ui.html> |
| candidature-service | 8085 | `CANDIDATURE-SERVICE` | Vérifie et enregistre les candidatures | <http://localhost:8085/swagger-ui.html> |
| notification-service | 8092 | `NOTIFICATION-SERVICE` | Service existant déplacé pour libérer 8085 | <http://localhost:8092/health> |

Le nom `CANDIDATURE-SERVICE` corrige la faute `CANDITATURE` présente dans le document de l'atelier. La Gateway existante reste indépendante du flux Feign.

## Structure de `candidature-service`

```text
com.esprit.candidature
├── api/             # Contrôleur REST et format des erreurs
├── dto/             # Address, Candidate, CandidatureRequest/Response,
│                    # CategoryResponse, JobResponse (+ détails et mise à jour)
├── entity/          # CandidatureEntity
├── exception/       # Exceptions métier
├── foreignClient/   # CandidatClient et JobClient (OpenFeign)
├── repository/      # CandidatureRepository
└── service/         # CandidatureService et règles métier
```

`CategoryResponse` est fourni comme DTO, mais n'est pas encore inclus dans `JobResponse` : le JSON Job défini par le sujet ne contient pas de catégorie.

## Prérequis et bases de données

- Java 17 ou supérieur et Maven Wrapper (fourni). Les modules Java sont configurés pour compiler avec le JDK 17.
- Par défaut, les services candidat, job et candidature utilisent chacun leur base H2 en mémoire. Les données de démonstration sont créées au démarrage; les candidatures disparaissent au redémarrage.
- Pour utiliser MySQL avec `job-service`, créer la base `job_db`, puis activer le profil `mysql`. Les identifiants sont lus dans `JOB_DATABASE_USERNAME` et `JOB_DATABASE_PASSWORD` (ne pas les committer) :

```sql
CREATE DATABASE job_db;
```

## Démarrage local

Lancer chaque commande dans un terminal séparé, depuis la racine du dépôt, dans cet ordre.

**1. Eureka**

```powershell
cd Backend\eureka-server
.\mvnw.cmd spring-boot:run
```

**2. Candidat**

```powershell
cd Backend\microservices\candidat-service
.\mvnw.cmd spring-boot:run
```

**3. Job** (H2 par défaut)

```powershell
cd Backend\microservices\job-service
.\mvnw.cmd spring-boot:run
```

Pour MySQL, créer la base `job_db`, définir les variables d'environnement et lancer plutôt :

```powershell
$env:JOB_DATABASE_USERNAME = "root"
$env:JOB_DATABASE_PASSWORD = "votre-mot-de-passe"
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--spring.profiles.active=mysql"
```

**4. Candidature**

```powershell
cd Backend\microservices\candidature-service
.\mvnw.cmd spring-boot:run
```

Attendre l'enregistrement de `CANDIDAT-SERVICE`, `JOB-SERVICE` et `CANDIDATURE-SERVICE` dans <http://localhost:8761>. Le service Candidature expose le lien Swagger comme page de statut de son instance Eureka.

## URLs à tester

- Récupérer le candidat de démonstration : `GET http://localhost:8081/mic1/candidates/1`
- Récupérer l'offre de démonstration : `GET http://localhost:8082/api/jobs/1`
- Démontrer l'appel Feign candidat : `GET http://localhost:8085/mic3/candidature/candidat/1`
- Liste : `GET http://localhost:8085/mic3/candidature/applications`
- Détail enrichi candidat + offre : `GET http://localhost:8085/mic3/candidature/applications/1`
- Swagger UI et spécification OpenAPI : `http://localhost:8085/swagger-ui.html` et `http://localhost:8085/v3/api-docs`

Création (réponse `201 Created`, date facultative, format `yyyy-MM-dd`) :

```powershell
$body = @{
    candidateId = 1
    jobId = 1
    motivation = "Je souhaite rejoindre votre équipe."
} | ConvertTo-Json

Invoke-RestMethod `
    -Method Post `
    -Uri http://localhost:8085/mic3/candidature/applications `
    -ContentType "application/json" `
    -Body $body
```

Filtrer avec `?candidateId=1` ou `?jobId=1`. Modifier avec `PUT /mic3/candidature/applications/{id}` (un ou deux champs parmi `motivation` et `applicationDate`) et retirer avec `DELETE /mic3/candidature/applications/{id}`.

Fermer l'offre pour vérifier la règle métier, puis remettre `available=true` :

```powershell
Invoke-RestMethod -Method Patch `
  -Uri "http://localhost:8082/api/jobs/1/availability?available=false"
```

## Règles et erreurs

| Situation | Réponse |
|---|---:|
| Candidat et offre existent, offre disponible | `201 Created` |
| Candidat ou offre distant introuvable | `404 Not Found` |
| Offre indisponible ou candidature en double | `409 Conflict` |
| Date de candidature future / requête invalide | `400 Bad Request` |
| Service fournisseur absent ou inaccessible | `503 Service Unavailable` |
| JSON distant impossible à décoder | `502 Bad Gateway` |

La contrainte unique `(candidate_id, job_id)` en base complète le contrôle applicatif contre les doublons concurrents.

## Vérification de build

Depuis la racine, avec Java 17 :

```powershell
.\Backend\eureka-server\mvnw.cmd -f Backend\eureka-server\pom.xml test
.\Backend\microservices\candidat-service\mvnw.cmd -f Backend\microservices\candidat-service\pom.xml test
.\Backend\microservices\job-service\mvnw.cmd -f Backend\microservices\job-service\pom.xml test
.\Backend\microservices\candidature-service\mvnw.cmd -f Backend\microservices\candidature-service\pom.xml test
```

## Livrable de l'atelier

1. Démarrer les quatre services principaux et capturer le dashboard Eureka avec les trois services métier en `UP`.
2. Depuis Swagger de Candidature, envoyer un POST valide et capturer la réponse `201`.
3. Renvoyer le même POST (ou fermer l'offre puis postuler) et capturer la réponse `409`.
4. Inclure les deux clients Feign sans URL directe, les DTOs, les endpoints, les règles d'erreur et ces instructions dans le dépôt GitHub.

### Captures de validation

**Dashboard Eureka** — les trois services métier sont enregistrés avec le statut `UP`.

<img src="./docs/screenshots/eureka-dashboard.png" alt="Dashboard Eureka avec Candidat, Candidature et Job en UP" width="100%">

**Création d'une candidature** — Swagger retourne `201 Created`.

<img src="./docs/screenshots/candidature-post-201.png" alt="Réponse 201 à la création d'une candidature" width="100%">

**Candidature en doublon** — le même candidat postule une seconde fois à la même offre; Swagger retourne `409 Conflict`.

<img src="./docs/screenshots/candidature-duplicate-409.png" alt="Réponse 409 pour une candidature en doublon" width="100%">
