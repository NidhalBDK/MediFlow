package com.mediflow.client.controller;

import com.mediflow.subscription.SubscriptionLevel;
import com.mediflow.subscription.service.SubscriptionService;

/** Gere la connexion et la creation d'abonnement. */
public class LoginController {

    private final SubscriptionService subscriptionService;

    /** Initialise le controller. */
    public LoginController() {
        this.subscriptionService = new SubscriptionService();
    }

    /** Connecte un utilisateur et retourne son id d'abonnement. */
    public String login(String userId, String level) {
        SubscriptionLevel subLevel = SubscriptionLevel.valueOf(level);
        return subscriptionService.createSubscription(subLevel, userId).getId();
    }

    /** Retourne le service d'abonnement. */
    public SubscriptionService getSubscriptionService() {
        return subscriptionService;
    }
}