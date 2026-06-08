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

    /** Retourne si l'abonnement est actif. */
    boolean isActive();

    /** Retourne le nombre d'analyses utilisÃ©es. */
    int getUsageCount();

    /** IncrÃ©mente le compteur d'utilisation. */
    void incrementUsage();
}