package com.mediflow.medical.export;

import com.mediflow.medical.analysis.AnalysisResult;

/** Export au format HL7 (Premium uniquement). */
public class Hl7ExportStrategy implements ExportStrategy {

    @Override
    public String export(AnalysisResult result) {
        return String.format("MSH|^~\\&|MEDIFLOW|||%s||ORU^R01|||%s|%s|%.2f",
            result.getDate(), result.getPatientId(),
            result.getAnalysisType(), result.getRiskScore());
    }

    @Override
    public String getFormat() { return "HL7"; }
}