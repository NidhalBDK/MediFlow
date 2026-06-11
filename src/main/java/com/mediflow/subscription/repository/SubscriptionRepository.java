package com.mediflow.subscription.repository;

import com.mediflow.subscription.Subscription;
import com.mediflow.subscription.SubscriptionLevel;
import com.mediflow.subscription.SubscriptionStatus;
import com.mediflow.subscription.model.AbstractSubscription;
import com.mediflow.subscription.model.PremiumSubscription;
import com.mediflow.subscription.model.StandardSubscription;
import com.mediflow.subscription.model.TrialSubscription;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Stocke et récupère les abonnements.
 * Mode in-memory (tests) ou SQLite (app réelle) selon le constructeur utilisé.
 */
public class SubscriptionRepository {

    // Cache d'identité : garantit qu'on retourne le même objet Java pour un même id
    private final Map<String, Subscription> cache = new HashMap<>();
    // null = mode in-memory pur (tests)
    private final Connection conn;

    /** Mode in-memory sans SQLite — utilisé par les tests. */
    public SubscriptionRepository() {
        this.conn = null;
    }

    /** Mode SQLite avec cache d'identité — utilisé par l'app réelle. */
    public SubscriptionRepository(Connection conn) {
        this.conn = conn;
    }

    /** Sauvegarde ou met à jour un abonnement (cache + SQLite). */
    public void save(Subscription subscription) {
        cache.put(subscription.getId(), subscription);
        if (conn != null) {
            persistToDb(subscription);
        }
    }

    /** Trouve un abonnement par son id (cache en priorité). */
    public Optional<Subscription> findById(String id) {
        if (cache.containsKey(id)) {
            return Optional.of(cache.get(id));
        }
        if (conn != null) {
            return loadFromDb(id);
        }
        return Optional.empty();
    }

    /** Trouve tous les abonnements d'un tenant. */
    public List<Subscription> findByTenant(String tenantId) {
        List<Subscription> result = new ArrayList<>();
        if (conn != null) {
            result.addAll(queryByTenant(tenantId));
        } else {
            for (Subscription s : cache.values()) {
                if (s.getTenantId().equals(tenantId)) {
                    result.add(s);
                }
            }
        }
        return result;
    }

    /** Retourne tous les abonnements connus (admin). */
    public List<Subscription> findAll() {
        if (conn == null) {
            return new ArrayList<>(cache.values());
        }
        return queryAll();
    }

    /** Met à jour le niveau d'un abonnement (admin). */
    public void updateLevel(String id, SubscriptionLevel level) {
        findById(id).ifPresent(sub -> {
            if (sub instanceof AbstractSubscription abs) {
                abs.setLevel(level);
            }
        });
        if (conn != null) {
            runUpdate("UPDATE subscriptions SET level=? WHERE id=?",
                level.name(), id);
        }
    }

    /** Met à jour le statut d'un abonnement (admin). */
    public void updateStatus(String id, SubscriptionStatus status) {
        findById(id).ifPresent(sub -> {
            if (sub instanceof AbstractSubscription abs) {
                abs.setStatus(status);
            }
        });
        if (conn != null) {
            runUpdate("UPDATE subscriptions SET status=? WHERE id=?",
                status.name(), id);
        }
    }

    /** Supprime un abonnement. */
    public void delete(String id) {
        cache.remove(id);
        if (conn != null) {
            runUpdate("DELETE FROM subscriptions WHERE id=?", id);
        }
    }

    private void persistToDb(Subscription s) {
        String sql = "INSERT OR REPLACE INTO subscriptions "
            + "(id, tenant_id, level, status, expiration_date, usage_count, created_at) "
            + "VALUES (?,?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getId());
            ps.setString(2, s.getTenantId());
            ps.setString(3, s.getLevel().name());
            ps.setString(4, s.getStatus().name());
            ps.setString(5, s.getExpirationDate().toString());
            ps.setInt(6, s.getUsageCount());
            ps.setString(7, LocalDateTime.now().toString());
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Subscription persist failed: " + e.getMessage());
        }
    }

    private Optional<Subscription> loadFromDb(String id) {
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM subscriptions WHERE id=?")) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Subscription sub = buildSubscription(rs);
                    cache.put(sub.getId(), sub);
                    return Optional.of(sub);
                }
            }
        } catch (SQLException e) {
            System.err.println("Subscription load failed: " + e.getMessage());
        }
        return Optional.empty();
    }

    private List<Subscription> queryByTenant(String tenantId) {
        List<Subscription> result = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT * FROM subscriptions WHERE tenant_id=?")) {
            ps.setString(1, tenantId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String id = rs.getString("id");
                    Subscription sub = cache.containsKey(id) ? cache.get(id) : buildSubscription(rs);
                    cache.put(sub.getId(), sub);
                    result.add(sub);
                }
            }
        } catch (SQLException e) {
            System.err.println("Query by tenant failed: " + e.getMessage());
        }
        return result;
    }

    private List<Subscription> queryAll() {
        List<Subscription> result = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM subscriptions");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String id = rs.getString("id");
                Subscription sub = cache.containsKey(id) ? cache.get(id) : buildSubscription(rs);
                cache.put(sub.getId(), sub);
                result.add(sub);
            }
        } catch (SQLException e) {
            System.err.println("Query all failed: " + e.getMessage());
        }
        return result;
    }

    private Subscription buildSubscription(ResultSet rs) throws SQLException {
        String id = rs.getString("id");
        String tenantId = rs.getString("tenant_id");
        SubscriptionLevel level = SubscriptionLevel.valueOf(rs.getString("level"));
        SubscriptionStatus status = SubscriptionStatus.valueOf(rs.getString("status"));
        LocalDate expDate = LocalDate.parse(rs.getString("expiration_date"));
        int usageCount = rs.getInt("usage_count");
        return switch (level) {
            case TRIAL -> new TrialSubscription(id, tenantId, expDate, status, usageCount);
            case STANDARD -> new StandardSubscription(id, tenantId, expDate, status, usageCount);
            case PREMIUM -> new PremiumSubscription(id, tenantId, expDate, status, usageCount);
        };
    }

    private void runUpdate(String sql, String... params) {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setString(i + 1, params[i]);
            }
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("DB update failed: " + e.getMessage());
        }
    }
}
