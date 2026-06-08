package com.mediflow.medical.engine;

import com.mediflow.medical.analysis.AnalysisResult;
import java.util.List;

/** Interface principale du moteur medical. Facade pattern. */
public interface MedicalProcessor {

    /** Lance une analyse sur un dossier patient. */
    AnalysisResult analyze(String patientId, String subscriptionId);

    /** Lance une analyse par lot. */
    List<AnalysisResult> analyzeBatch(List<String> patientIds, String subscriptionId);

    /** Exporte les resultats dans le format demande. */
    String export(AnalysisResult result, String format, String subscriptionId);
}