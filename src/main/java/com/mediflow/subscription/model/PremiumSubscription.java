package com.mediflow.subscription.model;

import com.mediflow.subscription.SubscriptionLevel;
import com.mediflow.subscription.SubscriptionStatus;
import java.time.LocalDate;

/** Abonnement Premium - accès complet. */
public class PremiumSubscription extends AbstractSubscription {

    /** Constructeur Premium standard (10 ans). */
    public PremiumSubscription(String id, String tenantId) {
        super(id, tenantId, SubscriptionLevel.PREMIUM, LocalDate.now().plusYears(10));
    }

    /** Constructeur pour reconstruction depuis la BDD. */
    public PremiumSubscription(String id, String tenantId, LocalDate expirationDate,
            SubscriptionStatus status, int usageCount) {
        super(id, tenantId, SubscriptionLevel.PREMIUM, expirationDate, status, usageCount);
    }

    @Override
    public int getHistoryWindowDays() { return -1; }
}
