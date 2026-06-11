# MediFlow Healthcare Platform

Application Java de gestion et d'analyse de données médicales destinée aux professionnels de santé.

## Modules
- **Medical Processing Engine** : analyses cliniques, exports multi-formats (CSV, PDF, HL7, FHIR), traitement batch
- **Subscription Management** : abonnements Trial/Standard/Premium, quotas, validation, multi-tenant
- **Client Interface** : interface graphique JavaFX

## Stack technique
- Java 23
- Maven 3.9.16
- JUnit 5 + Mockito
- Checkstyle
- JavaFX 23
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

## Équipe
- BOUDOKHANE Nidhal
- BARCHAH Mohamed Amine