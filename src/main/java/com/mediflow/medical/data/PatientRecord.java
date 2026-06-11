package com.mediflow.medical.data;

/** Represente un enregistrement patient du dataset Pima Indians Diabetes. */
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

    /** Retourne le nombre de grossesses. */
    public int getPregnancies() { return pregnancies; }

    /** Retourne le taux de glucose (mg/dL). */
    public double getGlucose() { return glucose; }

    /** Retourne la tension artérielle diastolique (mmHg). */
    public double getBloodPressure() { return bloodPressure; }

    /** Retourne l'IMC. */
    public double getBmi() { return bmi; }

    /** Retourne l'age. */
    public int getAge() { return age; }

    /** Retourne le diagnostic diabète (0 = négatif, 1 = positif). */
    public int getOutcome() { return outcome; }
}
