package com.mediflow.subscription.service;

import com.mediflow.subscription.Subscription;
import com.mediflow.subscription.SubscriptionLevel;
import com.mediflow.subscription.SubscriptionStatus;
import com.mediflow.subscription.repository.SubscriptionRepository;
import com.mediflow.subscription.validation.SubscriptionValidator;
import java.sql.Connection;
import java.util.List;
import java.util.Optional;

/** Orchestre toutes les opérations sur les abonnements. */
public class SubscriptionService {

    private final SubscriptionRepository repository;
    private final SubscriptionFactory factory;
    private final SubscriptionValidator validator;

    /** Mode in-memory — pour les tests. */
    public SubscriptionService() {
        this.repository = new SubscriptionRepository();
        this.factory = new SubscriptionFactory();
        this.validator = new SubscriptionValidator();
    }

    /** Mode SQLite — pour l'application réelle. */
    public SubscriptionService(Connection dbConn) {
        this.repository = new SubscriptionRepository(dbConn);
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

    /** Retourne le premier abonnement actif d'un tenant (pour reconnexion). */
    public Optional<Subscription> findActiveForTenant(String tenantId) {
        return repository.findByTenant(tenantId).stream()
            .filter(Subscription::isActive)
            .findFirst();
    }

    /** Retourne tous les abonnements (admin). */
    public List<Subscription> getAllSubscriptions() {
        return repository.findAll();
    }

    /** Incrémente l'utilisation et persiste le changement. */
    public void recordUsage(String subscriptionId) {
        Optional<Subscription> sub = repository.findById(subscriptionId);
        if (sub.isPresent()) {
            sub.get().incrementUsage();
            repository.save(sub.get());
        }
    }

    /** Révoque un abonnement de façon permanente. */
    public void revokeSubscription(String subscriptionId) {
        repository.updateStatus(subscriptionId, SubscriptionStatus.REVOKED);
    }

    /** Suspend un abonnement (peut être réactivé). */
    public void suspendSubscription(String subscriptionId) {
        repository.updateStatus(subscriptionId, SubscriptionStatus.SUSPENDED);
    }

    /** Réactive un abonnement suspendu. */
    public void reactivateSubscription(String subscriptionId) {
        repository.updateStatus(subscriptionId, SubscriptionStatus.ACTIVE);
    }

    /** Modifie le niveau d'abonnement (admin). */
    public void upgradeLevel(String subscriptionId, SubscriptionLevel newLevel) {
        repository.updateLevel(subscriptionId, newLevel);
    }

    /**
     * Retourne la fenêtre d'historique autorisée en jours pour un abonnement.
     * -1 = illimité (Premium). Par défaut 7 jours si l'abonnement est introuvable.
     */
    public int getHistoryWindowDays(String subscriptionId) {
        return repository.findById(subscriptionId)
            .map(Subscription::getHistoryWindowDays)
            .orElse(7);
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
