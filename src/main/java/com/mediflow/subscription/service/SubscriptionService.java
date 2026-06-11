package com.mediflow.subscription.service;

import com.mediflow.subscription.Subscription;
import com.mediflow.subscription.SubscriptionLevel;
import com.mediflow.subscription.repository.SubscriptionRepository;
import com.mediflow.subscription.validation.SubscriptionValidator;
import java.util.List;
import java.util.Optional;

/** Orchestre toutes les opérations sur les abonnements. */
public class SubscriptionService {

    private final SubscriptionRepository repository;
    private final SubscriptionFactory factory;
    private final SubscriptionValidator validator;

    /** Initialise le service avec ses dépendances. */
    public SubscriptionService() {
        this.repository = new SubscriptionRepository();
        this.factory = new SubscriptionFactory();
        this.validator = new SubscriptionValidator();
    }

    /** Crée et sauvegarde un nouvel abonnement. */
    public Subscription createSubscription(SubscriptionLevel level, String tenantId) {
        Subscription subscription = factory.create(level, tenantId);
        repository.save(subscription);
        return subscription;
    }

    /** Vérifie si un abonnement peut accéder à une fonctionnalité. */
    public boolean canAccess(String subscriptionId, String feature) {
        Optional<Subscription> sub = repository.findById(subscriptionId);
        if (sub.isEmpty()) {
            return false;
        }
        return validator.canAccess(sub.get(), feature);
    }

    /** Retourne un abonnement par son id. */
    public Optional<Subscription> getSubscription(String id) {
        return repository.findById(id);
    }

    /** Retourne tous les abonnements d'un tenant. */
    public List<Subscription> getByTenant(String tenantId) {
        return repository.findByTenant(tenantId);
    }

    /** Incrémente l'utilisation d'un abonnement. */
    public void recordUsage(String subscriptionId) {
        repository.findById(subscriptionId).ifPresent(Subscription::incrementUsage);
    }

    /** Valide un abonnement et retourne les erreurs. */
    public List<String> validate(String subscriptionId) {
        Optional<Subscription> sub = repository.findById(subscriptionId);
        if (sub.isEmpty()) {
            return List.of("Abonnement introuvable.");
        }
        return validator.validate(sub.get());
    }
}
