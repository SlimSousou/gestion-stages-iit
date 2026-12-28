# Jeu de données réalistes pour tester l'application

## Important

Les personnes, adresses et entreprises ci-dessous sont **fictives**. Elles sont choisies pour ressembler à des dossiers normaux, sans utiliser de données personnelles réelles. Pour tester avec de véritables dossiers, obtenir l'autorisation de l'établissement et ne pas les charger dans un dépôt public ou une base de démonstration.

Ce guide demande de saisir les dossiers depuis l'interface, pas d'importer le fichier SQL de démonstration. Cela permet de tester les formulaires, validations, affectations et parcours de bout en bout.

## 1. Démarrer sur une base de test

Pour une base locale propre et réinitialisée à chaque lancement, utiliser le profil `demo` :

```powershell
mvn spring-boot:run "-Dspring-boot.run.profiles=demo"
```

Le profil `demo` charge déjà trois étudiants, deux enseignants, deux entreprises et trois stages. Pour éviter les doublons, saisir les matricules et emails `TEST` indiqués plus bas. Les données ajoutées sont effacées au redémarrage.

Ouvrir l'application à l'adresse <http://localhost:8080/>. Si le port 8080 est occupé, lancer sur un autre port, par exemple 8091, et remplacer le port dans les adresses utilisées :

```powershell
mvn spring-boot:run "-Dspring-boot.run.profiles=demo" "-Dspring-boot.run.arguments=--server.port=8091"
```

## 2. Jeu de données à saisir

### Étudiants

Ouvrir **Étudiants** puis **Ajouter un étudiant**. Saisir les trois dossiers :

| Matricule | Prénom | Nom | Email |
| --- | --- | --- | --- |
| TEST-2027-101 | Amira | Gharbi | amira.gharbi.test@example.org |
| TEST-2027-102 | Walid | Ben Salem | walid.bensalem.test@example.org |
| TEST-2027-103 | Mariem | Jaziri | mariem.jaziri.test@example.org |

### Enseignants encadrants

Ouvrir **Enseignants** puis **Ajouter un enseignant** :

| Prénom | Nom | Email |
| --- | --- | --- |
| Hatem | Kallel | hatem.kallel.test@example.org |
| Rim | Chaabane | rim.chaabane.test@example.org |

### Entreprises d'accueil

Ouvrir **Entreprises** puis **Ajouter une entreprise** :

| Nom | Adresse | Email de contact |
| --- | --- | --- |
| Carthage Solutions | Tunis, Lac 1 | contact.carthage.test@example.org |
| Sfax Digital Lab | Sfax, Route de Tunis | contact.sfaxlab.test@example.org |

### Stages

Après le scénario d'affectation de Mariem ci-dessous, ouvrir **Stages** puis **Créer un stage**. Créer les dossiers suivants :

| Étudiant | Entreprise | Titre | Année | Début | Fin | Enseignant initial |
| --- | --- | --- | --- | --- | --- | --- |
| Amira Gharbi | Carthage Solutions | Portail de gestion des rendez-vous | 2026-2027 | 2027-01-04 | 2027-06-30 | Hatem Kallel |
| Walid Ben Salem | Sfax Digital Lab | Tableau de bord logistique | 2026-2027 | 2027-01-11 | 2027-06-18 | Rim Chaabane |
| Mariem Jaziri | Carthage Solutions | Application de suivi qualité | 2027-2028 | 2027-09-15 | 2028-02-15 | laisser vide pour vérifier l'héritage |

L'affectation de l'enseignant est portée par le dossier étudiant. Si l'enseignant est choisi lors de la création du stage, vérifier que l'affectation apparaît aussi sur la fiche de l'étudiant. Le troisième dossier permet de tester une étudiante sans encadrant.

**Ordre conseillé :** créer les trois étudiants, les deux enseignants et les deux entreprises. Suivre ensuite le scénario A4 pour affecter Mariem avant la création de son stage. Créer enfin les trois stages. Pour celui de Mariem, laisser le choix d'enseignant vide : il doit reprendre automatiquement l'enseignant déjà affecté à son dossier étudiant.

## 3. Scénario administrateur pédagogique

### Gérer étudiants, enseignants et entreprises

1. Vérifier la présence des trois étudiants, deux enseignants et deux entreprises créés ci-dessus.
2. Modifier Amira Gharbi : changer temporairement son nom en `Gharbi-Test`, enregistrer, puis le remettre à `Gharbi`.
3. Modifier l'adresse de Carthage Solutions, puis la remettre à `Tunis, Lac 1`.
4. Ajouter un enseignant temporaire avec l'email `temporaire.test@example.org`, vérifier sa présence, puis le supprimer s'il n'est pas affecté.
5. Essayer de créer un étudiant avec le matricule `TEST-2027-101` ou l'email d'Amira : le doublon doit être refusé.
6. Essayer de supprimer Carthage Solutions pendant qu'un stage y est rattaché : la suppression doit être refusée avec un message explicite.

### Affecter un enseignant à un étudiant

1. Ouvrir la liste **Étudiants**.
2. Avant de créer les stages, pour Mariem Jaziri choisir Hatem Kallel dans **Enseignant affecté** puis cliquer **Affecter à l'étudiant**.
3. Vérifier que la fiche de Mariem affiche Hatem Kallel même si elle n'a pas encore de stage.
4. Créer ensuite le stage de Mariem en laissant **Enseignant encadrant** vide.
5. Vérifier que le stage reprend Hatem Kallel depuis le dossier étudiant.
6. Revenir à la liste **Étudiants**, changer Mariem vers Rim Chaabane puis vérifier que la fiche étudiante et son stage affichent tous les deux Rim.

### Consulter stages et statistiques

1. Ouvrir **Stages**.
2. Vérifier les trois étudiants, les entreprises, les années, les dates, les statuts et les encadrants.
3. Avant de saisir les dossiers de test, le profil demo contient 3 stages : 2 planifiés et 1 en cours. Après avoir ajouté les 3 stages du présent guide, vérifier : total `6`, planifiés `5`, en cours `1`, terminés `0`, annulés `0`, sans encadrant `0`.
4. Pour isoler le compteur **Sans encadrant**, laisser Mariem sans affectation avant la création de son stage : le compteur doit passer à `1`; affecter ensuite Hatem depuis la liste **Étudiants** et vérifier qu'il revient à `0`.
5. Après démarrage et clôture d'un stage dans les scénarios suivants, vérifier que les compteurs correspondants changent.

## 4. Scénario enseignant encadrant

Dans cet environnement de démonstration, l'identifiant numérique est la clé de base de données. Pour le trouver, ouvrir la console H2 locale à <http://localhost:8080/h2-console> et utiliser l'URL JDBC `jdbc:h2:mem:tracking_demo`, l'utilisateur `sa` et un mot de passe vide. Lancer ensuite :

```sql
SELECT id, student_number, first_name, last_name, assigned_teacher_id
FROM students
ORDER BY id;

SELECT id, first_name, last_name, email
FROM teachers
ORDER BY id;
```

Utiliser l'identifiant réel retourné par la base dans le CSR, et non le matricule étudiant.

### Consulter les étudiants affectés

1. Ouvrir **Suivi** puis sélectionner **Encadrant**.
2. Saisir l'identifiant de Hatem Kallel et consulter.
3. Vérifier qu'Amira apparaît dans la liste des stages de l'enseignant.
4. Vérifier que Walid n'apparaît pas dans la liste de Hatem, car il est affecté à Rim.

### Gérer réunion et retours

Sur le stage d'Amira, démarrer le stage. Puis :

1. Planifier une réunion future, par exemple le `2027-02-05` à `10:30`, sujet `Revue de la maquette`, notes `Vérifier le parcours de réservation`.
2. Vérifier l'état `SCHEDULED`, puis marquer la réunion comme tenue et vérifier `HELD`.
3. Publier l'observation `La maquette couvre les étapes principales.`
4. Publier la recommandation `Ajouter un message de confirmation après la réservation.`
5. Vérifier que les deux entrées apparaissent avec leur type et leur date.

### Valider les étapes

1. Vérifier les étapes **Cadrage** et **Rapport final**, initialement `PENDING`.
2. Après soumission de Cadrage par Amira, vérifier `SUBMITTED`.
3. Demander une révision avec le retour `Préciser les acteurs et les exigences non fonctionnelles.`
4. Vérifier `REVISION_REQUIRED`, puis attendre la nouvelle soumission.
5. Approuver Cadrage après sa nouvelle soumission.
6. Répéter pour Rapport final avec une décision `APPROVED`.
7. Terminer le stage et vérifier le statut `COMPLETED` dans l'administration.
8. Essayer de terminer le stage avant l'approbation des deux étapes : la transition doit être refusée.

## 5. Scénario étudiant stagiaire

1. Ouvrir **Suivi** dans un autre onglet et sélectionner **Étudiant**.
2. Saisir l'identifiant d'Amira et l'année `2026-2027`.
3. Vérifier le titre du stage, Carthage Solutions, l'encadrant Hatem Kallel, les dates et le statut.
4. Une fois le stage `IN_PROGRESS`, déclarer : `Analyse fonctionnelle et maquette validées`, progression `30`.
5. Ajouter un livrable : titre `Maquette v1`, URL `https://example.org/maquette-test`, description `Première version de la maquette`.
6. Vérifier que l'avancement et le lien apparaissent dans leurs historiques.
7. Vérifier que l'observation et la recommandation de Hatem sont visibles, sans contrôle permettant à l'étudiant de les modifier.
8. Soumettre Cadrage, puis soumettre à nouveau après la demande de révision.
9. Vérifier que l'étape passe de `PENDING` à `SUBMITTED`, puis `REVISION_REQUIRED`, puis `SUBMITTED` après correction.

## 6. Vérifier les refus attendus

- Un étudiant ne peut pas déclarer l'avancement ou déposer un livrable si le stage n'est pas `IN_PROGRESS`.
- Un étudiant ne peut pas créer une observation ou approuver une étape.
- Un enseignant non affecté ne peut pas consulter ou modifier le stage d'un autre enseignant.
- Un lien `javascript:` ou `ftp:` ne doit pas être accepté comme livrable.
- Une progression inférieure à 0 ou supérieure à 100 doit être refusée.
- Une demande de révision sans commentaire doit être refusée.
- Une entreprise ou un enseignant rattaché à un stage ne doit pas pouvoir être supprimé si cela casse les relations.

## 7. Résultats à noter

| Vérification | Résultat observé | Conforme ? |
| --- | --- | --- |
| Création/modification/suppression étudiant |  |  |
| Création/modification/suppression enseignant |  |  |
| Création/modification/suppression entreprise |  |  |
| Affectation directe à un étudiant sans stage |  |  |
| Héritage de l'enseignant lors de création d'un stage |  |  |
| Consultation et statistiques des stages |  |  |
| Consultation des étudiants affectés par l'encadrant |  |  |
| Réunion planifiée puis tenue/annulée |  |  |
| Observation et recommandation visibles par l'étudiant |  |  |
| Soumission, révision, approbation et clôture des étapes |  |  |
| Déclaration d'avancement et validation des bornes |  |  |
| Dépôt et refus de liens de livrables invalides |  |  |

## 8. Réinitialiser

Arrêter l'application avec `Ctrl+C`, puis la relancer avec le profil demo. La base H2 en mémoire est recréée et les modifications de ce scénario sont perdues :

```powershell
mvn spring-boot:run "-Dspring-boot.run.profiles=demo"
```