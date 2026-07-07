# MediFlow Healthcare Platform

Application Java SaaS de gestion et d'analyse de données médicales destinée aux professionnels de santé.

Projet réalisé dans le cadre d'un challenge technique (ESIEA, semestre 6).

## Modules

- **Medical Processing Engine** (`medical`) — analyses cliniques, exports multi-formats (CSV, PDF, HL7, FHIR), traitement batch. Patterns : Strategy, Façade.
- **Subscription Management** (`subscription`) — abonnements Trial/Standard/Premium, quotas, validation, isolation multi-tenant. Patterns : Factory Method, Strategy.
- **Client Interface** (`client`) — interface graphique JavaFX (login, dashboard, exports). Pattern : Command.

## Stack technique

- Java 23
- Maven 3.9
- JavaFX 23 (classifier `win` dans le `pom.xml` — adapter selon l'OS pour builder sur Linux/macOS)
- JUnit 5 + Mockito
- iText 5 (export PDF)
- SQLite (JDBC, persistance locale, credentials chiffrés en AES-256-GCM)
- Checkstyle
- CI/CD GitLab (build / lint / test / deploy)
- Dataset : Pima Indians Diabetes (UCI/Kaggle)

## Build et lancement

```bash
# Compiler et lancer les tests
mvn clean install

# Lancer l'application (interface JavaFX)
mvn javafx:run

# Lancer uniquement les tests
mvn test

# Générer la Javadoc
mvn javadoc:javadoc
```

### Résultats des tests

`mvn clean install` exécute **32 tests JUnit** répartis sur 5 classes de test (client, historique, moteur médical, service et validation d'abonnements) — **0 échec, 0 erreur**.

## Comptes de démonstration

L'application initialise 3 comptes de test au premier lancement, uniquement à des fins de démonstration :

| Utilisateur | Mot de passe | Niveau |
|---|---|---|
| `admin` | `admin123` | PREMIUM |
| `user` | `user123` | STANDARD |
| `trial` | `trial123` | TRIAL |

## ⚠️ Disclaimer sécurité

La clé de chiffrement AES-256-GCM utilisée par `CryptoService` (`src/main/java/com/mediflow/security/CryptoService.java`) est **codée en dur dans le code source** à des fins de démonstration pédagogique. En conditions de production, cette clé proviendrait d'un coffre-fort de secrets (vault) ou d'une variable d'environnement, et ne serait jamais versionnée. Ce choix est documenté et assumé dans le code (voir commentaire associé) ainsi que dans [`AI_USAGE.md`](AI_USAGE.md).

## Pipeline CI/CD

- **build** : compilation Maven
- **lint** : score qualité de code (badge)
- **test** : 32 tests JUnit (rapport Surefire)
- **deploy** : package du JAR final (fat jar avec JavaFX/SQLite/iText embarqués)

## Équipe

Projet réalisé en binôme :
- **Nidhal Boudokhane** ([NidhalBDK](https://github.com/NidhalBDK)) — contribution principale
- **Mohamed Amine Barchah**

> Note : dans l'historique des commits, le nom de Mohamed Amine Barchah apparaît sous plusieurs graphies (`BARCHAH`, `Mohamed Amine BARCHAH`, `BARCHAH Mohamed Amine`) selon la configuration git locale utilisée au fil du projet. Il s'agit bien du même contributeur.

## Documentation complémentaire

- [`documents/conception.md`](documents/conception.md) — document de conception
- [`documents/architecture.puml`](documents/architecture.puml) / [`documents/MediFlow_Architecture.png`](documents/MediFlow_Architecture.png) — diagramme d'architecture
- [`documents/javadoc/`](documents/javadoc/index.html) — Javadoc générée
- [`AI_USAGE.md`](AI_USAGE.md) — déclaration d'utilisation de l'IA
