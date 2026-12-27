# P2 — Démarrer et vérifier l'intégration

## Lancement local

Depuis la racine, avec Docker Desktop en mode Linux et Compose v2 ou supérieur, lancer les commandes suivantes. Le premier build nécessite Internet pour les images et Maven Central.

```powershell
docker compose config --quiet
docker compose up --build -d --wait
docker compose ps
Invoke-RestMethod http://127.0.0.1:8080/api/health
```

La construction utilise Maven et Java 17. Elle lance les tests sur H2 en mémoire et copie uniquement le JAR dans une image Java 17 exécutée sans privilèges. Compose attend que PostgreSQL 16 accepte les connexions TCP avant de démarrer l'application. Spring Boot utilise le profil docker et rejoint db sur le réseau interne. Le service app répond sur la boucle locale. Le contrôle HTTP vérifie la disponibilité de l'application. Le scénario ci-dessous vérifie aussi les lectures et écritures réelles.

| Paramètre | Valeur par défaut | Usage |
| --- | --- | --- |
| APP_PORT | 8080 | Port local, par exemple `$env:APP_PORT='8090'` avant le lancement |
| DB_PASSWORD | stages | Mot de passe de développement commun à la base et à l'application, à définir avant la première initialisation |
| DB_URL | jdbc:postgresql://db:5432/stages | Adresse interne fournie par Compose |
| DB_USERNAME | stages | Utilisateur fourni par Compose |

Le mot de passe initial est enregistré dans PostgreSQL. Changer seulement la variable sur une base existante ne change pas celui du rôle. Garder les identifiants hors du dépôt. La base ne publie aucun port hôte. Les profils de suivi sont déclaratifs, réserver cette configuration au développement local.

## Démonstration PostgreSQL

Le lancement ordinaire crée le schéma sans données fictives. Pour une démonstration, choisir un nom de projet inédit, une base vide et un port libre. Ne pas exécuter le script SQL sur une base de travail.

```powershell
$env:APP_PORT='18179'
$projet='demo-' + [guid]::NewGuid().ToString('N').Substring(0,10)
docker compose -p $projet up --build -d --wait
docker compose -p $projet cp src/main/resources/tracking-demo.sql db:/tmp/tracking-demo.sql
docker compose -p $projet exec -T db psql -U stages -d stages -v ON_ERROR_STOP=1 -1 -f /tmp/tracking-demo.sql
docker compose -p $projet up -d --force-recreate --no-deps --wait app
```

Le dernier démarrage initialise les étapes du stage inséré. Ouvrir [le suivi](http://127.0.0.1:18179/suivi.html) et reprendre le [scénario de soutenance](SUIVI.md) avec les deux identifiants 1 et l'année 2026-2027. Le profil docker reste actif. Pour retrouver cette démonstration, conserver le même nom de projet et redémarrer sans réimporter le SQL.

```powershell
docker compose -p $projet down
docker compose -p $projet up -d --wait
```

## Test automatisé de persistance

Avec Chrome et Node.js installés, le test suivant utilise son propre projet et le port indiqué. Le test récupère la base après arrêt et recréation des conteneurs. Il vérifie le statut COMPLETED dans l'API et la page SSR, les deux approbations et les quatre historiques. Il arrête ses conteneurs en conservant le volume de test nommé avec le projet affiché.

```powershell
npm install --prefix "$env:TEMP\stages-browser" playwright
$env:NODE_PATH="$env:TEMP\stages-browser\node_modules"
.\tests\compose.ps1 -Port 18180
```

## Résultats du 27 décembre 2026

Sur main à 829bfdc, les 20 tests Maven sous Java 21 et le scénario Chrome sur H2 ont réussi. La construction P2 sous Java 17 a exécuté les mêmes 20 tests avec succès. Les services app et db ont atteint l'état healthy. Sur PostgreSQL 16, le scénario Chrome a réussi, puis le test PowerShell a confirmé après recréation le statut COMPLETED en REST et SSR, deux approbations, un avancement, un lien, une réunion et deux retours. Ces contrôles ont été exécutés localement.

Sous Windows PowerShell, lancer le script en sortie directe. La redirection de tous les flux vers un fichier peut interrompre le script lorsque Docker écrit sa progression sur le flux d'erreur.

## Diagnostic et arrêt

Utiliser `docker compose logs --tail 100 app db` pour examiner les derniers messages et `docker compose down` pour arrêter le projet par défaut. Pour le projet de démonstration, préciser `-p $projet` après compose. Le volume pgdata est conservé. Une sauvegarde séparée reste nécessaire avant toute évolution de schéma sur des données importantes.
