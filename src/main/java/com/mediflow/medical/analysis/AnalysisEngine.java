package com.mediflow.medical.analysis;

import com.mediflow.medical.data.DatasetLoader;
import com.mediflow.medical.data.PatientRecord;
import java.util.List;

/** Moteur d'analyse clinique utilisant le dataset Diabetes UCI. */
public class AnalysisEngine {

    private final List<PatientRecord> dataset;

    /** Initialise le moteur et charge le dataset. */
    public AnalysisEngine() {
        this.dataset = new DatasetLoader().load();
    }

    /** Analyse diabète : glucose, IMC, grossesses, outcome. */
    public AnalysisResult analyzeDiabetes(String patientId) {
        PatientRecord r = getRecord(patientId);
        if (r == null) {
            return new AnalysisResult(patientId, "DIABETES", "Données insuffisantes", 0.0);
        }
        double score = 0;
        if (r.getGlucose() > 140) { score += 3.5; }
        else if (r.getGlucose() > 100) { score += 1.5; }
        if (r.getBmi() > 30) { score += 2.5; }
        else if (r.getBmi() > 25) { score += 1.0; }
        if (r.getPregnancies() > 5) { score += 1.0; }
        if (r.getOutcome() == 1) { score += 3.0; }
        score = Math.min(10.0, score);
        String risk = score > 7 ? "ÉLEVÉ" : score > 4 ? "MODÉRÉ" : "FAIBLE";
        String summary = String.format(
            "Risque diabétique %s | Glucose: %.0f mg/dL | IMC: %.1f | Gross.: %d | Score: %.1f/10",
            risk, r.getGlucose(), r.getBmi(), r.getPregnancies(), score);
        return new AnalysisResult(patientId, "DIABETES", summary, score);
    }

    /** Analyse cardiovasculaire : tension artérielle, âge, IMC. */
    public AnalysisResult analyzeCardio(String patientId) {
        PatientRecord r = getRecord(patientId);
        if (r == null) {
            return new AnalysisResult(patientId, "CARDIO", "Données insuffisantes", 0.0);
        }
        double score = 0;
        // Tension > 90 mmHg = hypertension
        if (r.getBloodPressure() > 90) { score += 3.0; }
        else if (r.getBloodPressure() > 70) { score += 1.5; }
        if (r.getAge() > 60) { score += 3.0; }
        else if (r.getAge() > 45) { score += 2.0; }
        else if (r.getAge() > 35) { score += 1.0; }
        if (r.getBmi() > 30) { score += 2.0; }
        else if (r.getBmi() > 25) { score += 1.0; }
        score = Math.min(10.0, score);
        String risk = score > 7 ? "ÉLEVÉ" : score > 4 ? "MODÉRÉ" : "FAIBLE";
        String summary = String.format(
            "Risque cardio %s | TA: %.0f mmHg | Âge: %d ans | IMC: %.1f | Score: %.1f/10",
            risk, r.getBloodPressure(), r.getAge(), r.getBmi(), score);
        return new AnalysisResult(patientId, "CARDIO", summary, score);
    }

    /** Épidémiologie basique : stats de prévalence sur la cohorte complète. */
    public AnalysisResult analyzeEpidemiologyBasic(String patientId) {
        if (dataset.isEmpty()) {
            return new AnalysisResult(patientId, "EPIDEMIO_BASIC", "Dataset vide", 0.0);
        }
        PatientRecord patient = getRecord(patientId);
        int total = dataset.size();
        long diabetic = dataset.stream().filter(r -> r.getOutcome() == 1).count();
        double prevalence = (double) diabetic / total * 100;
        double avgGlucose = dataset.stream().mapToDouble(PatientRecord::getGlucose).average().orElse(0);
        double avgBmi = dataset.stream().mapToDouble(PatientRecord::getBmi).average().orElse(0);
        double score = Math.min(10.0, prevalence / 10.0 * 3.0);
        String patientCtx = patient != null
            ? String.format(" | Patient: %.0f vs moy %.0f mg/dL", patient.getGlucose(), avgGlucose)
            : "";
        String summary = String.format(
            "Cohorte %d patients | Prévalence DT2: %.1f%% | Glucose moy: %.0f | IMC moy: %.1f%s",
            total, prevalence, avgGlucose, avgBmi, patientCtx);
        return new AnalysisResult(patientId, "EPIDEMIO_BASIC", summary, score);
    }

    /** Épidémiologie avancée : corrélations de Pearson entre variables et diagnostic DT2. */
    public AnalysisResult analyzeEpidemiologyAdvanced(String patientId) {
        if (dataset.isEmpty()) {
            return new AnalysisResult(patientId, "EPIDEMIO_ADVANCED", "Dataset vide", 0.0);
        }
        int n = dataset.size();
        double[] glucose = new double[n];
        double[] bmi = new double[n];
        double[] age = new double[n];
        double[] outcome = new double[n];
        int diabeticCount = 0;
        for (int i = 0; i < n; i++) {
            PatientRecord r = dataset.get(i);
            glucose[i] = r.getGlucose();
            bmi[i] = r.getBmi();
            age[i] = r.getAge();
            outcome[i] = r.getOutcome();
            if (r.getOutcome() == 1) { diabeticCount++; }
        }
        double corrGlucose = pearsonCorrelation(glucose, outcome);
        double corrBmi = pearsonCorrelation(bmi, outcome);
        double corrAge = pearsonCorrelation(age, outcome);
        double prevalence = (double) diabeticCount / n * 100;
        // Score pondéré : prévalence + force du prédicteur principal
        double score = Math.min(10.0, prevalence / 10.0 * 3.0 + corrGlucose * 4.0);
        String summary = String.format(
            "Cohorte: %d | Prévalence: %.1f%% | r(glucose,DT2): %.2f | r(IMC,DT2): %.2f | r(âge,DT2): %.2f",
            n, prevalence, corrGlucose, corrBmi, corrAge);
        return new AnalysisResult(patientId, "EPIDEMIO_ADVANCED", summary, score);
    }

    /** Récupère un enregistrement patient par hash de son id. */
    private PatientRecord getRecord(String patientId) {
        if (dataset.isEmpty()) { return null; }
        return dataset.get(Math.abs(patientId.hashCode()) % dataset.size());
    }

    /** Coefficient de corrélation de Pearson entre deux séries de valeurs. */
    private double pearsonCorrelation(double[] x, double[] y) {
        int n = x.length;
        double sumX = 0, sumY = 0, sumXY = 0, sumX2 = 0, sumY2 = 0;
        for (int i = 0; i < n; i++) {
            sumX += x[i]; sumY += y[i]; sumXY += x[i] * y[i];
            sumX2 += x[i] * x[i]; sumY2 += y[i] * y[i];
        }
        double num = n * sumXY - sumX * sumY;
        double den = Math.sqrt((n * sumX2 - sumX * sumX) * (n * sumY2 - sumY * sumY));
        return den == 0 ? 0 : num / den;
    }
}
