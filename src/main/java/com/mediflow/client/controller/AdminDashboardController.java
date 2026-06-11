package com.mediflow.client.controller;

import com.mediflow.subscription.Subscription;
import com.mediflow.subscription.SubscriptionLevel;
import com.mediflow.subscription.service.SubscriptionService;
import java.util.List;

/** Opérations admin sur les abonnements. Command pattern appliqué aux actions admin. */
public class AdminDashboardController {

    private final SubscriptionService subscriptionService;
    private final LoginController loginController;

    /** Constructeur avec accès complet au service et au login controller. */
    public AdminDashboardController(SubscriptionService subscriptionService,
            LoginController loginController) {
        this.subscriptionService = subscriptionService;
        this.loginController = loginController;
    }

    /** Retourne tous les abonnements pour le tableau admin. */
    public List<Subscription> getAllSubscriptions() {
        return subscriptionService.getAllSubscriptions();
    }

    /** Modifie le niveau d'un abonnement. */
    public void upgradeLevel(String subscriptionId, SubscriptionLevel newLevel) {
        subscriptionService.upgradeLevel(subscriptionId, newLevel);
    }

    /** Révoque définitivement un abonnement. */
    public void revoke(String subscriptionId) {
        subscriptionService.revokeSubscription(subscriptionId);
    }

    /** Suspend un abonnement (réversible). */
    public void suspend(String subscriptionId) {
        subscriptionService.suspendSubscription(subscriptionId);
    }

    /** Réactive un abonnement suspendu. */
    public void reactivate(String subscriptionId) {
        subscriptionService.reactivateSubscription(subscriptionId);
    }

    /**
     * Révoque l'ancienne clé et en génère une nouvelle.
     * Retourne la nouvelle clé en clair — à transmettre au tenant.
     *
     * @param subscriptionId id de l'abonnement
     * @return nouvelle clé en clair
     */
    public String regenerateKey(String subscriptionId) {
        return loginController.regenerateKey(subscriptionId);
    }
}
