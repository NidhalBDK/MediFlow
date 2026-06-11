package com.mediflow.subscription.model;

import com.mediflow.subscription.SubscriptionLevel;
import com.mediflow.subscription.SubscriptionStatus;
import java.time.LocalDate;

/** Abonnement Trial - accès limité. */
public class TrialSubscription extends AbstractSubscription {

    /** Quota maximum d'analyses pour le niveau Trial. */
    public static final int MAX_USAGE = 10;

    /** Constructeur Trial standard (7 jours). */
    public TrialSubscription(String id, String tenantId) {
        super(id, tenantId, SubscriptionLevel.TRIAL, LocalDate.now().plusDays(7));
    }

    /** Constructeur pour reconstruction depuis la BDD. */
    public TrialSubscription(String id, String tenantId, LocalDate expirationDate,
            SubscriptionStatus status, int usageCount) {
        super(id, tenantId, SubscriptionLevel.TRIAL, expirationDate, status, usageCount);
    }

    /** Vérifie si le quota Trial est atteint. */
    public boolean isQuotaReached() {
        return getUsageCount() >= MAX_USAGE;
    }

    @Override
    public int getHistoryWindowDays() { return 7; }
}
