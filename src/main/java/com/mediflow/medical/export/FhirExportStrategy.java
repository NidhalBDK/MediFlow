package com.mediflow.medical.export;

import com.mediflow.medical.analysis.AnalysisResult;

/** Export au format FHIR (Premium uniquement). */
public class FhirExportStrategy implements ExportStrategy {

    @Override
    public String export(AnalysisResult result) {
        return String.format("{\"resourceType\":\"Observation\",\"subject\":\"%s\","
            + "\"code\":\"%s\",\"valueQuantity\":%.2f,\"note\":\"%s\"}",
            result.getPatientId(), result.getAnalysisType(),
            result.getRiskScore(), result.getSummary());
    }

    @Override
    public String getFormat() { return "FHIR"; }
}