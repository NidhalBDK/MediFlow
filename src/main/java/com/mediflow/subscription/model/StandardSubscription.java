package com.mediflow.subscription.model;

import com.mediflow.subscription.SubscriptionLevel;
import com.mediflow.subscription.SubscriptionStatus;
import java.time.LocalDate;

/** Abonnement Standard - accès étendu. */
public class StandardSubscription extends AbstractSubscription {

    /** Constructeur Standard standard (1 an). */
    public StandardSubscription(String id, String tenantId) {
        super(id, tenantId, SubscriptionLevel.STANDARD, LocalDate.now().plusYears(1));
    }

    /** Constructeur pour reconstruction depuis la BDD. */
    public StandardSubscription(String id, String tenantId, LocalDate expirationDate,
            SubscriptionStatus status, int usageCount) {
        super(id, tenantId, SubscriptionLevel.STANDARD, expirationDate, status, usageCount);
    }

    @Override
    public int getHistoryWindowDays() { return 365; }
}
