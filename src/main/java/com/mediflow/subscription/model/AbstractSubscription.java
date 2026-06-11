package com.mediflow.subscription.model;

import com.mediflow.subscription.Subscription;
import com.mediflow.subscription.SubscriptionLevel;
import java.time.LocalDate;

/** Base commune à tous les abonnements. */
public abstract class AbstractSubscription implements Subscription {

    private final String id;
    private final String tenantId;
    private final SubscriptionLevel level;
    private final LocalDate expirationDate;
    private boolean active;
    private int usageCount;

    /** Constructeur de base. */
    public AbstractSubscription(String id, String tenantId,
            SubscriptionLevel level, LocalDate expirationDate) {
        this.id = id;
        this.tenantId = tenantId;
        this.level = level;
        this.expirationDate = expirationDate;
        this.active = true;
        this.usageCount = 0;
    }

    @Override
    public String getId() { return id; }

    @Override
    public SubscriptionLevel getLevel() { return level; }

    @Override
    public LocalDate getExpirationDate() { return expirationDate; }

    @Override
    public String getTenantId() { return tenantId; }

    @Override
    public boolean isActive() {
        return active && LocalDate.now().isBefore(expirationDate);
    }

    @Override
    public int getUsageCount() { return usageCount; }

    @Override
    public void incrementUsage() { this.usageCount++; }

    /** Désactive l'abonnement. */
    public void deactivate() { this.active = false; }
}
