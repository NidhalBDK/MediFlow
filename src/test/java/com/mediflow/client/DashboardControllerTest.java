package com.mediflow.client;

import com.mediflow.client.controller.DashboardController;
import com.mediflow.subscription.SubscriptionLevel;
import com.mediflow.subscription.service.SubscriptionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
/** Tests unitaires du controller dashboard. */
class DashboardControllerTest {

    private DashboardController controller;
    private SubscriptionService subscriptionService;

    @BeforeEach
    void setUp() {
        subscriptionService = new SubscriptionService();
        controller = new DashboardController(subscriptionService);
    }

    @Test
    void testAnalysePatientStandard() {
        var sub = subscriptionService.createSubscription(SubscriptionLevel.STANDARD, "tenant-1");
        String result = controller.analyzePatient("patient-001", sub.getId());
        assertNotNull(result);
        assertFalse(result.startsWith("ERREUR"));
    }

    @Test
    void testBatchRefuseTrial() {
        var sub = subscriptionService.createSubscription(SubscriptionLevel.TRIAL, "tenant-2");
        String result = controller.runBatch(sub.getId());
        assertTrue(result.startsWith("ERREUR"));
    }

    @Test
    void testExportSansAnalyse() {
        var sub = subscriptionService.createSubscription(SubscriptionLevel.STANDARD, "tenant-3");
        String result = controller.exportLast("CSV", sub.getId());
        assertTrue(result.startsWith("ERREUR"));
    }

    @Test
    void testBatchAutorisePremium() {
        var sub = subscriptionService.createSubscription(SubscriptionLevel.PREMIUM, "tenant-4");
        String result = controller.runBatch(sub.getId());
        assertFalse(result.startsWith("ERREUR"));
    }

    @Test
    void testAnalyseCardioRefuseTrial() {
        var sub = subscriptionService.createSubscription(SubscriptionLevel.TRIAL, "tenant-5");
        String result = controller.analyzeType("patient-001", "CARDIO", sub.getId());
        assertTrue(result.startsWith("ERREUR"));
    }

    @Test
    void testAnalyseEpidemioBasisRefuseTrial() {
        var sub = subscriptionService.createSubscription(SubscriptionLevel.TRIAL, "tenant-6");
        String result = controller.analyzeType("patient-001", "EPIDEMIO_BASIC", sub.getId());
        assertTrue(result.startsWith("ERREUR"));
    }
}