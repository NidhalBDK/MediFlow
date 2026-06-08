package com.mediflow.subscription.service;

import com.mediflow.subscription.Subscription;
import com.mediflow.subscription.SubscriptionLevel;
import com.mediflow.subscription.model.PremiumSubscription;
import com.mediflow.subscription.model.StandardSubscription;
import com.mediflow.subscription.model.TrialSubscription;
import java.util.UUID;

/** Crée les abonnements selon le niveau demandé. Factory Method pattern. */
public class SubscriptionFactory {

    /** Crée un abonnement pour un tenant donné. */
    public Subscription create(SubscriptionLevel level, String tenantId) {
        String id = UUID.randomUUID().toString();
        return switch (level) {
            case TRIAL -> new TrialSubscription(id, tenantId);
            case STANDARD -> new StandardSubscription(id, tenantId);
            case PREMIUM -> new PremiumSubscription(id, tenantId);
        };
    }
}
