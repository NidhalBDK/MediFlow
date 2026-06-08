package com.mediflow.medical.analysis;

import java.util.Random;

/** Moteur d'analyse clinique - simule les analyses sur les dossiers patients. */
public class AnalysisEngine {

    private final Random random = new Random();

    /** Analyse un dossier patient et retourne un resultat. */
    public AnalysisResult analyze(String patientId, String analysisType) {
        double riskScore = Math.round(random.nextDouble() * 100.0) / 10.0;
        String summary = buildSummary(analysisType, riskScore);
        return new AnalysisResult(patientId, analysisType, summary, riskScore);
    }

    /** Construit un resume selon le type d'analyse. */
    private String buildSummary(String analysisType, double riskScore) {
        String level = riskScore > 7 ? "eleve" : riskScore > 4 ? "modere" : "faible";
        return switch (analysisType) {
            case "CARDIO" -> "Risque cardiovasculaire " + level;
            case "DIABETES" -> "Risque diabetique " + level;
            case "EPIDEMIO" -> "Indice epidemiologique " + level;
            default -> "Analyse generale - risque " + level;
        };
    }
}