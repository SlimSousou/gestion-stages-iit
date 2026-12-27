# Audit du 27 décembre 2026

Périmètre de référence de main à a5903ed après fusion de #14 par Slim. Correctif évalué séparément à e36f3bf (#16). Le [plan](../../PLAN_TRAVAIL.md), le [contrat proposé](../CONTRAT_P1.md) et la mission du binôme constituent la grille disponible. Aucun cahier des charges professoral distinct n’a été identifié dans le dépôt. La conformité aux exigences externes reste à confirmer.

La PR #16 a ensuite été fusionnée dans 3bcc2fa et la PR #18 dans efef165. La [matrice de livraison](CONFORMITE.md) documente les résultats intégrés obtenus sur un clone neuf.

## Matrice de vérification

| Objet | Preuve et comportement | Conclusion |
| --- | --- | --- |
| Socle | pom.xml, Spring Boot 3.5.7, cible Java 17, contexte Maven et construction Docker | Vérifié |
| Architecture | Les contrôleurs MVC et REST appellent les services. Les repositories JPA restent dans la couche métier et l’initialisation. Aucun accès aux tables depuis le client. | Conforme au plan de couches |
| Modèle | Internship référence Student et Company obligatoires, Teacher facultatif. Unicité étudiant–année. Cinq types de suivi héritent de TrackingEntry. | Correspond au modèle proposé |
| S1 | AdministrativeCrudIntegrationTests et AdminMvcIntegrationTests couvrent les fiches, les doublons et les formulaires. | Tests réussis |
| S2 et S3 | InternshipAssignmentIntegrationTests, affichage et affectation dans InternshipAdminController, statistiques SSR après clôture CSR. | Consultation et affectation vérifiées. Création par service uniquement |
| M1 | Transactions, verrou d’écriture commun avec l’affectation, contrôles de rôle et d’état, historiques et clôture conditionnelle. TrackingIntegrationTests et MilestoneTests. | Vérifié, sans test de charge concurrente |
| M2 | Les dix lignes du contrat REST sont présentes. Les DTO séparent les réponses des entités. Les routes de lecture individuelle et les deux PATCH sont décrits dans [API_SUIVI](../API_SUIVI.md). | Deux anomalies JSON corrigées dans #16 |
| Erreurs | Validation Jakarta, contrôles de service et TrackingErrors limité au contrôleur de suivi. MockMvc vérifie les retours 400, 403, 404, 409 et les créations avec Location. | Vérifié pour les cas exercés |
| M3 | suivi.js utilise Fetch, met à jour les historiques et expose les erreurs. Chrome teste les deux rôles et les largeurs 1280 et 375. | Scénario réussi, accessibilité complète non évaluée |
| P2 | Construction Maven Java 17, image d’exécution non privilégiée, PostgreSQL 16, réseau privé et port HTTP local. Recréation avec le volume conservé. | Vérifié, #13 fermée |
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

| Révision | Maven Java 21 sur H2 | Chrome demo H2 | Chrome sous Compose et relecture PostgreSQL |
| --- | --- | --- | --- |
| a5903ed | 20/20 | Réussi | Réussi |
| e36f3bf | 22/22 | Réussi | Réussi |
| efef165, clone neuf | 22/22 | Réussi | Réussi |

La construction de e36f3bf a également passé les 22 tests en Java 17. Les suites rejouées ne sont pas additionnées. Pour reproduire sur la révision choisie, exécuter depuis la racine les commandes PowerShell suivantes avec Chrome, Node.js et Docker Desktop disponibles.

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
2. La création de stage figure parmi les opérations P1. Le service existe, la page SSR ne propose pas de formulaire correspondant. Slim et Mohamed doivent vérifier si cette interaction est exigée avant de modifier le périmètre S2/S3.
3. Les liens ne garantissent ni l’existence ni l’intégrité du contenu distant. Les échéances d’étape sont indicatives. La validation humaine doit rester distincte du pourcentage déclaré.
4. Le test de persistance couvre une recréation sur disque conservé. Il ne démontre ni restauration de sauvegarde ni migration de données historiques. La configuration existante utilise la mise à jour Hibernate.
5. Le plan recommande la protection de main. Le contrôle GitHub du 27 décembre indique une branche non protégée. Le propriétaire doit examiner les règles de revue. Aucune protection ni configuration CI n’a été modifiée.
