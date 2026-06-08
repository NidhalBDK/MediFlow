package com.mediflow.medical.export;

import com.mediflow.medical.analysis.AnalysisResult;

/** Export au format PDF (simulation texte). */
public class PdfExportStrategy implements ExportStrategy {

    @Override
    public String export(AnalysisResult result) {
        return String.format("[PDF] Rapport clinique%nPatient: %s%nAnalyse: %s%nRisque: %.2f%nResume: %s",
            result.getPatientId(), result.getAnalysisType(),
            result.getRiskScore(), result.getSummary());
    }

    @Override
    public String getFormat() { return "PDF"; }
}