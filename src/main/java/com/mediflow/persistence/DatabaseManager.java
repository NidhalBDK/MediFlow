package com.mediflow.persistence;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/** Singleton SQLite — crée les tables et expose la connexion. */
public final class DatabaseManager {

    private static volatile DatabaseManager instance;
    private final Connection connection;

    private DatabaseManager(String dbPath) {
        Connection tempConn = null;
        try {
            tempConn = DriverManager.getConnection("jdbc:sqlite:" + dbPath);
            try (Statement pragma = tempConn.createStatement()) {
                // WAL évite le lock entre processus successifs
                pragma.execute("PRAGMA journal_mode=WAL");
                // Attendre jusqu'à 5s au lieu d'échouer immédiatement
                pragma.execute("PRAGMA busy_timeout=5000");
            }
            createSchema(tempConn);
        } catch (SQLException e) {
            System.err.println("SQLite unavailable (" + dbPath + "): " + e.getMessage());
        }
        this.connection = tempConn;
    }

    /** Retourne l'instance liée au fichier mediflow.db. */
    public static DatabaseManager getInstance() {
        if (instance == null) {
            synchronized (DatabaseManager.class) {
                if (instance == null) {
                    instance = new DatabaseManager("mediflow.db");
                }
            }
        }
        return instance;
    }

    /** Retourne la connexion active, ou null si la BDD n'est pas disponible. */
    public Connection getConnection() {
        return connection;
    }

    /** Ferme la connexion proprement — appelé au stop() de l'app. */
    public void close() {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                System.err.println("Fermeture BDD : " + e.getMessage());
            }
        }
        instance = null;
    }

    private void createSchema(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS users ("
                + "id TEXT PRIMARY KEY,"
                + "username TEXT NOT NULL UNIQUE,"
                + "tenant_id TEXT NOT NULL,"
                + "is_admin INTEGER NOT NULL DEFAULT 0,"
                + "created_at TEXT NOT NULL)"
            );
            // Migration — BDD existante sans la colonne is_admin
            try {
                stmt.executeUpdate("ALTER TABLE users ADD COLUMN is_admin INTEGER NOT NULL DEFAULT 0");
            } catch (SQLException ignored) {
                // Colonne déjà présente
            }
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS tenants ("
                + "id TEXT PRIMARY KEY,"
                + "name TEXT NOT NULL UNIQUE,"
                + "created_at TEXT NOT NULL)"
            );
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS subscriptions ("
                + "id TEXT PRIMARY KEY,"
                + "tenant_id TEXT NOT NULL,"
                + "level TEXT NOT NULL,"
                + "status TEXT NOT NULL DEFAULT 'ACTIVE',"
                + "expiration_date TEXT NOT NULL,"
                + "usage_count INTEGER NOT NULL DEFAULT 0,"
                + "created_at TEXT NOT NULL)"
            );
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS subscription_keys ("
                + "id TEXT PRIMARY KEY,"
                + "subscription_id TEXT NOT NULL,"
                + "key_enc TEXT NOT NULL,"
                + "created_at TEXT NOT NULL,"
                + "FOREIGN KEY (subscription_id) REFERENCES subscriptions(id))"
            );
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS usage_history ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "subscription_id TEXT NOT NULL,"
                + "patient_id TEXT,"
                + "analysis_type TEXT,"
                + "risk_score REAL,"
                + "summary TEXT,"
                + "performed_at TEXT NOT NULL)"
            );
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS access_logs ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "subscription_id TEXT,"
                + "feature TEXT NOT NULL,"
                + "reason TEXT NOT NULL,"
                + "logged_at TEXT NOT NULL)"
            );
            stmt.executeUpdate(
                "CREATE TABLE IF NOT EXISTS credentials ("
                + "username TEXT PRIMARY KEY,"
                + "password TEXT NOT NULL,"
                + "level TEXT NOT NULL DEFAULT 'TRIAL')"
            );
        }
    }
}
