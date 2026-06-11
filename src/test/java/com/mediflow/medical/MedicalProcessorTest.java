package com.mediflow.medical;

import com.mediflow.medical.analysis.AnalysisResult;
import com.mediflow.medical.engine.MedicalProcessorImpl;
import com.mediflow.subscription.SubscriptionLevel;
import com.mediflow.subscription.service.SubscriptionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Tests unitaires du moteur medical. */
class MedicalProcessorTest {

    private static final int BATCH_SIZE = 3;
    private static final double RISK_SCORE = 5.0;
    private static final double MIN_RISK = 0;
    private static final double MAX_RISK = 10;

    private MedicalProcessorImpl processor;
    private SubscriptionService subscriptionService;

    @BeforeEach
    void setUp() {
        subscriptionService = new SubscriptionService();
        processor = new MedicalProcessorImpl(subscriptionService);
    }

    @Test
    void testAnalyseAvecAbonnementValide() {
        var sub = subscriptionService.createSubscription(
                SubscriptionLevel.STANDARD, "tenant-1");
        AnalysisResult result = processor.analyze("patient-001", sub.getId());
        assertNotNull(result);
        assertEquals("patient-001", result.getPatientId());
        assertTrue(result.getRiskScore() >= MIN_RISK
                && result.getRiskScore() <= MAX_RISK);
    }

    @Test
    void testExportCsv() {
        var sub = subscriptionService.createSubscription(
                SubscriptionLevel.STANDARD, "tenant-2");
        AnalysisResult result = processor.analyze("patient-001", sub.getId());
        String csv = processor.export(result, "CSV", sub.getId());
        assertNotNull(csv);
        assertTrue(csv.contains("patientId"));
    }

    @Test
    void testExportPdfRefuseTrial() {
        var sub = subscriptionService.createSubscription(
                SubscriptionLevel.TRIAL, "tenant-3");
        AnalysisResult result = new AnalysisResult(
                "patient-001", "CARDIO", "test", RISK_SCORE);
        assertThrows(IllegalStateException.class, () ->
                processor.export(result, "PDF", sub.getId()));
    }

    @Test
    void testExportHl7AutorisePremium() {
        var sub = subscriptionService.createSubscription(
                SubscriptionLevel.PREMIUM, "tenant-4");
        AnalysisResult result = processor.analyze("patient-001", sub.getId());
        String hl7 = processor.export(result, "HL7", sub.getId());
        assertNotNull(hl7);
        assertTrue(hl7.contains("MSH"));
    }

    @Test
    void testBatchRefuseTrial() {
        var sub = subscriptionService.createSubscription(
                SubscriptionLevel.TRIAL, "tenant-5");
        assertThrows(IllegalStateException.class, () ->
                processor.analyzeBatch(
                        java.util.List.of("p1", "p2"), sub.getId()));
    }

    @Test
    void testBatchAutorisePremium() {
        var sub = subscriptionService.createSubscription(
                SubscriptionLevel.PREMIUM, "tenant-6");
        var results = processor.analyzeBatch(
                java.util.List.of("p1", "p2", "p3"), sub.getId());
        assertEquals(BATCH_SIZE, results.size());
    }
}