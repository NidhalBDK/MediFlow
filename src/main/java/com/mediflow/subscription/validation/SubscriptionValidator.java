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

    /** Vérifie si une fonctionnalité est accessible selon le niveau et l'état. */
    public boolean canAccess(Subscription subscription, String feature) {
        if (!validate(subscription).isEmpty()) {
            return false;
        }
        return switch (feature) {
            // Fonctionnalités Premium exclusivement
            case "BATCH", "EXPORT_HL7_FHIR", "ANALYSIS_EPIDEMIO_ADVANCED" ->
                subscription.getLevel() == SubscriptionLevel.PREMIUM;
            // Standard et Premium (pas Trial)
            case "EXPORT_PDF", "ANALYSIS_CARDIO",
                 "EPIDEMIO_BASIC", "ANALYSIS_EPIDEMIO_BASIC" ->
                subscription.getLevel() != SubscriptionLevel.TRIAL;
            // Diabète : tous les niveaux, mais Trial limité à 10 analyses
            case "ANALYSIS", "ANALYSIS_DIABETES" ->
                subscription.getLevel() != SubscriptionLevel.TRIAL
                    || subscription.getUsageCount() < TrialSubscription.MAX_USAGE;
            default -> true;
        };
    }
}
