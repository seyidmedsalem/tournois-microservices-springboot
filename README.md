
# Plateforme de Tournois Sportifs (Spring Boot Microservices)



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
mvn -q -pl discovery-service -am spring-boot:run
# 2) Lancer Config Server
mvn -q -pl config-service -am spring-boot:run
# 3) Lancer les services métiers & gateway (dans 4 terminaux)
mvn -q -pl equipe-service -am spring-boot:run
mvn -q -pl tournoi-service -am spring-boot:run
mvn -q -pl match-service -am spring-boot:run
mvn -q -pl gateway-service -am spring-boot:run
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

qui retourne: `{ match, equipe1, equipe2, tournoi }`.

## Tests unitaires (bonus)

- Exemple de test `@WebMvcTest` dans `equipe-service`.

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
- Base de données: **H2** en mode fichier par service (simple à dockeriser).
- Config centralisée: `config-repo` monté dans le conteneur du `config-service`.
