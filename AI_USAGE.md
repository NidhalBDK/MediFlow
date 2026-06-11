# Déclaration d'utilisation de l'IA — MediFlow Healthcare Platform

## Outils utilisés

| Outil | Usage |
|---|---|
| Claude (Anthropic) | Assistance à l'architecture, génération de code, revue, corrections de bugs |
| GitHub Copilot | Autocomplétion dans l'IDE |

## Détail des contributions IA par fonctionnalité

### Architecture et design patterns
- **Aide conceptuelle** : discussion sur le choix Factory Method vs Abstract Factory pour la création d'abonnements
- **Aide conceptuelle** : validation du pattern Facade pour `MedicalProcessorImpl`
- Toutes les décisions finales ont été prises et validées par l'équipe

### Persistance SQLite
- **Génération assistée** : squelette de `DatabaseManager` (schéma SQL, gestion connexion)
- **Revue humaine** : vérification de la gestion des exceptions, choix de `INSERT OR REPLACE`
- **Écriture humaine** : logique du cache d'identité dans `SubscriptionRepository`

### Chiffrement AES-256-GCM
- **Génération assistée** : implémentation de `CryptoService` (IV aléatoire, GCM tag)
- **Revue humaine** : vérification de la dérivation de clé via SHA-256, conformité aux bonnes pratiques

### Dashboard admin JavaFX
- **Aide conceptuelle** : pattern `TableCell` avec boutons d'action dans une colonne
- **Génération assistée** : structure initiale de `AdminDashboardView`
- **Écriture humaine** : logique de rafraîchissement, intégration avec `AdminDashboardController`

### Logging des accès non autorisés
- **Écriture humaine** : décision de tronquer les IDs dans les logs (jamais de clé complète)
- **Génération assistée** : insertion SQL dans `access_logs`

### Persistance des credentials utilisateurs
- **Génération assistée** : table `credentials`, méthodes `saveCredentials` / `loadAllCredentials`
- **Aide conceptuelle** : identification du bug HashMap en mémoire lors de la fermeture de l'app

### Historique avec fenêtre temporelle (§2.2)
- **Génération assistée** : méthode `getHistoryWindowDays()` dans l'interface `Subscription` et les 3 sous-classes
- **Génération assistée** : requête SQL filtrée par date dans `AnalysisHistoryRepository.findFiltered()`
- **Aide conceptuelle** : identification du manque dans le code existant

### Isolation multi-tenant stricte (§6.4)
- **Génération assistée** : JOIN `usage_history × subscriptions` pour vérifier la propriété du tenant
- **Aide conceptuelle** : explication du risque de fuite de données entre tenants

### Tests JUnit
- **Génération assistée** : 3 tests sur la fenêtre historique (`testFenetreHistoriqueTrialSeptJours`, etc.)
- **Écriture humaine** : tous les autres tests (21 sur 26) ont été écrits manuellement

## Proportion estimée

| Catégorie | Part IA | Part humaine |
|---|---|---|
| Architecture / design | 20% | 80% |
| Code métier | 35% | 65% |
| Infrastructure (DB, crypto) | 40% | 60% |
| Tests | 12% | 88% |
| Documentation | 25% | 75% |

## Déclaration

Tout le code généré par IA a été relu, compris et validé par l'équipe avant intégration.
Aucune ligne n'a été copiée-collée sans compréhension. Les décisions d'architecture
restent la responsabilité de l'équipe projet.
