package com.mediflow.client.controller;

import com.mediflow.history.AnalysisHistoryEntry;
import com.mediflow.history.AnalysisHistoryRepository;
import com.mediflow.medical.analysis.AnalysisResult;
import com.mediflow.medical.engine.MedicalProcessor;
import com.mediflow.medical.engine.MedicalProcessorImpl;
import com.mediflow.subscription.service.SubscriptionService;
import java.util.List;

/** Gere les actions du dashboard. Command pattern. */
public class DashboardController {

    private final MedicalProcessor processor;
    private final SubscriptionService subscriptionService;
    private final AnalysisHistoryRepository historyRepo;
    private AnalysisResult lastResult;

    /** Constructeur sans persistance d'historique — utilisé par les tests. */
    public DashboardController(SubscriptionService subscriptionService) {
        this.subscriptionService = subscriptionService;
        this.processor = new MedicalProcessorImpl(subscriptionService);
        this.historyRepo = null;
    }

    /** Constructeur complet avec historique — utilisé par l'application réelle. */
    public DashboardController(SubscriptionService subscriptionService,
            AnalysisHistoryRepository historyRepo) {
        this.subscriptionService = subscriptionService;
        this.processor = new MedicalProcessorImpl(subscriptionService, historyRepo);
        this.historyRepo = historyRepo;
    }

    /** Analyse diabète par défaut (compatibilité). */
    public String analyzePatient(String patientId, String subscriptionId) {
        return analyzeType(patientId, "DIABETES", subscriptionId);
    }

    /** Lance une analyse du type spécifié et retourne le résultat formaté. */
    public String analyzeType(String patientId, String analysisType, String subscriptionId) {
        try {
            lastResult = processor.analyzeType(patientId, analysisType, subscriptionId);
            return String.format("[%s] Patient: %s | Score: %.1f/10%n→ %s",
                analysisType, lastResult.getPatientId(),
                lastResult.getRiskScore(), lastResult.getSummary());
        } catch (IllegalStateException | IllegalArgumentException e) {
            return "ERREUR: " + e.getMessage();
        }
    }

    /** Lance un batch et retourne le nombre de resultats. */
    public String runBatch(String subscriptionId) {
        try {
            List<AnalysisResult> results = processor.analyzeBatch(
                List.of("patient-001", "patient-002", "patient-003"), subscriptionId);
            lastResult = results.get(results.size() - 1);
            StringBuilder sb = new StringBuilder();
            sb.append(String.format("Batch terminé — %d patients analysés:%n", results.size()));
            for (AnalysisResult r : results) {
                sb.append(String.format("  • %s | Score: %.1f/10%n",
                    r.getPatientId(), r.getRiskScore()));
            }
            return sb.toString();
        } catch (IllegalStateException e) {
            return "ERREUR: " + e.getMessage();
        }
    }

    /** Exporte le dernier resultat dans le format demande. */
    public String exportLast(String format, String subscriptionId) {
        if (lastResult == null) {
            return "ERREUR: Aucune analyse effectuée.";
        }
        try {
            return processor.export(lastResult, format, subscriptionId);
        } catch (IllegalStateException e) {
            return "ERREUR: " + e.getMessage();
        }
    }

    /**
     * Retourne l'historique des analyses filtré par fenêtre temporelle (selon le niveau
     * d'abonnement) et isolé par tenant (§2.2 + §6.4).
     *
     * @param subscriptionId id de l'abonnement
     * @param tenantId       identifiant du tenant (isolation multi-tenant)
     */
    public List<AnalysisHistoryEntry> getHistory(String subscriptionId, String tenantId) {
        if (historyRepo == null) {
            return List.of();
        }
        int windowDays = subscriptionService.getHistoryWindowDays(subscriptionId);
        return historyRepo.findFiltered(subscriptionId, tenantId, windowDays);
    }
}
