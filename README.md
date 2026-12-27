# Gestion des stages

Application Spring Boot avec administration SSR sous Spring MVC/Thymeleaf et suivi CSR par API REST.

## Installation depuis un clone vierge

```powershell
git clone https://github.com/SlimSousou/gestion-stages-iit.git
Set-Location gestion-stages-iit
```

Choisir une seule des deux procédures pour le port 8080. Pour une démonstration immédiate avec un dossier fictif, utiliser le profil demo ci-dessous. Pour vérifier la persistance, suivre la procédure PostgreSQL.

## Lancement local avec Docker Compose

Avec Docker Desktop démarré en mode conteneurs Linux, exécuter depuis la racine du dépôt.

```powershell
docker compose up --build -d --wait
docker compose ps
```

Ouvrir [l'accueil](http://localhost:8080/), [l'administration](http://localhost:8080/admin/internships) ou [le suivi](http://localhost:8080/suivi.html). La base PostgreSQL démarre vide. Les formulaires de fiches ne créent pas de stage. L’écran Stages permet de consulter et d’affecter un stage existant. Le profil demo ci-dessous fournit un stage fictif en mémoire. Pour tester un stage avec PostgreSQL, voir [le guide Compose](docs/DOCKER.md).

Arrêter avec `docker compose down`. Le volume nommé pgdata conserve les données. Seule l'application est publiée sur la boucle locale. Les profils déclarés ne permettent pas une utilisation publique sécurisée.

## Prérequis pour le lancement hors Docker

- Java 17 ou supérieur
- Maven 3.6.3 ou supérieur

Vérifier les versions réellement utilisées par Maven avec `mvn -version`.

## Lancement local

Depuis la racine du projet:

```powershell
mvn spring-boot:run
```

L'application utilise H2 en mode fichier par défaut. Elle est accessible à l'adresse <http://localhost:8080/>. L'API de vérification est disponible sur <http://localhost:8080/api/health> et la console H2 sur <http://localhost:8080/h2-console>.

Pour exécuter les tests et construire le JAR:

```powershell
mvn test
mvn package
```

## Démonstration du suivi

Lancer `mvn spring-boot:run "-Dspring-boot.run.profiles=demo"`, puis ouvrir [le suivi](http://localhost:8080/suivi.html). Choisir Encadrant, identifiant 1, et démarrer le stage. Passer ensuite à Étudiant, identifiant 1, année 2026-2027. Ce profil local utilise une base H2 en mémoire réinitialisée à chaque redémarrage. Le profil ordinaire conserve les données existantes.

Le suivi utilise un profil déclaré sans authentification. Réserver ces parcours aux démonstrations locales. Le démarrage initialise deux étapes pour les stages sans étape. Ces choix P1 restent à valider ensemble.

Consulter [le contrat REST du suivi](docs/API_SUIVI.md) et [la fiche de démonstration et de tests](docs/SUIVI.md).

## Base de données

- Profil par défaut: H2 persistant dans `data/stages`; ce dossier est ignoré par Git.
- Profil `docker`: PostgreSQL. Les variables `DB_URL`, `DB_USERNAME` et `DB_PASSWORD` peuvent remplacer les valeurs locales de développement.

Le profil PostgreSQL est activé avec:

```powershell
mvn spring-boot:run "-Dspring-boot.run.profiles=docker"
```

Une instance PostgreSQL doit alors être démarrée et accessible via `DB_URL`.

## Architecture et conventions

Package racine: `tn.iit.stages`.

- `web.mvc`: contrôleurs SSR et navigation Thymeleaf.
- `web.rest`: endpoints REST et contrôleurs API.
- `dto`: objets d'échange de l'API, sans exposer directement les entités JPA.
- `service`: règles et cas d'usage métier.
- `repository`: accès aux données Spring Data JPA.
- `domain`: entités JPA et types métier.
- `src/main/resources/application*.properties` pour les paramètres des profils Spring.

Les contrôleurs gèrent le protocole et la validation d'entrée; les services portent les règles métier; les repositories assurent la persistance. Les noms de classes et méthodes sont en anglais, tandis que l'interface utilisateur est en français.

Le modèle métier et les contrats partagés SSR/REST proposés pour validation sont décrits dans [docs/CONTRAT_P1.md](docs/CONTRAT_P1.md). La section de vérification P2 distingue le comportement intégré des choix restant à valider en binôme.

## Rapport et soutenance

Le [rapport commun de 17 pages](docs/p3/RAPPORT.pdf) est un brouillon à relire en binôme. La [source HTML](docs/p3/RAPPORT.html) contient les six diagrammes SVG. Pour régénérer le PDF, ouvrir le fichier local dans Chrome et imprimer en A4 à 100 %, sans marges ni en-têtes du navigateur, avec les arrière-plans.

Consulter [la matrice d’audit](docs/p3/AUDIT.md) pour les preuves par révision et [le script de soutenance](docs/p3/SOUTENANCE.md) pour la vidéo, les questions et la checklist.

## Travail à deux et GitHub

- Slim Sousou: parcours d'administration SSR, gestion des étudiants/enseignants/entreprises, affectations et consultation/statistiques.
- Mohamed Chebbi: parcours de suivi, API REST et interface CSR.
- Les deux membres valident ensemble le modèle métier et les contrats partagés avant de développer les fonctionnalités.
- Créer une branche par tâche (`feature/slim-...`, `feature/mohamed-...`), pousser la branche et ouvrir une Pull Request vers `main`. L'autre membre relit et vérifie les tests avant la fusion.

Le clone configure déjà origin. Créer une branche dédiée depuis main synchronisée, pousser cette branche et ouvrir une PR. Ne jamais pousser directement sur main.

Voir la [matrice de conformité](docs/p3/CONFORMITE.md) pour les preuves du clone vierge et les limites de livraison.