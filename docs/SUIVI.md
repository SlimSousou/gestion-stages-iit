# Suivi de stage • fiche de soutenance

## Démonstration locale

Avec Java 17 ou plus et Maven, lancer depuis la racine du projet sous PowerShell.

```powershell
mvn spring-boot:run "-Dspring-boot.run.profiles=demo"
```

Ouvrir [l'accueil](http://localhost:8080/) puis **Suivi des stages**. Utiliser deux onglets pour observer les deux rôles. Cliquer sur Consulter pour actualiser l'autre onglet.

1. **Encadrant**, identifiant 1. Sélectionner le stage de la liste, démarrer le stage, planifier une réunion, publier une observation et une recommandation.
2. **Étudiant**, identifiant 1, année 2026-2027. Consulter les retours, déclarer 30 % de progression, déposer un lien HTTPS et soumettre le cadrage.
3. **Encadrant**. Afficher les avancements et le livrable. Demander une révision sans texte pour montrer la validation, puis préciser la correction.
4. **Étudiant**. Soumettre à nouveau le cadrage puis le rapport final.
5. **Encadrant**. Approuver les deux étapes et terminer le stage. Vérifier le statut dans [l'administration SSR](http://localhost:8080/admin/internships).

Les identifiants sont des clés de base et diffèrent du matricule. Le profil demo crée des données fictives en mémoire. Le redémarrer pour répéter la démonstration. Ne pas combiner avec docker. En profil ordinaire, utiliser des stages déjà créés. Le service partagé permet la création, l'écran SSR actuel permet la consultation et l'affectation.

## Chemin d'une requête

Le navigateur charge suivi.html et suivi.js. Fetch envoie les requêtes décrites dans [API_SUIVI](API_SUIVI.md). TrackingController reçoit des records validés par Jakarta Validation. TrackingService vérifie le profil déclaré, l'appartenance au stage et son état. Les entités portent les transitions. Les repositories Spring Data exécutent les accès SQL dans la transaction. Le navigateur recharge les historiques après une écriture et insère le texte avec textContent.

InternshipQueryService construit les DTO de stage dans une transaction de lecture. Ainsi, le chargement différé de l'étudiant, de l'entreprise et de l'encadrant fonctionne avec open-in-view désactivé. TrackingErrors traduit les erreurs en ProblemDetail uniquement pour ce contrôleur.

```mermaid
classDiagram
    Internship "1" <-- "*" ProgressUpdate
    Internship "1" <-- "*" Deliverable
    Internship "1" <-- "*" FollowUpMeeting
    Internship "1" <-- "*" Observation
    Internship "1" -- "1..*" Milestone
```

Les cinq tables ont une clé étrangère non nulle vers le stage, héritée de TrackingEntry. Chaque déclaration garde sa date et son pourcentage facultatif. Un livrable conserve une URL validée sans récupérer le fichier. Une réunion planifiée peut être tenue ou annulée. Une observation distingue remarque et recommandation. La paire stage et ordre identifie une position unique dans les étapes. Les écritures prennent un verrou sur la ligne du stage, y compris lors d'une réaffectation par le service partagé.

## Points à valider en binôme

- Conserver les étapes obligatoires Cadrage et Rapport final, échéances aux dates de début et de fin. MilestoneInitializer complète les stages sans étapes au démarrage. Prévoir une sauvegarde avant usage sur une base existante.
- Confirmer l'année universitaire septembre à août UTC et les permissions de l'encadrant sur les réunions et le cycle du stage. La progression déclarée reste indépendante du nombre d'approbations.
- Valider les liens HTTP(S) seuls et les deux opérations PATCH proposées. L'historique étudiant respecte l'unicité par année déjà implémentée.
- Le profil transmis dans X-Demo-Actor peut être imité. Réserver l'application au local. Avant une ouverture réseau, définir une authentification et obtenir le rôle et l'identité côté serveur.

## Vérifications réalisées

Environnement Windows, Maven 3.9.16, Java 21, cible Java 17, Spring Boot 3.5.7. Avant développement, 13 tests réussis. Après M1, 17. Après M2 puis sur le JAR de M3, 20 tests réussis sans échec ni test ignoré. Ces totaux sont cumulatifs.

```powershell
mvn clean verify "-Dspring.datasource.url=jdbc:h2:mem:tracking;DB_CLOSE_DELAY=-1"
```

Les 13 tests historiques couvrent le contexte, le CRUD administratif, les affectations, les statistiques et les formulaires. Un test unitaire d'étape, trois tests transactionnels de suivi et trois tests MockMvc couvrent notamment les erreurs, les transitions et la lecture des ressources créées.

Le scénario Chrome a été exécuté sur le JAR avec H2 en mémoire puis PostgreSQL 16 dans un conteneur éphémère. Pour PostgreSQL, le profil docker a créé le schéma, puis le jeu SQL de test a été chargé dans la base vide avant redémarrage. Les deux parcours ont abouti sur des fenêtres de 1280 et 375 pixels de large. La lecture SQL finale a confirmé deux approbations et le statut COMPLETED. La console signale le 404 volontaire sur l'étudiant inconnu et l'absence de favicon. La procédure complète Spring Boot et PostgreSQL et son test de persistance sont décrits dans [le guide P2](DOCKER.md).

Pour reproduire le scénario avec Chrome et Node.js, lancer d'abord un profil demo neuf, puis dans un autre terminal PowerShell, utiliser les commandes suivantes. Le test modifie le stage fictif jusqu'à sa clôture.

```powershell
npm install --prefix "$env:TEMP\stages-browser" playwright
$env:NODE_PATH="$env:TEMP\stages-browser\node_modules"
node tests/tracking.cjs 8080
```

## Questions de soutenance

**Pourquoi REST et des DTO ?** Les routes servent les deux rôles avec le même format JSON. Les records exposent uniquement les champs choisis et évitent les cycles entre entités liées.

**Quelle différence entre SSR et CSR ?** Thymeleaf produit le HTML administratif sur le serveur. Pour le suivi, JavaScript demande les données puis actualise le contenu de la page dans le navigateur.

**Pourquoi refuser la clôture à 100 % déclarés ?** Le pourcentage est une estimation de l'étudiant. Seule l'approbation de toutes les étapes par l'encadrant permet la clôture.

**Comment JPA conserve-t-il les décisions ?** Une entité chargée dans une transaction est suivie par Hibernate. Lors de la synchronisation, Hibernate écrit les modifications en base. Les nouvelles entrées passent par save ou par la cascade de persistance du stage.

**Comment les changements sont-ils relus ?** Les issues #6, #7 et #8 suivent les branches M1, M2 et M3. Slim a fusionné #9, #10 et #12 dans main. Le brouillon #11 ciblait M2 et a été fermé après vérification des mêmes commits dans #12. Aucun workflow GitHub Actions n'était configuré lors du contrôle. Les résultats Maven et Chrome sont locaux.
