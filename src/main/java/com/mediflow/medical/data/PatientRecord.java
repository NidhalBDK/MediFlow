package com.mediflow.medical.data;

/** Represente un enregistrement patient du dataset Diabetes. */
public class PatientRecord {

    private final String patientId;
    private final int pregnancies;
    private final double glucose;
    private final double bloodPressure;
    private final double bmi;
    private final int age;
    private final int outcome;

    /** Constructeur complet. */
    public PatientRecord(String patientId, int pregnancies, double glucose,
            double bloodPressure, double bmi, int age, int outcome) {
        this.patientId = patientId;
        this.pregnancies = pregnancies;
        this.glucose = glucose;
        this.bloodPressure = bloodPressure;
        this.bmi = bmi;
        this.age = age;
        this.outcome = outcome;
    }

    /** Retourne l'id du patient. */
    public String getPatientId() { return patientId; }

    /** Retourne le taux de glucose. */
    public double getGlucose() { return glucose; }

    /** Retourne l'IMC. */
    public double getBmi() { return bmi; }

    /** Retourne l'age. */
    public int getAge() { return age; }

    /** Retourne le resultat diabete (0 ou 1). */
    public int getOutcome() { return outcome; }
}