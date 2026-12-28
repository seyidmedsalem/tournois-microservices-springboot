
# Plateforme de Tournois Sportifs (Spring Boot Microservices)

**But du projet :** aider un club ou une école à organiser son tournoi de A à Z. On inscrit les équipes,
on crée le calendrier, on saisit les résultats des matchs, et le classement se calcule tout seul jusqu'au champion.

## Application web

```bash
./demarrer.sh
```

Le script compile le projet, démarre les six services et ouvre http://localhost:8888.
`Ctrl+C` arrête tout. Avec Docker, l'adresse est la même.

L'interface est servie par la gateway (`gateway-service/src/main/resources/static`), en HTML, CSS et
JavaScript, sans installation supplémentaire. Elle passe par les routes `/api` décrites plus bas.



## Architecture

- **config-service** (9999) : Spring Cloud Config Server (mode *native* sur le dossier `config-repo`).
- **discovery-service** (8761) : Eureka Server.
- **gateway-service** (8888) : Spring Cloud Gateway avec routage vers les services.
- **equipe-service** (7771) : CRUD Equipes (idEquipe, nom, coach, ville).
- **tournoi-service** (7772) : CRUD Tournois (idTournois, nom, dateDebut, sport).
- **match-service** (7773) : CRUD Matchs (idMatch, idTournois, idEquipe1, idEquipe2, dateMatch, scoreEquipe1, scoreEquipe2) + endpoint `/matchs/{id}/detail` qui enrichit via **OpenFeign** en appelant `equipe-service` et `tournoi-service`.

## Démarrage local (sans Docker)

> Pré-requis: JDK 17, Maven 3.9+

```bash
# 1) Lancer Eureka
mvn -q -pl discovery-service spring-boot:run
# 2) Lancer Config Server
mvn -q -pl config-service spring-boot:run
# 3) Lancer les services métiers & gateway (dans 4 terminaux)
mvn -q -pl equipe-service spring-boot:run
mvn -q -pl tournoi-service spring-boot:run
mvn -q -pl match-service spring-boot:run
mvn -q -pl gateway-service spring-boot:run
```

- Eureka: http://localhost:8761
- Gateway:
  - `GET http://localhost:8888/api/equipes` → `equipe-service`
  - `GET http://localhost:8888/api/tournois` → `tournoi-service`
  - `GET http://localhost:8888/api/matchs` → `match-service`

> Données de démo chargées automatiquement au démarrage.

## Démarrage avec Docker Compose

```bash
# Build des images et lancement
docker compose up --build -d

# Logs d'un service
docker compose logs -f match-service
```

> Les services sont disponibles sur les mêmes ports que ci-dessus.

## Structure du repo

```
config-repo/                 # Config centralisée (native)
config-service/              # @EnableConfigServer
discovery-service/           # @EnableEurekaServer
gateway-service/             # Spring Cloud Gateway + Discovery Locator
(equipe|tournoi|match)-service/ # Services métiers (H2, JPA, Web)
```

## OpenFeign

- `match-service` déclare deux clients Feign:
  - `@FeignClient(name = "equipe-service", path = "/equipes")`
  - `@FeignClient(name = "tournoi-service", path = "/tournois")`

et un endpoint d'agrégation:

```
GET /matchs/{id}/detail
```

qui retourne: `{ match, equipe1, equipe2, tournoi }`. Si un service distant est en panne, les
données disponibles sont quand même renvoyées, avec un champ `warning`.

## Gestion d'un tournoi

Toutes les routes passent par la gateway (`http://localhost:8888/api`).

| Méthode | Route | Rôle |
|---|---|---|
| `GET` | `/equipes?ville=Nouakchott` | Filtrer les équipes par ville |
| `GET` | `/tournois?sport=Football` | Filtrer les tournois par sport |
| `GET` | `/matchs?idTournois=1&idEquipe=2&statut=PLANIFIE` | Filtrer les matchs (critères combinables) |
| `POST` | `/matchs/calendrier` | Générer toutes les rencontres d'un tournoi |
| `PATCH` | `/matchs/{id}/score` | Saisir le résultat d'un match |
| `GET` | `/matchs/classement/{idTournois}` | Classement calculé à partir des matchs terminés |

```bash
curl -X POST http://localhost:8888/api/tournois -H 'Content-Type: application/json' \
  -d '{"nom":"Ligue","dateDebut":"2027-01-09","sport":"Football"}'

# intervalleJours (7 par défaut) et allerRetour (false par défaut) sont facultatifs
curl -X POST http://localhost:8888/api/matchs/calendrier -H 'Content-Type: application/json' \
  -d '{"idTournois":3,"idEquipes":[1,2,3],"premiereJournee":"2027-01-09T15:00:00","intervalleJours":7,"allerRetour":false}'

curl -X PATCH http://localhost:8888/api/matchs/8/score -H 'Content-Type: application/json' \
  -d '{"scoreEquipe1":2,"scoreEquipe2":1}'

curl http://localhost:8888/api/matchs/classement/3
```

- Classement : victoire 3 pts, nul 1 pt ; départage par différence puis points marqués.
- Un match est `TERMINE` quand ses deux scores sont saisis, sinon `PLANIFIE`.
- Erreurs au format `application/problem+json` : `400` données invalides ou équipe/tournoi inexistant,
  `409` calendrier déjà généré, `503` service distant injoignable.

## Documentation Swagger

- Équipes : http://localhost:7771/swagger-ui.html
- Tournois : http://localhost:7772/swagger-ui.html
- Matchs : http://localhost:7773/swagger-ui.html

## Tests

```bash
mvn verify
```

Les tests couvrent les contrôleurs, la génération du calendrier et le calcul du classement.
GitHub Actions les relance à chaque push sur `main` et à chaque pull request.

## Pousser sur GitHub (exigé par l'examen)

```bash
git init
git add .
git commit -m "Init: plateforme tournois sportifs (Spring Boot microservices)"
git branch -M main
git remote add origin https://github.com/<votre-user>/<votre-repo>.git
git push -u origin main
```


## Notes

- Package Java: `com.seyid.microapp` (préférence utilisateur).
- Base de données: **H2** en mémoire, une par service (les données sont réinitialisées à chaque redémarrage).
- Adresses configurables par variables d'environnement : `EUREKA_URL`, `CONFIG_URL`, `CONFIG_REPO`.
- Config centralisée: `config-repo` monté dans le conteneur du `config-service`.
