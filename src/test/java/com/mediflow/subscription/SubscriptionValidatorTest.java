package com.mediflow.subscription;

import com.mediflow.subscription.model.PremiumSubscription;
import com.mediflow.subscription.model.TrialSubscription;
import com.mediflow.subscription.model.StandardSubscription;
import com.mediflow.subscription.validation.SubscriptionValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

/** Tests unitaires du validateur d'abonnement. */
class SubscriptionValidatorTest {

    private SubscriptionValidator validator;

    @BeforeEach
    void setUp() {
        validator = new SubscriptionValidator();
    }

    @Test
    void testAbonnementActifValide() {
        var sub = new PremiumSubscription("id-1", "tenant-1");
        assertTrue(validator.validate(sub).isEmpty());
    }

    @Test
    void testTrialNePeutPasBatch() {
        var sub = new TrialSubscription("id-2", "tenant-2");
        assertFalse(validator.canAccess(sub, "BATCH"));
    }

    @Test
    void testTrialNePeutPasExporterPdf() {
        var sub = new TrialSubscription("id-3", "tenant-3");
        assertFalse(validator.canAccess(sub, "EXPORT_PDF"));
    }

    @Test
    void testStandardPeutExporterPdf() {
        var sub = new StandardSubscription("id-4", "tenant-4");
        assertTrue(validator.canAccess(sub, "EXPORT_PDF"));
    }

    @Test
    void testPremiumPeutExporterHl7() {
        var sub = new PremiumSubscription("id-5", "tenant-5");
        assertTrue(validator.canAccess(sub, "EXPORT_HL7_FHIR"));
    }

    @Test
    void testPremiumPeutBatch() {
        var sub = new PremiumSubscription("id-6", "tenant-6");
        assertTrue(validator.canAccess(sub, "BATCH"));
    }

    @Test
    void testFenetreHistoriqueTrialSeptJours() {
        var sub = new TrialSubscription("id-7", "tenant-7");
        assertEquals(7, sub.getHistoryWindowDays());
    }

    @Test
    void testFenetreHistoriqueStandardUnAn() {
        var sub = new StandardSubscription("id-8", "tenant-8");
        assertEquals(365, sub.getHistoryWindowDays());
    }

    @Test
    void testFenetreHistoriquePremiumIllimitee() {
        var sub = new PremiumSubscription("id-9", "tenant-9");
        assertEquals(-1, sub.getHistoryWindowDays());
    }
}