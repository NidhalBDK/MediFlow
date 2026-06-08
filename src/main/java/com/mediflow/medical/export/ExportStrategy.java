package com.mediflow.medical.export;

import com.mediflow.medical.analysis.AnalysisResult;

/** Contrat pour tous les formats d'export. Strategy pattern. */
public interface ExportStrategy {

    /** Exporte le resultat dans le format cible. */
    String export(AnalysisResult result);

    /** Retourne le nom du format. */
    String getFormat();
}