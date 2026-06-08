package com.mediflow.subscription.model;

import com.mediflow.subscription.SubscriptionLevel;
import java.time.LocalDate;

/** Abonnement Premium - accès complet. */
public class PremiumSubscription extends AbstractSubscription {

    /** Constructeur Premium. */
    public PremiumSubscription(String id, String tenantId) {
        super(id, tenantId, SubscriptionLevel.PREMIUM, LocalDate.now().plusYears(10));
    }
}
