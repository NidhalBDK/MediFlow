# Document de Conception — MediFlow Healthcare Platform

## 1. Description fonctionnelle

MediFlow est une plateforme Java de gestion et d'analyse de données médicales,
destinée aux professionnels de santé. L'accès aux fonctionnalités est contrôlé
par un système d'abonnement à 3 niveaux : Trial, Standard et Premium.

Le système repose sur 3 modules indépendants qui ne communiquent qu'à travers
des interfaces Java bien définies :

- **Medical Processing Engine** : analyses cliniques, exports multi-formats, traitement batch
- **Subscription Management** : abonnements, quotas, validation, multi-tenant
- **Client Interface** : interface graphique JavaFX pour les professionnels de santé

## 2. Choix d'architecture

Dès le départ, on a choisi de séparer strictement les 3 modules en packages Java
distincts. Cette décision garantit un faible couplage : le module client ne connaît
jamais les implémentations concrètes du module médical ou du module abonnement,
seulement leurs interfaces.

Ce choix facilite les tests unitaires, la maintenance et l'extensibilité du système.

## 3. Design Patterns utilisés

### Module Subscription

**Factory Method** — `SubscriptionFactory`

On aurait pu créer les abonnements avec une série de `if/else` selon le niveau.
On a préféré la Factory Method : chaque type d'abonnement est une classe indépendante
(TrialSubscription, StandardSubscription, PremiumSubscription). Pour ajouter un nouveau
niveau demain, on crée simplement une nouvelle classe sans toucher au code existant.
C'est le principe Open/Closed de SOLID.

**Strategy** — `ValidationRule`

Plutôt que d'empiler les règles de validation dans une seule méthode, chaque règle
est une classe indépendante : `ExpirationRule` vérifie la date, `ActiveStatusRule`
vérifie l'état. Le `SubscriptionValidator` applique toutes les règles sans les connaître
en détail. Ajouter une règle ne nécessite aucune modification du validateur.

### Module Medical Processing Engine

**Facade** — `MedicalProcessorImpl`

Le module client n'a pas à savoir comment fonctionne le moteur d'analyse en interne.
Il appelle simplement `analyze()`, `export()` ou `analyzeBatch()` sur l'interface
`MedicalProcessor`. Toute la complexité (AnalysisEngine, gestion des stratégies d'export,
vérification de l'abonnement) est cachée derrière cette façade.

**Strategy** — `ExportStrategy`

Même logique que pour les règles de validation : CSV, PDF, HL7 et FHIR sont chacun
une classe indépendante. Ajouter le format JSON demain ne nécessite qu'une nouvelle
classe, sans modifier une seule ligne existante.

### Module Client

**Command** — `DashboardController`

Chaque action de l'utilisateur (analyser, lancer un batch, exporter) est une méthode
indépendante dans le contrôleur. La vue JavaFX ne contient aucune logique métier,
elle délègue tout au contrôleur.

## 4. Principes SOLID respectés

- **SRP** : chaque classe a une responsabilité unique et clairement définie
- **OCP** : on peut ajouter de nouveaux niveaux d'abonnement ou formats d'export sans modifier le code existant
- **LSP** : Trial, Standard et Premium sont interchangeables via l'interface Subscription
- **ISP** : les interfaces sont spécialisées (MedicalProcessor, ExportStrategy, ValidationRule)
- **DIP** : tous les modules dépendent d'abstractions, jamais d'implémentations concrètes

## 5. Diagramme UML

![Architecture MediFlow](MediFlow_Architecture.png)

## 6. Fonctionnalités par niveau d'abonnement

| Fonctionnalité | Trial | Standard | Premium |
|---|---|---|---|
| Analyse dossiers patients | 10 max | Illimité | Illimité |
| Formats d'export | CSV | CSV, PDF | CSV, PDF, HL7, FHIR |
| Traitement batch | Non | Non | Oui |
| Analyses épidémiologiques | Non | Basiques | Avancées |
| Accès historique | 7 jours | 1 an | Illimité |

## 7. Répartition des tâches

| Membre | Tâches réalisées                                                                                                                               |
|---|------------------------------------------------------------------------------------------------------------------------------------------------|
| BOUDOKHANE Nidhal | Architecture générale,diagramme UML, Module Subscription, pipeline CI/CD, tests unitaires, configuration Maven                                |
| BARCHAH Mohamed Amine | Setup GitLab, gestion des branches, document de conception, diagramme UML, issues GitLab  ,Module Client JavaFX, Module Medical,tests unitaires |

