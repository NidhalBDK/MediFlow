package com.mediflow.medical.export;

import com.mediflow.medical.analysis.AnalysisResult;

/** Export au format CSV. */
public class CsvExportStrategy implements ExportStrategy {

    @Override
    public String export(AnalysisResult result) {
        return String.format("patientId,analysisType,riskScore,summary%n%s,%s,%.2f,%s",
            result.getPatientId(), result.getAnalysisType(),
            result.getRiskScore(), result.getSummary());
    }

    @Override
    public String getFormat() { return "CSV"; }
}