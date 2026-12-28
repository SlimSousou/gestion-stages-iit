# Audit du 28 décembre 2026

Périmètre : état de travail local observé le 28 décembre 2026. La branche `main` et les PR doivent être contrôlées avant remise; les changements récents décrits ici ne sont pas déclarés fusionnés. Le [plan](../../PLAN_TRAVAIL.md), le [contrat proposé](../CONTRAT_P1.md), le [jeu de données manuel](../DONNEES_TEST_REELLES.md) et le sujet PDF disponible constituent la grille examinée.

## Matrice de vérification

| Objet | Preuve et comportement | Conclusion |
| --- | --- | --- |
| Socle | pom.xml, Spring Boot 3.5.7, cible Java 17, contexte Maven et construction Docker | Vérifié |
| Architecture | Les contrôleurs MVC et REST appellent les services. Les repositories JPA restent dans la couche métier et l’initialisation. Aucun accès aux tables depuis le client. | Conforme au plan de couches |
| Modèle | Student possède assignedTeacher. Internship référence Student et Company; teacher est synchronisé avec l'affectation directe pour compatibilité des dossiers de suivi. Unicité étudiant–année. | Relation directe étudiant-enseignant ajoutée |
| S1 | AdministrativeCrudIntegrationTests et AdminMvcIntegrationTests couvrent les fiches, les doublons et les formulaires. | Tests réussis |
| S2 et S3 | Formulaire SSR de création de stage, affectation depuis la fiche étudiant, raccourci d'affectation depuis la liste des stages et statistiques SSR. | Création et affectation couvertes par tests MVC/intégration |
| M1 | Transactions, verrou d’écriture commun avec l’affectation, contrôles de rôle et d’état, historiques et clôture conditionnelle. TrackingIntegrationTests et MilestoneTests. | Vérifié, sans test de charge concurrente |
| M2 | Les dix lignes du contrat REST sont présentes. Les DTO séparent les réponses des entités. Les routes de lecture individuelle et les deux PATCH sont décrits dans [API_SUIVI](../API_SUIVI.md). | Deux anomalies JSON corrigées dans #16 |
| Erreurs | Validation Jakarta, contrôles de service et TrackingErrors limité au contrôleur de suivi. MockMvc vérifie les retours 400, 403, 404, 409 et les créations avec Location. | Vérifié pour les cas exercés |
| M3 | suivi.js utilise Fetch, met à jour les historiques et expose les erreurs. Chrome teste les deux rôles et les largeurs 1280 et 375. | Scénario réussi, accessibilité complète non évaluée |
| P2 | Dockerfile, Compose, PostgreSQL 16, réseau privé, port HTTP local et script de persistance présents. | Essais précédemment documentés sur a5903ed/e36f3bf; à rejouer sur l'état local actuel avant livraison |
| P3 | [Rapport](RAPPORT.pdf), [six figures intégrées à la source](RAPPORT.html), [scénario et questions](SOUTENANCE.md) | Brouillon commun. Enregistrement et validation finale à faire |
| Dépôt | README, guides d’API et Docker, commandes dans [DOCKER.md](../DOCKER.md). Aucun workflow Actions observé. | Tests locaux, aucune preuve de CI distante |

## Anomalies M2 et preuve de correction

Les deux tests ciblés ont été ajoutés avant la correction. Sur cinq scénarios MockMvc, les trois précédents ont réussi et les deux nouveaux ont échoué.

| Requête à partir d’un stage de test | Avant | Après e36f3bf |
| --- | --- | --- |
| POST progress-updates avec 100.9 sur un stage démarré | 201 après conversion en entier | 400 et historique vide |
| PATCH du stage prévu avec status numérique 1 | 204 et changement d’état accepté | 400 et état PLANNED |

Les deux options Jackson affectent la désérialisation JSON commune. Elles n’ajoutent aucune dépendance ni colonne. La suite MVC reste verte. Les champs JSON valides des parcours Chrome sont inchangés.

## Essais exécutés

| Révision / état | Maven H2 | Chrome demo H2 | Chrome sous Compose et relecture PostgreSQL |
| --- | --- | --- | --- |
| a5903ed (historique) | 20/20 | Réussi | Réussi |
| e36f3bf (historique) | 22/22 | Réussi | Réussi |
| État local 28-12-2026 | 24/24 | Pages SSR contrôlées avec données demo; refaire CSR après données manuelles | Non rejoué après les changements locaux |

La suite locale actuelle compte : CRUD 3, affectations/stages 7, MVC 4, suivi métier 3, jalons 1, contexte 1 et API REST 5, soit 24 tests distincts. Les résultats des révisions historiques ne sont pas additionnés. Pour reproduire l'état retenu, exécuter depuis la racine les commandes PowerShell suivantes avec Chrome, Node.js et Docker Desktop disponibles.

```powershell
git log -1 --oneline
mvn clean verify "-Dspring.datasource.url=jdbc:h2:mem:tracking;DB_CLOSE_DELAY=-1"
npm install --prefix "$env:TEMP\stages-browser" playwright
$env:NODE_PATH="$env:TEMP\stages-browser\node_modules"
.\tests\compose.ps1 -Port 18180
```

Pour le scénario H2, démarrer un profil demo neuf selon le [guide de suivi](../SUIVI.md) puis utiliser `node tests/tracking.cjs 8080` dans le terminal préparé. Le lancement Compose part d’un projet isolé et conserve son volume après arrêt.

## Décisions et limites

1. Le binôme doit confirmer les cinq choix P1. Le profil déclaré est falsifiable, les pages administratives sont accessibles sans connexion. Restreindre les essais à un environnement local et fictif.
2. Student.assignedTeacher est la relation de référence. L'affectation est possible avant la création d'un stage, synchronise les stages existants et est reprise par un nouveau stage.
3. Le formulaire SSR de création vérifie les références, les dates et l'unicité étudiant–année. Le [jeu de données manuel](../DONNEES_TEST_REELLES.md) donne les étapes pour vérifier les trois rôles sans reprendre le SQL de démonstration.
4. Le test de persistance couvre une recréation sur disque conservé. Il ne démontre ni restauration de sauvegarde ni migration de données historiques. La configuration existante utilise la mise à jour Hibernate.
5. Le plan recommande la protection de main. Le contrôle GitHub du 27 décembre indique une branche non protégée. Le propriétaire doit examiner les règles de revue. Aucune protection ni configuration CI n’a été modifiée.
