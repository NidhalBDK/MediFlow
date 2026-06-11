package com.mediflow.history;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Accès à l'historique des analyses dans la table usage_history. */
public class AnalysisHistoryRepository {

    private final Connection conn;

    /** Constructeur avec connexion fournie par le DatabaseManager. */
    public AnalysisHistoryRepository(Connection conn) {
        this.conn = conn;
    }

    /** Enregistre une entrée d'historique. */
    public void save(AnalysisHistoryEntry entry) {
        if (conn == null) {
            return;
        }
        String sql = "INSERT INTO usage_history "
            + "(subscription_id, patient_id, analysis_type, risk_score, summary, performed_at) "
            + "VALUES (?,?,?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, entry.getSubscriptionId());
            ps.setString(2, entry.getPatientId());
            ps.setString(3, entry.getAnalysisType());
            ps.setDouble(4, entry.getRiskScore());
            ps.setString(5, entry.getSummary());
            ps.setString(6, entry.getPerformedAt().toString());
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("History save failed: " + e.getMessage());
        }
    }

    /**
     * Retourne l'historique filtré par tenant et par fenêtre temporelle.
     * Le JOIN sur subscriptions garantit que le subscription_id appartient bien au tenant.
     *
     * @param subscriptionId id de l'abonnement
     * @param tenantId       tenant propriétaire (isolation multi-tenant)
     * @param windowDays     nombre de jours dans le passé à retourner ; -1 = illimité
     */
    public List<AnalysisHistoryEntry> findFiltered(
            String subscriptionId, String tenantId, int windowDays) {
        List<AnalysisHistoryEntry> entries = new ArrayList<>();
        if (conn == null) {
            return entries;
        }
        String dateCutoff = windowDays >= 0
            ? LocalDateTime.now().minusDays(windowDays).toString()
            : null;

        String sql = "SELECT uh.subscription_id, uh.patient_id, uh.analysis_type,"
            + " uh.risk_score, uh.summary, uh.performed_at"
            + " FROM usage_history uh"
            + " INNER JOIN subscriptions s ON uh.subscription_id = s.id"
            + " WHERE uh.subscription_id = ? AND s.tenant_id = ?"
            + (dateCutoff != null ? " AND uh.performed_at >= ?" : "")
            + " ORDER BY uh.performed_at DESC";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, subscriptionId);
            ps.setString(2, tenantId);
            if (dateCutoff != null) {
                ps.setString(3, dateCutoff);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    entries.add(new AnalysisHistoryEntry(
                        rs.getString("subscription_id"),
                        rs.getString("patient_id"),
                        rs.getString("analysis_type"),
                        rs.getDouble("risk_score"),
                        rs.getString("summary"),
                        LocalDateTime.parse(rs.getString("performed_at"))
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("History query failed: " + e.getMessage());
        }
        return entries;
    }

    /**
     * Retourne tout l'historique d'un abonnement sans filtre.
     * Conservé pour la compatibilité avec les tests.
     */
    public List<AnalysisHistoryEntry> findBySubscription(String subscriptionId) {
        List<AnalysisHistoryEntry> entries = new ArrayList<>();
        if (conn == null) {
            return entries;
        }
        String sql = "SELECT * FROM usage_history WHERE subscription_id=?"
            + " ORDER BY performed_at DESC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, subscriptionId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    entries.add(new AnalysisHistoryEntry(
                        rs.getString("subscription_id"),
                        rs.getString("patient_id"),
                        rs.getString("analysis_type"),
                        rs.getDouble("risk_score"),
                        rs.getString("summary"),
                        LocalDateTime.parse(rs.getString("performed_at"))
                    ));
                }
            }
        } catch (SQLException e) {
            System.err.println("History query failed: " + e.getMessage());
        }
        return entries;
    }
}
