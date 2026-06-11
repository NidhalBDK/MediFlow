package com.mediflow.medical.data;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

/** Charge le dataset Diabetes depuis le fichier CSV. */
public class DatasetLoader {

    private static final String FILE = "/diabetes.csv";

    /** Charge tous les enregistrements du dataset. */
    public List<PatientRecord> load() {
        List<PatientRecord> records = new ArrayList<>();
        try (InputStream is = getClass().getResourceAsStream(FILE);
             BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {
            String line;
            boolean first = true;
            int index = 0;
            while ((line = reader.readLine()) != null) {
                if (first) { first = false; continue; }
                String[] parts = line.split(",");
                if (parts.length < 9) { continue; }
                records.add(new PatientRecord(
                    "patient-" + index++,
                    Integer.parseInt(parts[0].trim()),
                    Double.parseDouble(parts[1].trim()),
                    Double.parseDouble(parts[2].trim()),
                    Double.parseDouble(parts[5].trim()),
                    Integer.parseInt(parts[7].trim()),
                    Integer.parseInt(parts[8].trim())
                ));
            }
        } catch (Exception e) {
            System.err.println("Erreur chargement dataset : " + e.getMessage());
        }
        return records;
    }

    /** Retourne un enregistrement par index. */
    public PatientRecord getByIndex(int index) {
        List<PatientRecord> all = load();
        if (index < 0 || index >= all.size()) {
            return null;
        }
        return all.get(index);
    }
}