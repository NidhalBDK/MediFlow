package com.mediflow.subscription;

import com.mediflow.subscription.service.SubscriptionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;

/** Tests unitaires du service d'abonnement. */
class SubscriptionServiceTest {

    private static final int USAGE_COUNT = 2;
    private static final int TENANT_COUNT = 2;

    private SubscriptionService service;

    @BeforeEach
    void setUp() {
        service = new SubscriptionService();
    }

    @Test
    void testCreerAbonnementTrial() {
        var sub = service.createSubscription(SubscriptionLevel.TRIAL, "tenant-1");
        assertNotNull(sub);
        assertEquals(SubscriptionLevel.TRIAL, sub.getLevel());
        assertTrue(sub.isActive());
    }

    @Test
    void testAccesBatchRefuseTrial() {
        var sub = service.createSubscription(SubscriptionLevel.TRIAL, "tenant-2");
        assertFalse(service.canAccess(sub.getId(), "BATCH"));
    }

    @Test
    void testAccesBatchAutorisePremium() {
        var sub = service.createSubscription(SubscriptionLevel.PREMIUM, "tenant-3");
        assertTrue(service.canAccess(sub.getId(), "BATCH"));
    }

    @Test
    void testIncrementUsage() {
        var sub = service.createSubscription(SubscriptionLevel.STANDARD, "tenant-4");
        service.recordUsage(sub.getId());
        service.recordUsage(sub.getId());
        assertEquals(USAGE_COUNT, sub.getUsageCount());
    }

    @Test
    void testAbonnementIntrouvable() {
        assertFalse(service.canAccess("id-inexistant", "ANALYSIS"));
    }

    @Test
    void testGetByTenant() {
        service.createSubscription(SubscriptionLevel.STANDARD, "tenant-5");
        service.createSubscription(SubscriptionLevel.PREMIUM, "tenant-5");
        assertEquals(TENANT_COUNT, service.getByTenant("tenant-5").size());
    }

    @Test
    void testFenetreHistoriqueParNiveau() {
        var trial    = service.createSubscription(SubscriptionLevel.TRIAL,    "tenant-t1");
        var standard = service.createSubscription(SubscriptionLevel.STANDARD, "tenant-t2");
        var premium  = service.createSubscription(SubscriptionLevel.PREMIUM,  "tenant-t3");
        assertEquals(7,   service.getHistoryWindowDays(trial.getId()));
        assertEquals(365, service.getHistoryWindowDays(standard.getId()));
        assertEquals(-1,  service.getHistoryWindowDays(premium.getId()));
    }
}