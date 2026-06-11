package com.mediflow.client.controller;

/** Résultat d'un loginOrCreate : contient l'id d'abonnement et la clé si c'est un premier accès. */
public class LoginResult {

    private final String subscriptionId;
    // null si ce n'est pas la première connexion
    private final String clearKey;
    private final boolean firstLogin;

    /** Constructeur complet. */
    public LoginResult(String subscriptionId, String clearKey, boolean firstLogin) {
        this.subscriptionId = subscriptionId;
        this.clearKey = clearKey;
        this.firstLogin = firstLogin;
    }

    /** Retourne l'id de l'abonnement. */
    public String getSubscriptionId() { return subscriptionId; }

    /** Retourne la clé en clair (uniquement au premier accès, null sinon). */
    public String getClearKey() { return clearKey; }

    /** Retourne true si c'est la première connexion de ce tenant. */
    public boolean isFirstLogin() { return firstLogin; }
}
