package com.mediflow.client.controller;

import com.mediflow.history.AnalysisHistoryRepository;
import com.mediflow.persistence.DatabaseManager;
import com.mediflow.subscription.Subscription;
import com.mediflow.subscription.SubscriptionLevel;
import com.mediflow.subscription.repository.SubscriptionKeyRepository;
import com.mediflow.subscription.service.SubscriptionService;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/** Gere la connexion et la creation d'abonnement. */
public class LoginController {

    private final SubscriptionService subscriptionService;
    private final AnalysisHistoryRepository historyRepository;
    private final SubscriptionKeyRepository keyRepository;
    private final Connection conn;

    /** Initialise avec la BDD persistante. */
    public LoginController() {
        DatabaseManager db = DatabaseManager.getInstance();
        this.conn = db != null ? db.getConnection() : null;
        this.subscriptionService = new SubscriptionService(conn);
        this.historyRepository = new AnalysisHistoryRepository(conn);
        this.keyRepository = new SubscriptionKeyRepository(conn);
    }

    /**
     * Connecte ou crée un abonnement pour un tenant.
     * Si c'est le premier accès, génère une clé d'accès chiffrée et la retourne en clair.
     * Si l'abonnement existe déjà, retourne l'id existant sans clé.
     *
     * @param tenantId identifiant du tenant (username dans cette app)
     * @param level niveau d'abonnement demandé
     * @return résultat contenant l'id, la clé si premier accès, et le flag firstLogin
     */
    public LoginResult loginOrCreate(String tenantId, String level) {
        Optional<Subscription> existing = subscriptionService.findActiveForTenant(tenantId);
        if (existing.isPresent()) {
            return new LoginResult(existing.get().getId(), null, false);
        }
        SubscriptionLevel subLevel = SubscriptionLevel.valueOf(level);
        Subscription sub = subscriptionService.createSubscription(subLevel, tenantId);
        String clearKey = keyRepository.generateAndStore(sub.getId());
        return new LoginResult(sub.getId(), clearKey, true);
    }

    /**
     * Enregistre l'utilisateur dans la table users si absent,
     * puis retourne true s'il est admin.
     * L'admin peut aussi être déterminé via : UPDATE users SET is_admin=1 WHERE username='x'
     *
     * @param username identifiant de l'utilisateur
     * @param subscriptionId id de l'abonnement associé
     * @return true si l'utilisateur a le rôle admin
     */
    public boolean ensureRegisteredAndCheckAdmin(String username, String subscriptionId) {
        // Fallback si BDD indisponible
        if (conn == null) { return "admin".equals(username); }
        try {
            PreparedStatement insert = conn.prepareStatement(
                "INSERT OR IGNORE INTO users (id, username, tenant_id, is_admin, created_at)"
                + " VALUES (?, ?, ?, ?, ?)");
            insert.setString(1, UUID.randomUUID().toString());
            insert.setString(2, username);
            insert.setString(3, subscriptionId);
            // "admin" devient admin par défaut à l'inscription
            insert.setInt(4, "admin".equals(username) ? 1 : 0);
            insert.setString(5, LocalDateTime.now().toString());
            insert.executeUpdate();

            PreparedStatement check = conn.prepareStatement(
                "SELECT is_admin FROM users WHERE username = ?");
            check.setString(1, username);
            ResultSet rs = check.executeQuery();
            if (rs.next()) { return rs.getInt("is_admin") == 1; }
        } catch (SQLException e) {
            System.err.println("Vérification admin impossible : " + e.getMessage());
        }
        return "admin".equals(username);
    }

    /**
     * Vérifie qu'une clé fournie correspond à la clé enregistrée pour cet abonnement.
     *
     * @param subscriptionId id de l'abonnement
     * @param providedKey clé saisie par l'utilisateur
     * @return true si la clé est correcte ou si aucune clé n'est enregistrée
     */
    public boolean verifyKey(String subscriptionId, String providedKey) {
        return keyRepository.verify(subscriptionId, providedKey);
    }

    /**
     * Régénère la clé d'accès d'un abonnement (admin).
     * Retourne la nouvelle clé en clair.
     *
     * @param subscriptionId id de l'abonnement
     * @return nouvelle clé en clair à transmettre au tenant
     */
    public String regenerateKey(String subscriptionId) {
        return keyRepository.regenerate(subscriptionId);
    }

    /** Retourne la clé masquée pour affichage dans le dashboard. */
    public String getMaskedKey(String subscriptionId) {
        return keyRepository.getMasked(subscriptionId);
    }

    /** Persiste les credentials d'un compte dans la BDD. */
    public void saveCredentials(String username, String password, String level) {
        if (conn == null) return;
        try {
            PreparedStatement ps = conn.prepareStatement(
                "INSERT OR REPLACE INTO credentials (username, password, level) VALUES (?, ?, ?)");
            ps.setString(1, username);
            ps.setString(2, password);
            ps.setString(3, level);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("saveCredentials: " + e.getMessage());
        }
    }

    /** Charge tous les comptes persistés depuis la BDD. */
    public Map<String, String[]> loadAllCredentials() {
        Map<String, String[]> map = new HashMap<>();
        if (conn == null) return map;
        try {
            PreparedStatement ps = conn.prepareStatement(
                "SELECT username, password, level FROM credentials");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                map.put(rs.getString("username"),
                    new String[]{rs.getString("password"), rs.getString("level")});
            }
        } catch (SQLException e) {
            System.err.println("loadAllCredentials: " + e.getMessage());
        }
        return map;
    }

    /** Retourne le service d'abonnement. */
    public SubscriptionService getSubscriptionService() {
        return subscriptionService;
    }

    /** Retourne le repository d'historique des analyses. */
    public AnalysisHistoryRepository getHistoryRepository() {
        return historyRepository;
    }
}
