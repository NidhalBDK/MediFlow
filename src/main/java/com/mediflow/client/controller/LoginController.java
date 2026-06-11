package com.mediflow.client.controller;

import com.mediflow.subscription.SubscriptionLevel;
import com.mediflow.subscription.service.SubscriptionService;

/**
 * Gère l'authentification et la création d'abonnements.
 */
public class LoginController {

    private final SubscriptionService subscriptionService;

    /**
     * Initialise le contrôleur via l'injection de dépendance.
     *
     * @param subscriptionService Le service d'abonnement à utiliser.
     */
    public LoginController(SubscriptionService subscriptionService) {
        this.subscriptionService = subscriptionService;
    }

    /**
     * Connecte un utilisateur et retourne son ID d'abonnement.
     *
     * @param userId L'identifiant du patient/utilisateur.
     * @param level Le niveau d'abonnement souhaité (ex: "BASIC", "PREMIUM").
     * @return L'ID de l'abonnement généré, ou un message d'erreur si le niveau est invalide.
     */
    public String login(String userId, String level) {
        try {
            // Sécurisation de la casse pour la conversion en Enum
            SubscriptionLevel subLevel = SubscriptionLevel.valueOf(level.toUpperCase());
            return subscriptionService.createSubscription(subLevel, userId).getId();
        } catch (IllegalArgumentException e) {
            return "ERREUR: Niveau d'abonnement invalide (" + level + ").";
        }
    }
}