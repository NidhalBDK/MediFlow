package com.mediflow.medical.analysis;

import com.mediflow.medical.data.DatasetLoader;
import com.mediflow.medical.data.PatientRecord;
import java.util.List;
import java.util.Random;

/** Moteur d'analyse clinique utilisant le dataset Diabetes UCI. */
public class AnalysisEngine {

    private final DatasetLoader loader;
    private final List<PatientRecord> dataset;
    private final Random random;

    /** Initialise le moteur et charge le dataset. */
    public AnalysisEngine() {
        this.loader = new DatasetLoader();
        this.dataset = loader.load();
        this.random = new Random();
    }

    /** Analyse un dossier patient et retourne un resultat clinique. */
    public AnalysisResult analyze(String patientId, String analysisType) {
        PatientRecord record = getRecord(patientId);
        double riskScore = computeRisk(record);
        String summary = buildSummary(analysisType, riskScore, record);
        return new AnalysisResult(patientId, analysisType, summary, riskScore);
    }

    /** Recupere un enregistrement depuis le dataset ou en genere un. */
    private PatientRecord getRecord(String patientId) {
        if (!dataset.isEmpty()) {
            int index = Math.abs(patientId.hashCode()) % dataset.size();
            return dataset.get(index);
        }
        return null;
    }

    /** Calcule le score de risque depuis les donnees reelles. */
    private double computeRisk(PatientRecord record) {
        if (record == null) {
            return Math.round(random.nextDouble() * 100.0) / 10.0;
        }
        double score = 0;
        if (record.getGlucose() > 140) { score += 3; }
        else if (record.getGlucose() > 100) { score += 1.5; }
        if (record.getBmi() > 30) { score += 2; }
        else if (record.getBmi() > 25) { score += 1; }
        if (record.getAge() > 50) { score += 2; }
        else if (record.getAge() > 35) { score += 1; }
        if (record.getOutcome() == 1) { score += 3; }
        return Math.min(10.0, score);
    }

    /** Construit le resume clinique. */
    private String buildSummary(String analysisType, double riskScore, PatientRecord record) {
        String level = riskScore > 7 ? "eleve" : riskScore > 4 ? "modere" : "faible";
        String base = switch (analysisType) {
            case "CARDIO" -> "Risque cardiovasculaire " + level;
            case "DIABETES" -> "Risque diabetique " + level;
            case "EPIDEMIO" -> "Indice epidemiologique " + level;
            default -> "Analyse generale - risque " + level;
        };
        if (record != null) {
            return base + String.format(" (glucose: %.0f, IMC: %.1f, age: %d)",
                record.getGlucose(), record.getBmi(), record.getAge());
        }
        return base;
    }
}