package com.mediflow.subscription.validation;

import com.mediflow.subscription.Subscription;

/** Contrat pour toutes les règles de validation. Strategy pattern. */
public interface ValidationRule {

    /** Retourne true si l'abonnement respecte la règle. */
    boolean validate(Subscription subscription);

    /** Message d'erreur si la règle échoue. */
    String getErrorMessage();
}
