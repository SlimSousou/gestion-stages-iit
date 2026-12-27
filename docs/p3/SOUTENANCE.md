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

**Écran** — Parcourir Étudiants, Enseignants et Entreprises. Créer un enseignant fictif avec une adresse unique, par exemple Lina Test, lina@example.org. Ouvrir Stages, affecter Lina, enregistrer, puis réaffecter Sami Ben Ali et enregistrer. Vérifier le statut PLANNED et conserver Sami pour la suite.

**Voix** — « Le serveur prépare les pages avec Thymeleaf. Le formulaire transmet les identifiants du stage et de l’enseignant. Le service vérifie leurs références avant de modifier la relation. Le changement est visible après redirection. »

### 01:40 – 02:30 · Mohamed · Encadrement

**Écran** — Dans le premier onglet de suivi choisir Encadrant, saisir 1 et consulter. Démarrer le stage. Planifier une réunion de bilan, indiquer le sujet et les notes. Publier une observation puis une recommandation.

**Voix** — « Le sélecteur provient de la liste des stages de l’encadrant. Le profil est déclaré pour la démonstration locale. Le serveur vérifie chaque affectation. Une identité vérifiée serait nécessaire pour utiliser de vrais dossiers. »

### 02:30 – 03:20 · Mohamed · Déclaration

**Écran** — Dans le second onglet, choisir Étudiant. Montrer les retours. Saisir « Tests du formulaire », 30 %, et un lien de démonstration https://example.org/rapport. Soumettre Cadrage. Dans Réseau, ouvrir le POST progress-updates et son en-tête Location.

**Voix** — « JavaScript envoie un DTO JSON. L’API répond 201 et donne l’adresse de la nouvelle déclaration. Notre compteur d’étapes indique toujours zéro approbation. Les 30 % sont une estimation de l’étudiant. »

### 03:20 – 04:35 · Mohamed · Révision et décision

**Écran** — Actualiser le dossier enseignant. Demander une révision sans commentaire, montrer le message, puis saisir « Préciser les cas invalides ». Côté étudiant, afficher la demande et soumettre à nouveau Cadrage puis Rapport final. Côté enseignant, approuver chaque étape et terminer le stage.

**Voix** — « Une demande de révision doit aider l’étudiant à corriger son travail. Une étape approuvée ne peut plus être soumise. Les deux approbations rendent possible la clôture, qui reste une action explicite. »

### 04:35 – 05:35 · Slim et Mohamed · Persistance

**Écran** — Afficher COMPLETED et le compteur des stages terminés sur [la page SSR](http://127.0.0.1:18179/admin/internships). Recréer les conteneurs, sans rejouer le SQL.

```powershell
docker compose -p $projet down
docker compose -p $projet up -d --wait
docker compose -p $projet ps
```

**Slim** — « Le statut enregistré par le suivi est retrouvé par l’administration. »

**Mohamed** — « Nous avons recréé les conteneurs avec le même projet. PostgreSQL retrouve le volume. Vérifions la page après rechargement et les deux étapes dans le suivi. »

### 05:35 – 06:00 · Conclusion à deux voix

**Écran** — Afficher les résultats de la révision réellement filmée. Montrer les PR et la répartition des contributions, puis les limites page 17.

**Voix** — « Nous avons testé la règle métier, les réponses HTTP et le parcours dans un navigateur. La prochaine décision commune concerne l’usage du prototype et l’authentification. »

À la fin du tournage, exécuter `docker compose -p $projet down`. Le volume reste conservé. Pour recommencer depuis PLANNED, repartir du premier bloc avec un nouveau nom de projet.

## Questions probables du jury

**Pourquoi une API REST si le serveur rend déjà du HTML ?** Le suivi recharge les données de plusieurs ressources sans recharger toute la page. L’administration conserve des formulaires serveur adaptés à ses opérations.

**Pourquoi des DTO ?** Ils sélectionnent les champs transmis et évitent de sérialiser tout le graphe JPA. Les réponses liées au stage sont construites pendant une transaction de lecture.

**Pourquoi relire une entité après modification dans un test ?** Une instance Java peut déjà contenir la valeur attendue. Après flush et nettoyage du contexte de persistance, la relecture vérifie l’état stocké.

**Que se passe-t-il si l’enseignant change pendant l’examen ?** Les écritures de suivi et la réaffectation demandent un verrou sur la même ligne. Le contrôle utilise l’affectation lue dans la transaction. Aucun essai de charge concurrente n’est revendiqué.

**Comment empêcher la validation d’une étape d’un autre stage ?** Le service contrôle l’acteur puis recherche l’étape avec son identifiant et celui du stage. Une paire incohérente échoue.

**Pourquoi deux profils de base ?** H2 simplifie les essais locaux. Le profil docker utilise PostgreSQL et un volume dont la persistance est testée après recréation.

**Comment expliquez-vous une réponse 409 ?** Le serveur comprend la requête, mais l’état du dossier interdit l’action. Une clôture avant toutes les approbations en est un exemple.

**Comment reproduire l’anomalie JSON ?** Les deux nouveaux cas de TrackingApiTests échouaient avant le correctif #16. Ils passent sur le clone efef165. Une conversion précédait la validation. Les tests relisent aussi l’état pour exclure une écriture involontaire.

**Que signifie UP ?** La route de santé répond. La preuve que le stockage fonctionne vient des écritures et relectures du test Compose.

**GitHub exécute-t-il automatiquement ces tests ?** Aucun workflow Actions n’a été observé. Maven s’exécute localement et dans la construction Docker lorsque cette étape est reconstruite.

## Checklist de livraison

- [ ] **Slim** vérifie le parcours administratif et tranche avec Mohamed le besoin d’un formulaire de création de stage.
- [ ] **Mohamed** rattache les résultats à la révision présentée et contrôle le démarrage du jeu de démonstration.
- [ ] **Binôme** confirme P1 par écrit et compare le rapport aux consignes originales du professeur.
- [ ] Relire les 17 pages et les six figures, confirmer les noms et compléter les mentions institutionnelles demandées après vérification du modèle officiel (établissement, formation, groupe, module, enseignant et année universitaire).
- [ ] Refaire le parcours sur base neuve, vérifier les ports et préparer une seconde prise indépendante.
- [ ] Enregistrer les deux voix, vérifier le son, le texte, les transitions et l’absence d’informations privées.
- [ ] Vérifier les liens du dépôt et de la vidéo, le PDF final et les permissions d’accès avant remise.
