package com.mediflow.security;

import com.mediflow.persistence.DatabaseManager;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDateTime;

/**
 * Enregistre les tentatives d'accès refusé dans access_logs.
 * Jamais de clé ni de donnée sensible en clair dans les entrées.
 */
public final class AccessLogger {

    private static AccessLogger instance;
    private final Connection conn;

    private AccessLogger(Connection conn) {
        this.conn = conn;
    }

    /** Retourne l'instance liée à la BDD principale (no-op si indisponible). */
    public static synchronized AccessLogger getInstance() {
        if (instance == null) {
            try {
                DatabaseManager db = DatabaseManager.getInstance();
                instance = new AccessLogger(db != null ? db.getConnection() : null);
            } catch (Exception e) {
                instance = new AccessLogger(null);
            }
        }
        return instance;
    }

    /**
     * Logue un refus d'accès. L'id est tronqué, aucune donnée sensible n'est écrite.
     *
     * @param subscriptionId id de l'abonnement (sera tronqué dans le log)
     * @param feature fonctionnalité demandée
     * @param reason raison du refus
     */
    public void logUnauthorizedAccess(String subscriptionId, String feature, String reason) {
        if (conn == null) {
            return;
        }
        // On tronque l'id pour ne jamais avoir de clé complète dans les logs
        String safeId = subscriptionId != null
            ? subscriptionId.substring(0, Math.min(8, subscriptionId.length())) + "..."
            : "unknown";
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO access_logs (subscription_id, feature, reason, logged_at) VALUES (?,?,?,?)")) {
            ps.setString(1, safeId);
            ps.setString(2, feature);
            ps.setString(3, reason);
            ps.setString(4, LocalDateTime.now().toString());
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Access log write failed: " + e.getMessage());
        }
    }
}
