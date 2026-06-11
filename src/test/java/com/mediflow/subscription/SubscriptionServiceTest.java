package com.mediflow.subscription;

import com.mediflow.subscription.service.SubscriptionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Tests unitaires du service d'abonnement. */
class SubscriptionServiceTest {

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
        assertEquals(2, sub.getUsageCount());
    }

    @Test
    void testAbonnementIntrouvable() {
        assertFalse(service.canAccess("id-inexistant", "ANALYSIS"));
    }

    @Test
    void testGetByTenant() {
        service.createSubscription(SubscriptionLevel.STANDARD, "tenant-5");
        service.createSubscription(SubscriptionLevel.PREMIUM, "tenant-5");
        assertEquals(2, service.getByTenant("tenant-5").size());
    }
}