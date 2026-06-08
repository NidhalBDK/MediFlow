package com.mediflow.subscription.validation;

import com.mediflow.subscription.Subscription;
import com.mediflow.subscription.SubscriptionLevel;
import com.mediflow.subscription.model.TrialSubscription;
import java.util.ArrayList;
import java.util.List;

/** Valide un abonnement en appliquant toutes les règles. */
public class SubscriptionValidator {

    private final List<ValidationRule> rules;

    /** Initialise le validateur avec les règles de base. */
    public SubscriptionValidator() {
        this.rules = new ArrayList<>();
        this.rules.add(new ExpirationRule());
        this.rules.add(new ActiveStatusRule());
    }

    /** Valide l'abonnement et retourne les erreurs éventuelles. */
    public List<String> validate(Subscription subscription) {
        List<String> errors = new ArrayList<>();
        for (ValidationRule rule : rules) {
            if (!rule.validate(subscription)) {
                errors.add(rule.getErrorMessage());
            }
        }
        return errors;
    }

    /** Vérifie si une fonctionnalité est accessible selon le niveau. */
    public boolean canAccess(Subscription subscription, String feature) {
        if (!validate(subscription).isEmpty()) {
            return false;
        }
        return switch (feature) {
            case "BATCH", "EPIDEMIO_ADVANCED" ->
                subscription.getLevel() == SubscriptionLevel.PREMIUM;
            case "EPIDEMIO_BASIC" ->
                subscription.getLevel() != SubscriptionLevel.TRIAL;
            case "EXPORT_HL7_FHIR" ->
                subscription.getLevel() == SubscriptionLevel.PREMIUM;
            case "EXPORT_PDF" ->
                subscription.getLevel() != SubscriptionLevel.TRIAL;
            case "ANALYSIS" -> {
                if (subscription.getLevel() == SubscriptionLevel.TRIAL) {
                    yield !(subscription instanceof TrialSubscription trial)
                        || !trial.isQuotaReached();
                }
                yield true;
            }
            default -> true;
        };
    }
}
