package com.mediflow.medical.engine;

import com.mediflow.medical.analysis.AnalysisEngine;
import com.mediflow.medical.analysis.AnalysisResult;
import com.mediflow.medical.export.CsvExportStrategy;
import com.mediflow.medical.export.ExportStrategy;
import com.mediflow.medical.export.FhirExportStrategy;
import com.mediflow.medical.export.Hl7ExportStrategy;
import com.mediflow.medical.export.PdfExportStrategy;
import com.mediflow.subscription.service.SubscriptionService;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Implementation du moteur medical. Facade pattern. */
public class MedicalProcessorImpl implements MedicalProcessor {

    private final AnalysisEngine analysisEngine;
    private final SubscriptionService subscriptionService;
    private final Map<String, ExportStrategy> exportStrategies;

    /** Initialise le moteur avec ses dependances. */
    public MedicalProcessorImpl(SubscriptionService subscriptionService) {
        this.analysisEngine = new AnalysisEngine();
        this.subscriptionService = subscriptionService;
        this.exportStrategies = new HashMap<>();
        exportStrategies.put("CSV", new CsvExportStrategy());
        exportStrategies.put("PDF", new PdfExportStrategy());
        exportStrategies.put("HL7", new Hl7ExportStrategy());
        exportStrategies.put("FHIR", new FhirExportStrategy());
    }

    @Override
    public AnalysisResult analyze(String patientId, String subscriptionId) {
        if (!subscriptionService.canAccess(subscriptionId, "ANALYSIS")) {
            throw new IllegalStateException("Acces refuse : quota atteint ou abonnement invalide.");
        }
        subscriptionService.recordUsage(subscriptionId);
        return analysisEngine.analyze(patientId, "CARDIO");
    }

    @Override
    public List<AnalysisResult> analyzeBatch(List<String> patientIds, String subscriptionId) {
        if (!subscriptionService.canAccess(subscriptionId, "BATCH")) {
            throw new IllegalStateException("Acces refuse : traitement batch reserve au niveau Premium.");
        }
        List<AnalysisResult> results = new ArrayList<>();
        for (String patientId : patientIds) {
            subscriptionService.recordUsage(subscriptionId);
            results.add(analysisEngine.analyze(patientId, "CARDIO"));
        }
        return results;
    }

    @Override
    public String export(AnalysisResult result, String format, String subscriptionId) {
        if ((format.equals("HL7") || format.equals("FHIR"))
                && !subscriptionService.canAccess(subscriptionId, "EXPORT_HL7_FHIR")) {
            throw new IllegalStateException("Acces refuse : format " + format + " reserve au niveau Premium.");
        }
        if (format.equals("PDF")
                && !subscriptionService.canAccess(subscriptionId, "EXPORT_PDF")) {
            throw new IllegalStateException("Acces refuse : format PDF non disponible en Trial.");
        }
        ExportStrategy strategy = exportStrategies.get(format.toUpperCase());
        if (strategy == null) {
            throw new IllegalArgumentException("Format inconnu : " + format);
        }
        return strategy.export(result);
    }
}