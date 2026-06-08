package com.mediflow.subscription.model;

import com.mediflow.subscription.SubscriptionLevel;
import java.time.LocalDate;

/** Abonnement Trial - accès limité. */
public class TrialSubscription extends AbstractSubscription {

    private static final int MAX_USAGE = 10;

    /** Constructeur Trial. */
    public TrialSubscription(String id, String tenantId) {
        super(id, tenantId, SubscriptionLevel.TRIAL, LocalDate.now().plusDays(7));
    }

    /** Vérifie si le quota Trial est atteint. */
    public boolean isQuotaReached() {
        return getUsageCount() >= MAX_USAGE;
    }
}
