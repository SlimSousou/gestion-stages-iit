# Matrice de conformité et essai de livraison

Révision [efef165](https://github.com/SlimSousou/gestion-stages-iit/commit/efef1659737e804706f4dc0697df8a506c65ab5d) de main, vérifiée le 27 décembre 2026. Les PR #16 et #18 ont été fusionnées par Slim. Les issues #15 et #17 sont closes.

**Portée.** Aucun énoncé original distinct du professeur ne figure dans le clone ni dans les documents du workspace. La colonne « Exigence » résume le [plan du binôme](../../PLAN_TRAVAIL.md), sauf les lignes explicitement marquées P1 (propositions du [contrat](../CONTRAT_P1.md)) ou « à confirmer ». Les consignes externes, la forme exacte de la remise et les mentions institutionnelles ne peuvent pas être certifiées.

Les chemins Java sont relatifs à `src/main/java/tn/iit/stages/`. Les ressources sont sous `src/main/resources/`.

| Exigence et source | Fonction | Fichiers | Responsable | Preuve | Statut | Suite nécessaire |
| --- | --- | --- | --- | --- | --- | --- |
| P0, application exécutable | Maven et Spring Boot | pom.xml, StageManagementApplication.java | Binôme | JAR compilé et lancé sur clone GitHub | Vérifié | Conserver la révision testée |
| P1, modèle commun | Stage, étudiant, entreprise, enseignant et historique | domain/Internship.java, docs/CONTRAT_P1.md | Binôme | Tests de relations et d’unicité, affichage croisé | Technique vérifiée | Consigner les décisions communes |
| S1 et S3, gestion des fiches | Formulaires SSR de création, lecture, modification, suppression | web/mvc/*AdminController.java, templates/admin/ | Slim | Trois cycles CRUD Chrome, refus des trois formulaires vides | Vérifié | Aucune sur ces cas |
| S2, affectation et statistiques | Changement de l’enseignant et consultation | web/mvc/InternshipAdminController.java, service/InternshipService.java | Slim | Affectation temporaire et retour à l’enseignant 1 relus en REST, statistiques à zéro puis statut final SSR | Vérifié | Aucune sur ces cas |
| P1, créer un stage | Service create et initialisation SQL | service/InternshipService.java, tracking-demo.sql | Slim | Service testé, base vide et absence de formulaire constatées | Partiel | Confirmer le besoin d’un écran avec le professeur |
| M1, suivi persistant | Déclarations, liens, réunions, observations, étapes | service/TrackingService.java, domain/Milestone.java, repository/ | Mohamed | TrackingIntegrationTests puis relecture après recréation | Vérifié | Confirmer les deux étapes et les liens seuls |
| M2, API et contrats | DTO, routes, erreurs HTTP | web/rest/TrackingController.java, web/rest/TrackingErrors.java, dto/TrackingRequests.java | Mohamed | Cinq tests MockMvc du suivi et requêtes réelles 400, 403, 404, 409 | Vérifié | Maintenir docs/API_SUIVI.md |
| M3, rendu client | Sélection du profil et actions Fetch | static/suivi.html, static/suivi.js, static/suivi.css | Mohamed | Chrome H2 et PostgreSQL, fenêtres de 1280 et 375 pixels | Vérifié sur scénario | Aucun audit exhaustif d’accessibilité |
| P1, rôle et identité | Vérification du rôle déclaré et du rattachement | service/TrackingActor.java, web/rest/DemoActorConverter.java | Binôme | Rôle étudiant interdit sur PATCH, accès administratif sans connexion | Authentification absente | Confirmer le périmètre local. Ne pas utiliser de données réelles |
| P2, lancement et base | Deux services Compose et volume PostgreSQL | Dockerfile, compose.yaml, tests/compose.ps1 | Binôme, réalisation Mohamed | Services sains, données retrouvées après down et up | Vérifié | Conserver le nom du projet et son volume |
| P3, 15 à 20 pages hors annexes | Rapport et six figures commentées | RAPPORT.html, RAPPORT.pdf | Binôme | 17 pages, deux séquences et quatre vues de conception | Brouillon | Relire ensemble et compléter la présentation institutionnelle |
| P3, vidéo SSR, CSR et Docker | Déroulé minuté et questions | SOUTENANCE.md | Binôme | Script présent, aucun enregistrement dans le clone | À réaliser | Filmer et contrôler le lien de remise |
| Collaboration GitHub | Branches, revue et protection de main | PLAN_TRAVAIL.md, historique GitHub | Binôme et propriétaire | PR fusionnées, main signalée non protégée. Aucune revue formelle enregistrée sur #16 et #18 | Partiel | Propriétaire à consulter pour la protection et les approbations |
| CI/CD, à confirmer | Vérification Maven locale et construction Docker | pom.xml, Dockerfile | Binôme | Aucun workflow Actions ni run observé | Non spécifié par le plan | Vérifier l’énoncé avant tout ajout |

## Preuves du clone vierge

Le clone indépendant a été créé depuis GitHub avec Git sur Windows. Les outils, les images de base et les caches Maven et Docker étaient déjà disponibles. Ce test valide une copie neuve du dépôt avec une base vide, pas une machine dépourvue de prérequis.

1. Maven sous Java 21 a produit le JAR après 22 tests réussis, sans échec, erreur ni omission. La construction Java 17 dans Docker a aussi exécuté les mêmes 22 tests avec succès.
2. Le JAR lancé avec le profil demo et le scénario tests/tracking.cjs ont validé les deux rôles sur H2. Le scénario Compose a testé Chrome puis les données sur PostgreSQL 16. L’erreur 404 pour l’étudiant inconnu est volontaire.
3. Un second projet Compose a servi au contrôle complémentaire dans Chrome. Avant import, la requête SQL comptait zéro stage et la page affichait « Aucun stage enregistré ». Après chargement du jeu fictif, les formulaires de fiches ont permis les trois CRUD et la réaffectation vérifiée via GET /api/v1/internships/1.
4. Sur le stage prévu, les PATCH avec statut numérique, profil étudiant et clôture prématurée ont donné respectivement 400, 403 et 409. La relecture indiquait toujours PLANNED.
5. Après recréation dans le scénario automatisé, le statut COMPLETED était visible dans l’API et l’interface SSR. Deux approbations, un avancement, un lien, une réunion et deux retours étaient présents. Les conteneurs de test ont été arrêtés sans suppression de volumes.

## Démarrer sans dossier existant

Choisir le profil demo en mémoire ou suivre [la procédure PostgreSQL sur base dédiée](../DOCKER.md). Le SQL insère le premier stage et ses références. La recréation du seul service app initialise les étapes. Ne pas exécuter l’import sur une base de travail. Les actions et les identifiants sont détaillés dans [le scénario de soutenance](SOUTENANCE.md).
