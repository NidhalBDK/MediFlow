package com.mediflow.subscription.repository;

import com.mediflow.subscription.Subscription;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Stocke et récupère les abonnements en mémoire. */
public class SubscriptionRepository {

    private final Map<String, Subscription> store = new HashMap<>();

    /** Sauvegarde un abonnement. */
    public void save(Subscription subscription) {
        store.put(subscription.getId(), subscription);
    }

    /** Trouve un abonnement par son id. */
    public Optional<Subscription> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    /** Trouve tous les abonnements d'un tenant. */
    public List<Subscription> findByTenant(String tenantId) {
        List<Subscription> result = new ArrayList<>();
        for (Subscription s : store.values()) {
            if (s.getTenantId().equals(tenantId)) {
                result.add(s);
            }
        }
        return result;
    }

    /** Supprime un abonnement. */
    public void delete(String id) {
        store.remove(id);
    }
}
