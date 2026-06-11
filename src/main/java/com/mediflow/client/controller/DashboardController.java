package com.mediflow.client.controller;

import com.mediflow.medical.analysis.AnalysisResult;
import com.mediflow.medical.engine.MedicalProcessor;
import java.util.List;

/**
 * Gère les actions du tableau de bord médical.
 */
public class DashboardController {

    private final MedicalProcessor processor;
    private AnalysisResult lastResult;

    /**
     * Initialise le contrôleur via l'injection de dépendance.
     *
     * @param processor Le processeur médical abstrait (interface).
     */
    public DashboardController(MedicalProcessor processor) {
        this.processor = processor;
    }

    /**
     * Analyse un patient et retourne le résultat formaté en texte.
     *
     * @param patientId L'identifiant du patient.
     * @param subscriptionId L'identifiant de l'abonnement actif.
     * @return Le résumé de l'analyse ou un message d'erreur.
     */
    public String analyzePatient(String patientId, String subscriptionId) {
        try {
            this.lastResult = processor.analyze(patientId, subscriptionId);
            return String.format("Analyse OK - Patient: %s | Risque: %.1f | %s",
                    lastResult.getPatientId(),
                    lastResult.getRiskScore(),
                    lastResult.getSummary());
        } catch (IllegalStateException e) {
            return "ERREUR: " + e.getMessage();
        }
    }

    /**
     * Lance un traitement par lots et retourne le nombre de résultats.
     *
     * @param patientIds La liste dynamique des patients à analyser.
     * @param subscriptionId L'identifiant de l'abonnement actif.
     * @return Le statut du batch.
     */
    public String runBatch(List<String> patientIds, String subscriptionId) {
        if (patientIds == null || patientIds.isEmpty()) {
            return "ERREUR: La liste des patients à analyser est vide.";
        }

        try {
            List<AnalysisResult> results = processor.analyzeBatch(patientIds, subscriptionId);

            if (!results.isEmpty()) {
                this.lastResult = results.get(results.size() - 1);
            }

            return String.format("Batch terminé - %d patients analysés.", results.size());
        } catch (IllegalStateException e) {
            return "ERREUR: " + e.getMessage();
        }
    }

    /**
     * Exporte le dernier résultat d'analyse dans le format demandé.
     *
     * @param format Le format d'export (ex: "PDF").
     * @param subscriptionId L'identifiant de l'abonnement actif.
     * @return L'export sous forme de chaîne de caractères ou un message d'erreur.
     */
    public String exportLast(String format, String subscriptionId) {
        if (this.lastResult == null) {
            return "ERREUR: Aucune analyse effectuée pour l'export.";
        }

        try {
            return processor.export(lastResult, format, subscriptionId);
        } catch (IllegalStateException e) {
            return "ERREUR: " + e.getMessage();
        }
    }
}