package com.mediflow.subscription.validation;

import com.mediflow.subscription.Subscription;

/** Vérifie que l'abonnement est actif. */
public class ActiveStatusRule implements ValidationRule {

    @Override
    public boolean validate(Subscription subscription) {
        return subscription.isActive();
    }

    @Override
    public String getErrorMessage() {
        return "Abonnement inactif ou suspendu.";
    }
}
