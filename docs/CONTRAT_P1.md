# P1 - Modèle métier et contrat d'intégration

**État du contrat proposé** — La validation conjointe reste à consigner. Les PR #9, #10 et #12 ont intégré le suivi dans main.

## Vérification P2

Les dix lignes du contrat REST ci-dessous correspondent aux méthodes de TrackingController. Les [DTO et exemples HTTP](API_SUIVI.md) précisent les champs et les erreurs. Le code actuel applique les choix suivants, à confirmer ensemble.

| Point | Comportement intégré |
| --- | --- |
| Historique | Un stage par étudiant et année, année active de septembre à août UTC, paramètre academicYear facultatif |
| Étapes | Cadrage et Rapport final obligatoires, échéances au début et à la fin du stage. Initialisation des stages sans étape au démarrage |
| Livrables | Lien HTTP(S) validé comme URI puis conservé sous forme de texte |
| Accès | Profil déclaré par X-Demo-Actor et contrôle de l'affectation. Aucune preuve d'identité, usage local uniquement |
| Réunions | L'encadrant affecté peut planifier puis marquer comme tenue ou annulée une réunion planifiée sur un stage ouvert |

Les deux PATCH proposés pour le cycle du stage et des réunions complètent le tableau initial. Les quatre GET individuels permettent de lire les ressources créées via Location. La soumission et l'examen modifient une étape existante et renvoient 200. La progression déclarée reste indépendante des approbations.

Ce document fixe un vocabulaire et un contrat commun aux parcours SSR d'administration et REST/CSR de suivi. Les noms de classes, champs et routes sont en anglais; les libellés d'interface restent en français.

## Modèle métier proposé

```mermaid
classDiagram
    class Student {
        Long id
        String studentNumber
        String firstName
        String lastName
        String email
    }
    class Teacher {
        Long id
        String firstName
        String lastName
        String email
    }
    class Company {
        Long id
        String name
        String address
        String contactEmail
    }
    class Internship {
        Long id
        String title
        String academicYear
        LocalDate startDate
        LocalDate endDate
        InternshipStatus status
    }
    class ProgressUpdate {
        Long id
        String description
        Integer progressPercentage
        Instant createdAt
    }
    class Deliverable {
        Long id
        String title
        String description
        URI url
        Instant submittedAt
    }
    class FollowUpMeeting {
        Long id
        Instant scheduledAt
        String agenda
        String notes
        MeetingStatus status
    }
    class Observation {
        Long id
        ObservationType type
        String content
        Instant createdAt
    }
    class Milestone {
        Long id
        String title
        Integer sequenceOrder
        LocalDate dueDate
        MilestoneStatus status
        String feedback
    }

    Student "1" --> "0..*" Internship : owns history
    Company "1" --> "0..*" Internship : hosts
    Teacher "0..1" --> "0..*" Internship : supervises
    Internship "1" *-- "0..*" ProgressUpdate
    Internship "1" *-- "0..*" Deliverable
    Internship "1" *-- "0..*" FollowUpMeeting
    Internship "1" *-- "0..*" Observation
    Internship "1" *-- "1..*" Milestone
```

### Cardinalités et règles

- Un stage appartient à un seul étudiant et une seule entreprise. Un étudiant et une entreprise peuvent avoir plusieurs stages au fil du temps.
- Un stage peut être créé sans encadrant puis être affecté à un enseignant; un enseignant peut encadrer plusieurs stages.
- Proposition de contrainte: un seul stage par étudiant et par `academicYear`. Cette règle permet de conserver l'historique et évite deux stages concurrents pour la même année.
- Les réunions, avancements, livrables, observations et étapes appartiennent à un seul stage. Ils ne sont pas partagés entre stages.
- Un livrable est stocké comme lien (`URI`) au MVP; le téléversement de fichiers reste hors périmètre tant qu'il n'est pas décidé.
- Une observation est publiée par l'encadrant et distingue `OBSERVATION` de `RECOMMENDATION`.
- Un stage possède au moins une étape. Les étapes sont ordonnées par `sequenceOrder`; leur modèle (liste fixe ou configurable par stage) reste à confirmer.
- Les adresses email sont uniques pour les étudiants et enseignants; `studentNumber` est unique. Les dates du stage doivent respecter `startDate <= endDate`.
- Les dates/heures persistées sont en UTC (`Instant`); les dates sans heure utilisent `LocalDate`.

## Statuts et transitions

`InternshipStatus`: `PLANNED`, `IN_PROGRESS`, `COMPLETED`, `CANCELLED`.

- Création: `PLANNED`.
- Démarrage: `PLANNED -> IN_PROGRESS`.
- Fin normale: `IN_PROGRESS -> COMPLETED`, lorsque toutes les étapes obligatoires sont approuvées.
- Annulation: `PLANNED` ou `IN_PROGRESS -> CANCELLED`.
- Un stage `COMPLETED` ou `CANCELLED` est terminal; toute autre transition est refusée.

`MilestoneStatus`: `PENDING`, `SUBMITTED`, `APPROVED`, `REVISION_REQUIRED`.

- L'étudiant soumet une étape `PENDING` ou `REVISION_REQUIRED`: elle passe à `SUBMITTED`.
- L'encadrant examine une étape `SUBMITTED`: elle passe à `APPROVED` ou `REVISION_REQUIRED`; un retour est requis si une révision est demandée.
- Une étape approuvée n'est pas réouverte dans le MVP.

`MeetingStatus`: `SCHEDULED`, `HELD`, `CANCELLED`. Une réunion planifiée peut être tenue ou annulée; une réunion tenue/annulée est terminale.

`ObservationType`: `OBSERVATION`, `RECOMMENDATION`.

## Contrat des opérations métier

Les deux interfaces utilisent les mêmes services métier; les contrôleurs MVC et REST ne contiennent pas de règles métier et n'accèdent pas directement aux repositories.

| Opération | Responsable fonctionnel | Règles principales |
| --- | --- | --- |
| Créer/modifier étudiant, enseignant ou entreprise | Administration SSR (Slim) | Valider les champs et unicités; empêcher une suppression qui laisserait des stages incohérents. |
| Créer un stage et affecter son encadrant | Administration SSR (Slim) | Étudiant/entreprise/enseignant existants; unicité étudiant-année; encadrant modifiable par l'administration. |
| Consulter les stages d'un encadrant | Suivi (Mohamed) | Retourner uniquement les stages affectés à cet enseignant. |
| Déclarer un avancement / ajouter un livrable | Étudiant (Mohamed) | Le stage doit être `IN_PROGRESS`; pourcentage facultatif entre 0 et 100; URL de livrable valide. |
| Planifier une réunion / publier une observation | Encadrant (Mohamed) | Stage affecté à l'encadrant; contenu requis; réunion dans un état autorisant l'action. |
| Soumettre une étape / examiner sa soumission | Étudiant / encadrant (Mohamed) | Respecter les transitions définies; seul l'encadrant du stage peut valider. |

Le service de stage partagé fournit au minimum les consultations par identifiant, étudiant et encadrant, ainsi que la création et l'affectation. Les opérations de suivi passent par un service métier qui vérifie l'état du stage et les transitions avant persistance.

## Contrat REST proposé

Préfixe versionné: `/api/v1`. Les réponses utilisent des DTO; aucune entité JPA n'est exposée directement.

| Méthode et route | Usage |
| --- | --- |
| `GET /api/v1/students/{studentId}/internship` | Consulter le stage de l'étudiant pour l'année active. |
| `GET /api/v1/teachers/{teacherId}/internships` | Lister les stages affectés à l'encadrant. |
| `GET /api/v1/internships/{internshipId}` | Consulter un stage et ses informations principales. |
| `GET, POST /api/v1/internships/{internshipId}/progress-updates` | Consulter ou déclarer un avancement. |
| `GET, POST /api/v1/internships/{internshipId}/deliverables` | Consulter ou ajouter un livrable par lien. |
| `GET, POST /api/v1/internships/{internshipId}/meetings` | Consulter ou planifier une réunion. |
| `GET, POST /api/v1/internships/{internshipId}/observations` | Consulter ou publier une observation/recommandation. |
| `GET /api/v1/internships/{internshipId}/milestones` | Consulter les étapes et leurs statuts. |
| `POST /api/v1/internships/{internshipId}/milestones/{milestoneId}/submissions` | Soumettre une étape à validation. |
| `POST /api/v1/internships/{internshipId}/milestones/{milestoneId}/reviews` | Approuver ou demander une révision; corps: décision et retour éventuel. |

Les opérations d'administration restent d'abord dans les contrôleurs SSR. Elles appellent les mêmes services et peuvent être exposées en REST ultérieurement sans dupliquer le métier.

## DTO et erreurs

- DTO d'entrée/sortie dédiés dans `tn.iit.stages.dto`; validation des entrées avec Jakarta Bean Validation.
- Les dates/horodatages JSON utilisent ISO-8601; les enums utilisent leurs noms en majuscules.
- Réponses d'erreur sous forme `ProblemDetail` Spring: `400` pour une entrée invalide, `404` pour une ressource absente, `409` pour une unicité ou transition métier invalide.
- Chaque création renvoie `201 Created` et un en-tête `Location`; consultation réussie renvoie `200 OK`.

## Décisions à faire approuver

Les deux membres restent responsables de confirmer ou corriger les choix relevés ci-dessus.

1. Acceptez-vous un historique de plusieurs stages par étudiant, avec au plus un stage par année académique?
2. Les étapes sont-elles un ensemble fixe initialisé pour chaque stage, ou l'administration peut-elle les configurer?
3. Les livrables sont-ils des liens uniquement au MVP?
4. L'application sera-t-elle limitée à une démonstration locale sans authentification, ou faut-il inclure authentification et rôles? Les identifiants dans les routes ne constituent pas un contrôle d'accès; ne pas exposer l'application publiquement sans protection adaptée.
5. Qui peut planifier une réunion et modifier/annuler une réunion déjà planifiée?

## Critères de validation P1

- Slim et Mohamed approuvent les cardinalités, règles d'unicité et statuts ci-dessus, ou corrigent la proposition dans ce document.
- Les deux membres approuvent le préfixe et les opérations REST dont l'interface CSR dépend.
- Les changements d'accord sont répercutés dans les diagrammes et le README avant la création des entités JPA.