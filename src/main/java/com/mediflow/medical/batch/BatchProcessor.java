package com.mediflow.medical.batch;

import com.mediflow.medical.analysis.AnalysisResult;
import com.mediflow.medical.engine.MedicalProcessor;
import java.util.List;

/** Gere le traitement par lots de dossiers patients. */
public class BatchProcessor {

    private final MedicalProcessor processor;

    /** Initialise le batch processor. */
    public BatchProcessor(MedicalProcessor processor) {
        this.processor = processor;
    }

    /** Lance un traitement batch sur une liste de patients. */
    public List<AnalysisResult> process(List<String> patientIds, String subscriptionId) {
        return processor.analyzeBatch(patientIds, subscriptionId);
    }
}