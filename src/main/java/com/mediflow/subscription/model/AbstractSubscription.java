package com.mediflow.subscription.model;

import com.mediflow.subscription.Subscription;
import com.mediflow.subscription.SubscriptionLevel;
import com.mediflow.subscription.SubscriptionStatus;
import java.time.LocalDate;

/** Base commune à tous les abonnements. */
public abstract class AbstractSubscription implements Subscription {

    private final String id;
    private final String tenantId;
    private SubscriptionLevel level;
    private final LocalDate expirationDate;
    private SubscriptionStatus status;
    private int usageCount;

    /** Constructeur standard pour une nouvelle souscription. */
    public AbstractSubscription(String id, String tenantId,
            SubscriptionLevel level, LocalDate expirationDate) {
        this(id, tenantId, level, expirationDate, SubscriptionStatus.ACTIVE, 0);
    }

    /** Constructeur complet utilisé pour reconstruction depuis la BDD. */
    public AbstractSubscription(String id, String tenantId, SubscriptionLevel level,
            LocalDate expirationDate, SubscriptionStatus status, int usageCount) {
        this.id = id;
        this.tenantId = tenantId;
        this.level = level;
        this.expirationDate = expirationDate;
        this.status = status;
        this.usageCount = usageCount;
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
        return status == SubscriptionStatus.ACTIVE && LocalDate.now().isBefore(expirationDate);
    }

    @Override
    public SubscriptionStatus getStatus() { return status; }

    @Override
    public int getUsageCount() { return usageCount; }

    @Override
    public void incrementUsage() { this.usageCount++; }

    /** Révoque définitivement l'abonnement. */
    public void deactivate() { this.status = SubscriptionStatus.REVOKED; }

    /** Suspend l'abonnement (réversible via setStatus). */
    public void suspend() { this.status = SubscriptionStatus.SUSPENDED; }

    /** Met à jour le statut (admin seulement). */
    public void setStatus(SubscriptionStatus newStatus) { this.status = newStatus; }

    /** Met à jour le niveau (admin seulement). */
    public void setLevel(SubscriptionLevel newLevel) { this.level = newLevel; }
}
