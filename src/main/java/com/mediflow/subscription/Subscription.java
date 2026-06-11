package com.mediflow.subscription;

import java.time.LocalDate;

/** Contrat commun pour tous les abonnements. */
public interface Subscription {

    /** Retourne l'identifiant unique de l'abonnement. */
    String getId();

    /** Retourne le niveau de l'abonnement. */
    SubscriptionLevel getLevel();

    /** Retourne la date d'expiration. */
    LocalDate getExpirationDate();

    /** Retourne l'identifiant du tenant (organisation). */
    String getTenantId();

    /** Retourne si l'abonnement est actif et non expiré. */
    boolean isActive();

    /** Retourne le statut courant. */
    SubscriptionStatus getStatus();

    /** Retourne le nombre d'analyses utilisées. */
    int getUsageCount();

    /** Incrémente le compteur d'utilisation. */
    void incrementUsage();

    /**
     * Retourne la fenêtre d'accès à l'historique en jours.
     * -1 signifie accès illimité (Premium).
     * Trial = 7, Standard = 365, Premium = -1.
     */
    int getHistoryWindowDays();
}
