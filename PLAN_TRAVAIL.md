# Plan de travail - Gestion des stages

## Objectif

Organiser le mini-projet Spring Boot à deux avant le démarrage du développement. La répartition suit deux parcours métier afin que chaque membre puisse livrer une fonctionnalité complète, tout en gardant une architecture commune.

## Répartition des responsabilités

| Membre | Responsabilité principale | Livrables de code |
| --- | --- | --- |
| **Slim Sousou** | Administration pédagogique et interface SSR | Gestion des étudiants, enseignants et entreprises; affectation d'un enseignant à un étudiant; consultation des stages et statistiques; contrôleurs Spring MVC, pages Thymeleaf et formulaires. Services, repositories et tests associés à ce périmètre. |
| **Mohamed Chebbi** | Suivi des stages et interface REST/CSR | Consultation du stage côté étudiant; déclarations d'avancement et liens de livrables; réunions, observations, recommandations et validation des étapes côté encadrant; DTO, contrôleurs REST, interface CSR et tests associés. Services, repositories et entités propres au suivi. |

## Responsabilités communes

- Définir ensemble le modèle métier minimal et les règles qui traversent les deux parcours: un étudiant, son stage, son entreprise et son enseignant encadrant.
- S'accorder avant le développement sur les noms des entités, les relations JPA, les statuts de progression et les contrats de service partagés.
- Garder une architecture en couches cohérente: web (MVC/REST), services métier, repositories et entités JPA; ne pas placer de logique métier dans les contrôleurs.
- Intégrer les deux parcours, résoudre les conflits ensemble et vérifier le démarrage de l'application après chaque fusion.
- Réaliser les diagrammes UML et la vidéo de présentation ensemble; chacun rédige et explique la partie du rapport correspondant à son périmètre.

## Ordre de réalisation

### Étape 0 - Cadrage et socle

À faire ensemble avant les fonctionnalités:

- Créer le dépôt GitHub et décider du nom du package racine, des conventions de nommage et des versions Java/Spring Boot.
- Valider le modèle initial: `Etudiant`, `Enseignant`, `Entreprise`, `Stage`, puis les objets de suivi nécessaires (réunion, avancement, observation/livrable selon le modèle retenu).
- Décider des responsabilités et cardinalités des relations, des statuts du stage et des validations attendues.
- Créer le squelette Spring Boot, la configuration de base, la persistance et un README avec les commandes de lancement.
- Noter les contrats des services partagés et les premières routes REST avant de développer les écrans qui les utilisent.

**Point de passage:** l'application démarre, les deux membres valident le modèle et le contrat d'intégration, et le premier schéma UML est à jour.

### Étape 1 - Développement en parallèle

**Slim Sousou**

- Implémenter les opérations d'administration pour les étudiants, enseignants et entreprises.
- Implémenter l'affectation d'un enseignant à un étudiant et la consultation des stages/statistiques prévues au MVP.
- Réaliser les contrôleurs MVC, les vues Thymeleaf, les formulaires et la navigation de ce parcours.
- Ajouter les validations et tests de service, de persistance et de contrôleur nécessaires.

**Mohamed Chebbi**

- Implémenter le suivi de stage: réunions, déclarations d'avancement, informations/liens de livrables, observations/recommandations et validation des étapes.
- Exposer les opérations convenues dans l'API REST avec DTO, validation des entrées et réponses d'erreur cohérentes.
- Réaliser l'interface CSR et ses appels HTTP pour les parcours étudiant et encadrant retenus au MVP.
- Ajouter les tests de service et tests d'API couvrant les parcours principaux et les cas invalides.

### Étape 2 - Intégration et livraison

- Intégrer les parcours SSR et CSR sur le modèle et les services convenus; traiter les erreurs et vérifier les autorisations/règles métier.
- Ajouter Dockerfile et Docker Compose pour lancer l'application et sa base de données; vérifier la procédure depuis un environnement propre.
- Compléter les tests de bout en bout ou d'intégration nécessaires et consigner les résultats réels dans le rapport.
- Finaliser le rapport (15 à 20 pages hors annexes): exigences, architecture logique/physique, diagrammes UML commentés, réalisation, collaboration, tests et déploiement.
- Préparer ensemble une démonstration vidéo couvrant au minimum un parcours SSR, un parcours CSR et le lancement Docker.

## Découpage initial du backlog

| ID | Tâche | Responsable | Dépendance / critère de fin |
| --- | --- | --- | --- |
| P0 | Créer le dépôt, le squelette Spring Boot et le README de lancement | Les deux | L'application démarre localement; conventions documentées |
| P1 | Valider le modèle métier et les contrats d'intégration ([proposition](docs/CONTRAT_P1.md)) | Les deux | Slim et Mohamed approuvent/corrigent les cardinalités, statuts, règles métier et routes partagées avant la création des entités JPA |
| S1 | CRUD étudiants, enseignants et entreprises | Slim | Opérations persistées et validées par des tests |
| S2 | Affectation encadrant-étudiant et vue/statistiques des stages | Slim | Règles métier testées et données consultables |
| S3 | Parcours MVC/Thymeleaf d'administration | Slim | Formulaires et navigation fonctionnels, erreurs affichées |
| M1 | Modèle et services du suivi de stage | Mohamed | Réunions, avancement, livrables, observations et étapes persistés/testés |
| M2 | API REST et DTO du suivi | Mohamed | Routes convenues documentées et tests API passants |
| M3 | Interface CSR étudiant/encadrant | Mohamed | Appels API fonctionnels et états d'erreur visibles |
| P2 | Docker, intégration finale et vérification d'installation | Les deux | `docker compose up` permet de lancer l'application et la base |
| P3 | Rapport UML/architecture, résultats de tests et vidéo | Les deux | Chaque diagramme est commenté; démonstration des deux interfaces |

## Collaboration GitHub

- Protéger `main`: aucune fonctionnalité n'y est poussée directement; chaque changement passe par une Pull Request.
- Créer des branches courtes, par exemple `feature/slim-admin-etudiants` et `feature/mohamed-api-suivi`.
- Ouvrir des issues à partir du backlog; une issue décrit le résultat attendu et ses critères d'acceptation.
- Faire des commits ciblés, avec un message explicite, puis pousser la branche et ouvrir une PR vers `main`.
- L'autre membre relit la PR, vérifie les tests et approuve avant fusion. Le propriétaire traite les retours et annonce tout changement de contrat partagé.
- Fusionner régulièrement les changements intégrés dans sa branche de travail afin de limiter les conflits; ne pas modifier simultanément les mêmes fichiers sans coordination.

## Critères de validation du projet

- Les fonctionnalités demandées sont démontrables dans les parcours SSR et CSR.
- Les règles métier et entrées utilisateur importantes sont validées; les erreurs ont des réponses compréhensibles.
- Les tests annoncés dans le rapport ont effectivement été exécutés et leurs résultats sont consignés.
- Le dépôt contient le code, les instructions d'installation et la configuration Docker/Compose.
- Le rapport explique les choix d'architecture et accompagne chaque diagramme d'un commentaire.

## Décisions à confirmer avant le premier sprint

- Version Java, version Spring Boot, base de données et outil de build.
- Frontend CSR (par exemple JavaScript natif ou framework) et emplacement de ses fichiers.
- Authentification et rôles, ou périmètre de démonstration sans authentification si le temps est limité.
- Statuts du stage, nombre d'étapes et règles de validation.
- Stockage des livrables: lien uniquement ou téléversement de fichiers.