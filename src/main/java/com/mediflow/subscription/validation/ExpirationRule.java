package com.mediflow.subscription.validation;

import com.mediflow.subscription.Subscription;
import java.time.LocalDate;

/** Vérifie que l'abonnement n'est pas expiré. */
public class ExpirationRule implements ValidationRule {

    @Override
    public boolean validate(Subscription subscription) {
        return LocalDate.now().isBefore(subscription.getExpirationDate());
    }

    @Override
    public String getErrorMessage() {
        return "Abonnement expiré.";
    }
}
