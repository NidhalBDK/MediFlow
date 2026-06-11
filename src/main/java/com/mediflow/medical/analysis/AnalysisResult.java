package com.mediflow.medical.analysis;

import java.time.LocalDateTime;

/** Contient le resultat d'une analyse clinique. */
public class AnalysisResult {

    private final String patientId;
    private final String analysisType;
    private final String summary;
    private final double riskScore;
    private final LocalDateTime date;

    /** Constructeur complet. */
    public AnalysisResult(String patientId, String analysisType,
            String summary, double riskScore) {
        this.patientId = patientId;
        this.analysisType = analysisType;
        this.summary = summary;
        this.riskScore = riskScore;
        this.date = LocalDateTime.now();
    }

    /** Retourne l'id du patient. */
    public String getPatientId() { return patientId; }

    /** Retourne le type d'analyse. */
    public String getAnalysisType() { return analysisType; }

    /** Retourne le resume. */
    public String getSummary() { return summary; }

    /** Retourne le score de risque. */
    public double getRiskScore() { return riskScore; }

    /** Retourne la date de l'analyse. */
    public LocalDateTime getDate() { return date; }
}