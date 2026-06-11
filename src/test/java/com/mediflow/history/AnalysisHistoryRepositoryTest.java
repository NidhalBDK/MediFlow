package com.mediflow.history;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tests unitaires du repository d'historique avec filtrage temporel et isolation tenant. */
class AnalysisHistoryRepositoryTest {

    private Connection conn;
    private AnalysisHistoryRepository repo;

    @BeforeEach
    void setUp() throws Exception {
        conn = DriverManager.getConnection("jdbc:sqlite::memory:");
        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(
                "CREATE TABLE subscriptions ("
                + "id TEXT PRIMARY KEY, tenant_id TEXT NOT NULL, level TEXT NOT NULL,"
                + "status TEXT NOT NULL DEFAULT 'ACTIVE', expiration_date TEXT NOT NULL,"
                + "usage_count INTEGER NOT NULL DEFAULT 0, created_at TEXT NOT NULL)");
            stmt.executeUpdate(
                "CREATE TABLE usage_history ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "subscription_id TEXT NOT NULL, patient_id TEXT,"
                + "analysis_type TEXT, risk_score REAL, summary TEXT,"
                + "performed_at TEXT NOT NULL)");
            stmt.executeUpdate(
                "INSERT INTO subscriptions VALUES "
                + "('sub-1','tenant-A','TRIAL','ACTIVE','2026-12-31',0,'2026-06-01')");
        }
        repo = new AnalysisHistoryRepository(conn);
    }

    @AfterEach
    void tearDown() throws Exception {
        conn.close();
    }

    @Test
    void testSauvegardeEntreeHistorique() {
        repo.save(new AnalysisHistoryEntry(
            "sub-1", "p1", "DIABETES", 6.0, "test", LocalDateTime.now()));
        assertEquals(1, repo.findBySubscription("sub-1").size());
    }

    @Test
    void testFenetreIllimiteeRetourneTout() {
        repo.save(new AnalysisHistoryEntry(
            "sub-1", "p1", "DIABETES", 5.0, "ancien",
            LocalDateTime.now().minusDays(60)));
        repo.save(new AnalysisHistoryEntry(
            "sub-1", "p2", "DIABETES", 7.0, "récent",
            LocalDateTime.now().minusDays(2)));
        assertEquals(2, repo.findFiltered("sub-1", "tenant-A", -1).size());
    }

    @Test
    void testFenetreSeptJoursFiltreEntreesAnciennes() {
        repo.save(new AnalysisHistoryEntry(
            "sub-1", "p1", "DIABETES", 5.0, "ancien",
            LocalDateTime.now().minusDays(30)));
        repo.save(new AnalysisHistoryEntry(
            "sub-1", "p2", "DIABETES", 7.0, "récent",
            LocalDateTime.now().minusDays(2)));
        List<AnalysisHistoryEntry> result = repo.findFiltered("sub-1", "tenant-A", 7);
        assertEquals(1, result.size());
        assertEquals("p2", result.get(0).getPatientId());
    }

    @Test
    void testIsolationTenantBloqueMauvaisTenant() {
        repo.save(new AnalysisHistoryEntry(
            "sub-1", "p1", "DIABETES", 5.0, "ok", LocalDateTime.now()));
        assertTrue(repo.findFiltered("sub-1", "tenant-B", -1).isEmpty());
    }
}
