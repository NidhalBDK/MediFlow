package com.mediflow.subscription.repository;

import com.mediflow.security.CryptoService;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.UUID;

/** Génère, stocke (chiffré) et vérifie les clés d'accès des abonnements. */
public class SubscriptionKeyRepository {

    private final Connection conn;
    private final CryptoService crypto = CryptoService.getInstance();

    /** Constructeur avec connexion SQLite. null = mode test (pas de persistance). */
    public SubscriptionKeyRepository(Connection conn) {
        this.conn = conn;
    }

    /**
     * Génère une nouvelle clé, la chiffre et la stocke.
     * Retourne la clé en clair UNE SEULE FOIS — elle ne sera plus récupérable.
     *
     * @param subscriptionId id de l'abonnement
     * @return clé en clair (à afficher une fois, puis oublier)
     */
    public String generateAndStore(String subscriptionId) {
        String clearKey = UUID.randomUUID().toString().replace("-", "").toUpperCase();
        if (conn == null) {
            return clearKey;
        }
        String encryptedKey = crypto.encrypt(clearKey);
        String keyId = UUID.randomUUID().toString();
        String sql = "INSERT OR REPLACE INTO subscription_keys (id, subscription_id, key_enc, created_at) "
            + "VALUES (?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, keyId);
            ps.setString(2, subscriptionId);
            ps.setString(3, encryptedKey);
            ps.setString(4, LocalDateTime.now().toString());
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Key store failed: " + e.getMessage());
        }
        return clearKey;
    }

    /**
     * Vérifie qu'une clé fournie correspond à la clé chiffrée en BDD.
     * Retourne true si aucune clé n'est enregistrée (compte sans clé = accès libre).
     *
     * @param subscriptionId id de l'abonnement
     * @param providedKey clé fournie par l'utilisateur
     * @return true si la clé est correcte
     */
    public boolean verify(String subscriptionId, String providedKey) {
        if (conn == null) {
            return true;
        }
        String keyEnc = fetchEncryptedKey(subscriptionId);
        if (keyEnc == null) {
            // Pas de clé enregistrée → pas de blocage
            return true;
        }
        try {
            String storedKey = crypto.decrypt(keyEnc);
            return storedKey.equals(providedKey.trim().toUpperCase());
        } catch (Exception e) {
            return false;
        }
    }

    /** Retourne true si une clé est déjà enregistrée pour cet abonnement. */
    public boolean hasKey(String subscriptionId) {
        return fetchEncryptedKey(subscriptionId) != null;
    }

    /** Retourne les 8 premiers caractères de la clé suivis de ****. */
    public String getMasked(String subscriptionId) {
        if (conn == null) {
            return "N/A";
        }
        String keyEnc = fetchEncryptedKey(subscriptionId);
        if (keyEnc == null) {
            return "Aucune clé";
        }
        try {
            String key = crypto.decrypt(keyEnc);
            return key.substring(0, Math.min(8, key.length())) + "****";
        } catch (Exception e) {
            return "Erreur";
        }
    }

    /**
     * Révoque l'ancienne clé et en génère une nouvelle.
     * Retourne la nouvelle clé en clair.
     *
     * @param subscriptionId id de l'abonnement
     * @return nouvelle clé en clair
     */
    public String regenerate(String subscriptionId) {
        if (conn != null) {
            try (PreparedStatement ps = conn.prepareStatement(
                    "DELETE FROM subscription_keys WHERE subscription_id=?")) {
                ps.setString(1, subscriptionId);
                ps.executeUpdate();
            } catch (SQLException e) {
                System.err.println("Key delete failed: " + e.getMessage());
            }
        }
        return generateAndStore(subscriptionId);
    }

    private String fetchEncryptedKey(String subscriptionId) {
        if (conn == null) {
            return null;
        }
        try (PreparedStatement ps = conn.prepareStatement(
                "SELECT key_enc FROM subscription_keys WHERE subscription_id=? LIMIT 1")) {
            ps.setString(1, subscriptionId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("key_enc");
                }
            }
        } catch (SQLException e) {
            System.err.println("Key fetch failed: " + e.getMessage());
        }
        return null;
    }
}
