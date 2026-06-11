# MediFlow Healthcare Platform

Application Java SaaS de gestion et d'analyse de données médicales destinée aux professionnels de santé.

## Modules
- **Medical Processing Engine** : analyses cliniques, exports multi-formats (CSV, PDF, HL7, FHIR), traitement batch
- **Subscription Management** : abonnements Trial/Standard/Premium, quotas, validation, multi-tenant
- **Client Interface** : interface graphique JavaFX avec login, dashboard et exports

## Stack technique
- Java 23
- Maven 3.9
- JUnit 5 + Mockito
- Checkstyle
- JavaFX 23
- iText 5 (export PDF)
- Dataset : Pima Indians Diabetes (UCI/Kaggle)

## Lancer l'application
```bash
mvn javafx:run
```

## Lancer les tests
```bash
mvn test
```

## Générer la Javadoc
```bash
mvn javadoc:javadoc
```

## Pipeline CI/CD
- **build** : compilation Maven
- **lint** : score qualité code
- **test** : 22 tests JUnit
- **deploy** : package JAR

## Equipe
- BOUDOKHANE Nidhal
- BARCHAH Mohamed Amine