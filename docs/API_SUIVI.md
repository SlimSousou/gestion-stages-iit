# API de suivi v1

Utilisation locale uniquement. Envoyer `X-Demo-Actor: STUDENT:12` ou `X-Demo-Actor: TEACHER:4` avec l'identifiant réel. Le serveur vérifie le rôle déclaré et l'affectation à chaque opération. Ce profil est falsifiable et ne prouve aucune identité. Aucun mécanisme de connexion ni réponse 401. Les corps utilisent `Content-Type: application/json`.

## Lecture et cycle du stage

Les chemins partent de `/api/v1`. Dans la suite, S désigne `/internships/{id}`. Les paramètres de chemin sont des identifiants numériques.

| Méthode | Chemin | Profil et entrée | Succès |
| --- | --- | --- | --- |
| GET | /students/{studentId}/internship | Étudiant concerné, paramètre facultatif academicYear=2026-2027, septembre à août UTC par défaut | 200 Stage |
| GET | /teachers/{teacherId}/internships | Enseignant concerné | 200 tableau de Stage, début décroissant |
| GET | S | Étudiant ou encadrant concerné | 200 Stage |
| PATCH | S | Encadrant, `{"status":"IN_PROGRESS"}` | 204 sans corps |

Stage contient id, title, academicYear, startDate, endDate, status, student, company, teacher (nullable). Une personne contient id, firstName, lastName et email. Une entreprise contient id, name, address et contactEmail. Dates au format YYYY-MM-DD.

Le PATCH proposé permet de passer de PLANNED à IN_PROGRESS puis à COMPLETED après approbation de toutes les étapes. CANCELLED est possible depuis les deux états ouverts. Les stages clos restent consultables.

## Historiques

Chaque ligne autorise GET sans corps pour les deux profils concernés (200, tableau y compris vide). Pour les quatre premières, GET avec suffixe `/{entryId}` renvoie aussi un élément (200). POST crée un élément (201, Location vers cet élément). La réponse ajoute id et les champs indiqués au corps envoyé.

| Chemin | Auteur POST | Exemple JSON | Champs ajoutés |
| --- | --- | --- | --- |
| S/progress-updates | Étudiant | `{"description":"Analyse","progressPercentage":25}` | createdAt |
| S/deliverables | Étudiant | `{"title":"Rapport","description":"V1","url":"https://example.org/rapport"}` | submittedAt |
| S/meetings | Encadrant | `{"scheduledAt":"2027-02-02T09:00:00Z","agenda":"Bilan","notes":"En ligne"}` | status SCHEDULED |
| S/observations | Encadrant | `{"type":"RECOMMENDATION","content":"Ajouter des tests"}` | createdAt |
| S/milestones | GET seul | Aucun | id, title, sequenceOrder, dueDate, status, feedback |

Les avancements et livrables exigent IN_PROGRESS. Le pourcentage facultatif est un entier entre 0 et 100. Un nombre décimal ou un statut numérique produit une réponse 400 sans écriture. Le lien HTTP(S) est limité à 2048 caractères, sans identifiants intégrés. Les titres et sujets sont limités à 160 caractères. Description de livrable et notes facultatives, 2000 caractères maximum. Texte d'avancement et contenu des observations limités à 3000. Le type accepte aussi OBSERVATION. Horodatages ISO-8601 en UTC.

## Décisions

| Méthode | Chemin | Profil et corps | Réponse |
| --- | --- | --- | --- |
| PATCH | S/meetings/{meetingId} | Encadrant, `{"status":"HELD"}` ou CANCELLED depuis SCHEDULED | 200 réunion |
| POST | S/milestones/{step}/submissions | Étudiant, sans corps, depuis PENDING ou REVISION_REQUIRED | 200 étape SUBMITTED |
| POST | S/milestones/{step}/reviews | Encadrant, `{"decision":"REVISION_REQUIRED","feedback":"Compléter le plan"}` ou `{"decision":"APPROVED"}` depuis SUBMITTED | 200 étape |

Les étapes nécessitent IN_PROGRESS. Un retour de 2000 caractères maximum est obligatoire pour une révision. Les deux PATCH complètent P1 et restent soumis à validation.

## Erreurs communes

Toutes les opérations peuvent retourner 400 (profil, paramètre ou JSON invalide), 403 (profil incompatible ou non affecté) ou 404 (ressource absente du périmètre). Une écriture peut retourner 409 si la transition ou l'état ne le permet pas. Exemple partiel de ProblemDetail pour une écriture refusée.

```json
{"status":409,"title":"Conflict","detail":"Le stage doit être en cours."}
```
