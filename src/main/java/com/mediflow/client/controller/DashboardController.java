package com.mediflow.client.controller;

import com.mediflow.medical.analysis.AnalysisResult;
import com.mediflow.medical.engine.MedicalProcessor;
import com.mediflow.medical.engine.MedicalProcessorImpl;
import com.mediflow.subscription.service.SubscriptionService;
import java.util.List;

/** Gere les actions du dashboard. Command pattern. */
public class DashboardController {

    private final MedicalProcessor processor;
    private AnalysisResult lastResult;

    /** Initialise le controller avec le service d'abonnement. */
    public DashboardController(SubscriptionService subscriptionService) {
        this.processor = new MedicalProcessorImpl(subscriptionService);
    }

    /** Analyse un patient et retourne le resultat en texte. */
    public String analyzePatient(String patientId, String subscriptionId) {
        try {
            lastResult = processor.analyze(patientId, subscriptionId);
            return String.format("Analyse OK - Patient: %s | Risque: %.1f | %s",
                lastResult.getPatientId(),
                lastResult.getRiskScore(),
                lastResult.getSummary());
        } catch (IllegalStateException e) {
            return "ERREUR: " + e.getMessage();
        }
    }

    /** Lance un batch et retourne le nombre de resultats. */
    public String runBatch(String subscriptionId) {
        try {
            List<AnalysisResult> results = processor.analyzeBatch(
                List.of("patient-001", "patient-002", "patient-003"), subscriptionId);
            lastResult = results.get(results.size() - 1);
            return String.format("Batch termine - %d patients analyses.", results.size());
        } catch (IllegalStateException e) {
            return "ERREUR: " + e.getMessage();
        }
    }

    /** Exporte le dernier resultat dans le format demande. */
    public String exportLast(String format, String subscriptionId) {
        if (lastResult == null) {
            return "ERREUR: Aucune analyse effectuee.";
        }
        try {
            return processor.export(lastResult, format, subscriptionId);
        } catch (IllegalStateException e) {
            return "ERREUR: " + e.getMessage();
        }
    }
}