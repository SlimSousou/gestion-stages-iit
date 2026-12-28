# Soutenance • Gestion des stages

[Rapport de 17 pages](RAPPORT.pdf) · [Source HTML modifiable avec six figures SVG](RAPPORT.html) · [Audit](AUDIT.md)

## Préparer la prise de vue

Prévoir environ six minutes. Les temps sont indicatifs. Utiliser uniquement les données fictives. Fermer les onglets privés et les notifications. Montrer le terminal sans variables sensibles. Garder le même terminal PowerShell pendant la prise. La première construction peut télécharger les images. Répéter avant le tournage avec un autre projet temporaire.

```powershell
git status -sb
git log -1 --oneline
$env:APP_PORT='18179'
$projet='soutenance-' + [guid]::NewGuid().ToString('N').Substring(0,10)
docker compose -p $projet up --build -d --wait
docker compose -p $projet ps
Invoke-RestMethod http://127.0.0.1:18179/api/health
```

Le projet vient d’être créé avec une base vide. Importer une seule fois le dossier fictif, puis recréer l’application pour que le service d’initialisation ajoute les étapes. Ne jamais charger ce jeu dans la base de travail.

```powershell
docker compose -p $projet cp src/main/resources/tracking-demo.sql db:/tmp/tracking-demo.sql
docker compose -p $projet exec -T db psql -U stages -d stages -v ON_ERROR_STOP=1 -1 -f /tmp/tracking-demo.sql
docker compose -p $projet up -d --force-recreate --no-deps --wait app
```

Ouvrir [l’accueil](http://127.0.0.1:18179/) et deux onglets [Suivi](http://127.0.0.1:18179/suivi.html). Identifiant 1 pour les deux profils. Pour l’étudiant préciser 2026-2027, même si l’année active a changé. Après chaque changement d’onglet, cliquer sur **Consulter** pour retrouver la dernière décision.

## Script vidéo proposé

### 00:00 – 00:45 · Mohamed · Démarrage

**Écran** — Montrer le lancement ci-dessus, les deux services healthy puis la réponse UP. Afficher brièvement le schéma page 13. Si le montage accélère l’attente, l’indiquer à l’écran.

**Voix** — « Nous allons suivre un même stage depuis son affectation jusqu’à sa clôture. Compose démarre PostgreSQL, puis Spring Boot. Le navigateur ne contacte que l’application. Nous chargeons un stage fictif pour cette démonstration. »

### 00:45 – 01:40 · Slim · Administration SSR

**Écran** — Parcourir les listes Étudiants, Enseignants et Entreprises avec les fiches fictives préchargées. Montrer les actions de création/modification, puis ouvrir Stages et commenter les compteurs ainsi que les dossiers PLANNED et IN_PROGRESS. Ne pas modifier l'affectation du stage Portail de réservation, utilisée pour le parcours CSR suivant.

**Voix** — « L’administration SSR gère les fiches des étudiants, des enseignants et des entreprises. Elle consulte aussi les stages et leurs statistiques. L’affectation pédagogique se fait depuis la fiche de l’étudiant, avant ou après la création d’un stage. »

### 01:40 – 02:35 · Slim · Fiche étudiant, affectation et création du stage

**Écran** — Dans **Étudiants**, créer Rania Test, matricule VIDEO-2027-01, email rania.video@example.org. Sans créer son stage, lui affecter Leila Haddad avec **Affecter à l'étudiant**. Ouvrir **Stages → Créer un stage**, choisir Rania et Studio Horizon, renseigner Application de gestion des rendez-vous, 2026-2027, dates 2027-01-15 à 2027-06-15, et laisser le champ enseignant vide. Enregistrer et vérifier que Leila reste l'encadrante dans la liste des stages et la fiche étudiante.

**Voix** — « L’affectation appartient à la fiche de l’étudiant et peut donc précéder son stage. À la création du stage, l’application reprend cet encadrant. Le même lien est utilisé ensuite par le suivi REST. »

### 02:35 – 03:20 · Mohamed · Encadrement

**Écran** — Dans le premier onglet de suivi choisir Encadrant, saisir l'identifiant 1 et consulter. Démarrer le stage Portail de réservation. Planifier une réunion de bilan, indiquer le sujet et les notes. Publier une observation puis une recommandation.

**Voix** — « La liste de l’encadrant contient les stages actuellement affectés à son profil déclaré. Le serveur vérifie le rattachement à chaque requête. Ce profil est réservé aux démonstrations locales; une identité vérifiée est nécessaire pour de vrais dossiers. »

### 03:20 – 04:10 · Mohamed · Déclaration

**Écran** — Dans le second onglet, choisir Étudiant. Montrer les retours. Saisir « Tests du formulaire », 30 %, et un lien de démonstration https://example.org/rapport. Soumettre Cadrage. Dans Réseau, ouvrir le POST progress-updates et son en-tête Location.

**Voix** — « JavaScript envoie un DTO JSON. L’API répond 201 et donne l’adresse de la nouvelle déclaration. Notre compteur d’étapes indique toujours zéro approbation. Les 30 % sont une estimation de l’étudiant. »

### 04:10 – 05:05 · Mohamed · Révision et décision

**Écran** — Actualiser le dossier enseignant. Demander une révision sans commentaire, montrer le message, puis saisir « Préciser les cas invalides ». Côté étudiant, afficher la demande et soumettre à nouveau Cadrage puis Rapport final. Côté enseignant, approuver chaque étape et terminer le stage.

**Voix** — « Une demande de révision doit aider l’étudiant à corriger son travail. Une étape approuvée ne peut plus être soumise. Les deux approbations rendent possible la clôture, qui reste une action explicite. »

### 05:05 – 05:45 · Slim et Mohamed · Persistance

**Écran** — Afficher COMPLETED et le compteur des stages terminés sur [la page SSR](http://127.0.0.1:18179/admin/internships). Recréer les conteneurs, sans rejouer le SQL.

```powershell
docker compose -p $projet down
docker compose -p $projet up -d --wait
docker compose -p $projet ps
```

**Slim** — « Le statut enregistré par le suivi est retrouvé par l’administration. »

**Mohamed** — « Nous avons recréé les conteneurs avec le même projet. PostgreSQL retrouve le volume. Vérifions la page après rechargement et les deux étapes dans le suivi. »

### 05:45 – 06:10 · Conclusion à deux voix

**Écran** — Afficher les résultats de la révision réellement filmée. Montrer les PR et la répartition des contributions, puis les limites page 17.

**Voix** — « Nous avons testé la règle métier, les réponses HTTP et le parcours dans un navigateur. La prochaine décision commune concerne l’usage du prototype et l’authentification. »

À la fin du tournage, exécuter `docker compose -p $projet down`. Le volume reste conservé. Pour recommencer depuis PLANNED, repartir du premier bloc avec un nouveau nom de projet. Pour un parcours complet de saisie manuelle des trois rôles, suivre [DONNEES_TEST_REELLES.md](../DONNEES_TEST_REELLES.md).

## Questions probables du jury

**Pourquoi une API REST si le serveur rend déjà du HTML ?** Le suivi recharge les données de plusieurs ressources sans recharger toute la page. L’administration conserve des formulaires serveur adaptés à ses opérations.

**Pourquoi des DTO ?** Ils sélectionnent les champs transmis et évitent de sérialiser tout le graphe JPA. Les réponses liées au stage sont construites pendant une transaction de lecture.

**Pourquoi relire une entité après modification dans un test ?** Une instance Java peut déjà contenir la valeur attendue. Après flush et nettoyage du contexte de persistance, la relecture vérifie l’état stocké.

**Que se passe-t-il si l’enseignant change pendant l’examen ?** Les écritures de suivi et la réaffectation demandent un verrou sur la même ligne. Le contrôle utilise l’affectation lue dans la transaction. Aucun essai de charge concurrente n’est revendiqué.

**Comment empêcher la validation d’une étape d’un autre stage ?** Le service contrôle l’acteur puis recherche l’étape avec son identifiant et celui du stage. Une paire incohérente échoue.

**Pourquoi deux profils de base ?** H2 simplifie les essais locaux. Le profil docker utilise PostgreSQL et un volume dont la persistance est testée après recréation.

**Comment expliquez-vous une réponse 409 ?** Le serveur comprend la requête, mais l’état du dossier interdit l’action. Une clôture avant toutes les approbations en est un exemple.

**Comment reproduire l’anomalie JSON ?** Comparer les tests de TrackingApiTests sur la révision de référence et le correctif #16. Une conversion précédait la validation. Les tests relisent aussi l’état pour exclure une écriture involontaire.

**Que signifie UP ?** La route de santé répond. La preuve que le stockage fonctionne vient des écritures et relectures du test Compose.

**GitHub exécute-t-il automatiquement ces tests ?** Aucun workflow Actions n’a été observé. Maven s’exécute localement et dans la construction Docker lorsque cette étape est reconstruite.

## Checklist de livraison

- [ ] **Slim** démontre l’affectation depuis la fiche étudiant puis la reprise automatique de cet encadrant lors de la création du stage.
- [ ] **Mohamed** vérifie l’état de #16, traite les retours et rattache les résultats à la révision présentée.
- [ ] **Binôme** confirme P1 par écrit et compare le rapport aux consignes originales du professeur.
- [ ] Relire les 17 pages et les six figures, confirmer les noms et compléter les mentions institutionnelles demandées.
- [ ] Refaire le parcours sur base neuve, vérifier les ports et préparer une seconde prise indépendante.
- [ ] Enregistrer les deux voix, vérifier le son, le texte, les transitions et l’absence d’informations privées.
- [ ] Vérifier les liens du dépôt et de la vidéo, le PDF final et les permissions d’accès avant remise.
