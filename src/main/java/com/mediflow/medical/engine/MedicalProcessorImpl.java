package com.mediflow.medical.engine;

import com.mediflow.history.AnalysisHistoryEntry;
import com.mediflow.history.AnalysisHistoryRepository;
import com.mediflow.medical.analysis.AnalysisEngine;
import com.mediflow.medical.analysis.AnalysisResult;
import com.mediflow.medical.export.CsvExportStrategy;
import com.mediflow.medical.export.ExportStrategy;
import com.mediflow.medical.export.FhirExportStrategy;
import com.mediflow.medical.export.Hl7ExportStrategy;
import com.mediflow.medical.export.PdfExportStrategy;
import com.mediflow.security.AccessLogger;
import com.mediflow.subscription.service.SubscriptionService;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Implementation du moteur medical. Facade pattern. */
public class MedicalProcessorImpl implements MedicalProcessor {

    private final AnalysisEngine analysisEngine;
    private final SubscriptionService subscriptionService;
    private final Map<String, ExportStrategy> exportStrategies;
    // null en mode test — pas de persistance de l'historique
    private final AnalysisHistoryRepository historyRepo;

    /** Constructeur sans persistance — utilisé par les tests. */
    public MedicalProcessorImpl(SubscriptionService subscriptionService) {
        this(subscriptionService, null);
    }

    /** Constructeur complet avec historique — utilisé par l'app réelle. */
    public MedicalProcessorImpl(SubscriptionService subscriptionService,
            AnalysisHistoryRepository historyRepo) {
        this.analysisEngine = new AnalysisEngine();
        this.subscriptionService = subscriptionService;
        this.historyRepo = historyRepo;
        this.exportStrategies = new HashMap<>();
        exportStrategies.put("CSV", new CsvExportStrategy());
        exportStrategies.put("PDF", new PdfExportStrategy());
        exportStrategies.put("HL7", new Hl7ExportStrategy());
        exportStrategies.put("FHIR", new FhirExportStrategy());
    }

    @Override
    public AnalysisResult analyze(String patientId, String subscriptionId) {
        return analyzeType(patientId, "DIABETES", subscriptionId);
    }

    @Override
    public AnalysisResult analyzeType(String patientId, String analysisType, String subscriptionId) {
        String feature = "ANALYSIS_" + analysisType;
        if (!subscriptionService.canAccess(subscriptionId, feature)) {
            String msg = buildAccessDeniedMessage(analysisType);
            logDenied(subscriptionId, feature, msg);
            throw new IllegalStateException("Accès refusé : " + msg);
        }
        subscriptionService.recordUsage(subscriptionId);
        AnalysisResult result = switch (analysisType) {
            case "DIABETES" -> analysisEngine.analyzeDiabetes(patientId);
            case "CARDIO" -> analysisEngine.analyzeCardio(patientId);
            case "EPIDEMIO_BASIC" -> analysisEngine.analyzeEpidemiologyBasic(patientId);
            case "EPIDEMIO_ADVANCED" -> analysisEngine.analyzeEpidemiologyAdvanced(patientId);
            default -> throw new IllegalArgumentException("Type d'analyse inconnu : " + analysisType);
        };
        if (historyRepo != null) {
            historyRepo.save(new AnalysisHistoryEntry(
                subscriptionId, patientId, analysisType,
                result.getRiskScore(), result.getSummary(), LocalDateTime.now()));
        }
        return result;
    }

    @Override
    public List<AnalysisResult> analyzeBatch(List<String> patientIds, String subscriptionId) {
        if (!subscriptionService.canAccess(subscriptionId, "BATCH")) {
            logDenied(subscriptionId, "BATCH", "traitement batch réservé au niveau Premium");
            throw new IllegalStateException("Accès refusé : traitement batch réservé au niveau Premium.");
        }
        List<AnalysisResult> results = new ArrayList<>();
        for (String patientId : patientIds) {
            subscriptionService.recordUsage(subscriptionId);
            AnalysisResult result = analysisEngine.analyzeDiabetes(patientId);
            results.add(result);
            if (historyRepo != null) {
                historyRepo.save(new AnalysisHistoryEntry(
                    subscriptionId, patientId, "DIABETES",
                    result.getRiskScore(), result.getSummary(), LocalDateTime.now()));
            }
        }
        return results;
    }

    @Override
    public String export(AnalysisResult result, String format, String subscriptionId) {
        if ((format.equals("HL7") || format.equals("FHIR"))
                && !subscriptionService.canAccess(subscriptionId, "EXPORT_HL7_FHIR")) {
            logDenied(subscriptionId, "EXPORT_" + format, "format " + format + " réservé Premium");
            throw new IllegalStateException(
                "Accès refusé : format " + format + " réservé au niveau Premium.");
        }
        if (format.equals("PDF")
                && !subscriptionService.canAccess(subscriptionId, "EXPORT_PDF")) {
            logDenied(subscriptionId, "EXPORT_PDF", "export PDF non disponible en Trial");
            throw new IllegalStateException("Accès refusé : export PDF non disponible en Trial.");
        }
        ExportStrategy strategy = exportStrategies.get(format.toUpperCase());
        if (strategy == null) {
            throw new IllegalArgumentException("Format inconnu : " + format);
        }
        return strategy.export(result);
    }

    private String buildAccessDeniedMessage(String analysisType) {
        return switch (analysisType) {
            case "CARDIO" -> "Analyse cardiovasculaire réservée aux niveaux Standard et Premium.";
            case "EPIDEMIO_BASIC" -> "Analyse épidémiologique réservée aux niveaux Standard et Premium.";
            case "EPIDEMIO_ADVANCED" -> "Analyse épidémiologique avancée réservée au niveau Premium.";
            default -> "Quota atteint ou abonnement invalide.";
        };
    }

    private void logDenied(String subscriptionId, String feature, String reason) {
        try {
            AccessLogger.getInstance().logUnauthorizedAccess(subscriptionId, feature, reason);
        } catch (Exception e) {
            // Ne jamais faire planter l'analyse à cause du log
        }
    }
}
