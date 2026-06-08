package com.mediflow.subscription.model;

import com.mediflow.subscription.SubscriptionLevel;
import java.time.LocalDate;

/** Abonnement Standard - accès étendu. */
public class StandardSubscription extends AbstractSubscription {

    /** Constructeur Standard. */
    public StandardSubscription(String id, String tenantId) {
        super(id, tenantId, SubscriptionLevel.STANDARD, LocalDate.now().plusYears(1));
    }
}
