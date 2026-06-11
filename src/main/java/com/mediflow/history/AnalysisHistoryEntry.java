package com.mediflow.history;

import java.time.LocalDateTime;

/** Entrée dans l'historique des analyses d'un abonnement. */
public class AnalysisHistoryEntry {

    private final String subscriptionId;
    private final String patientId;
    private final String analysisType;
    private final double riskScore;
    private final String summary;
    private final LocalDateTime performedAt;

    /** Constructeur complet. */
    public AnalysisHistoryEntry(String subscriptionId, String patientId,
            String analysisType, double riskScore, String summary, LocalDateTime performedAt) {
        this.subscriptionId = subscriptionId;
        this.patientId = patientId;
        this.analysisType = analysisType;
        this.riskScore = riskScore;
        this.summary = summary;
        this.performedAt = performedAt;
    }

    /** Retourne l'id de l'abonnement associé. */
    public String getSubscriptionId() { return subscriptionId; }

    /** Retourne l'id du patient analysé. */
    public String getPatientId() { return patientId; }

    /** Retourne le type d'analyse. */
    public String getAnalysisType() { return analysisType; }

    /** Retourne le score de risque calculé. */
    public double getRiskScore() { return riskScore; }

    /** Retourne le résumé de l'analyse. */
    public String getSummary() { return summary; }

    /** Retourne la date d'exécution. */
    public LocalDateTime getPerformedAt() { return performedAt; }
}
