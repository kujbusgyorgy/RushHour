package hu.nye.progtech.persistence;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.*;

class DatabaseManagerTest {

    private DatabaseManager databaseManager;
    private Path databasePath;

    // Ideiglenes mappa a tesztadatbázis számára.
    @TempDir
    Path tempDir;

    // Minden teszt előtt előkészítjük az adatbázist.
    @BeforeEach
    void setUp() {

        databasePath = tempDir.resolve("test.db");

        databaseManager = new DatabaseManager(
                "jdbc:sqlite:" + databasePath);
    }

    // Ellenőrizzük az adatbázis-kapcsolat létrehozását.
    @Test
    void testShouldCreateDatabaseConnection()
            throws SQLException {

        try (Connection connection =
                     databaseManager.getConnection()) {

            assertNotNull(connection);
            assertFalse(connection.isClosed());
        }
    }

    // Ellenőrizzük az adatbázisfájl létrejöttét.
    @Test
    void testShouldCreateDatabaseFile()
            throws SQLException {

        databaseManager.initializeDatabase();

        assertTrue(Files.exists(databasePath));
    }

    // Ellenőrizzük a ranglistatábla létrehozását.
    @Test
    void testShouldCreateHighScoresTable()
            throws SQLException {

        databaseManager.initializeDatabase();

        String sql = """
                SELECT name
                FROM sqlite_master
                WHERE type = 'table'
                AND name = 'high_scores'
                """;

        try (Connection connection =
                     databaseManager.getConnection();
             Statement statement =
                     connection.createStatement();
             ResultSet resultSet =
                     statement.executeQuery(sql)) {

            assertTrue(resultSet.next());

            assertEquals("high_scores",
                    resultSet.getString("name"));
        }
    }

    // Az adatbázis többszöri inicializálása
    // nem okozhat hibát.
    @Test
    void testShouldAllowRepeatedInitialization() {

        assertDoesNotThrow(() -> {

            databaseManager.initializeDatabase();
            databaseManager.initializeDatabase();
        });
    }

    // Az új adatbázis ranglistatáblája üres.
    @Test
    void testNewTableShouldBeEmpty()
            throws SQLException {

        databaseManager.initializeDatabase();

        String sql = "SELECT COUNT(*) FROM high_scores";

        try (Connection connection =
                     databaseManager.getConnection();
             Statement statement =
                     connection.createStatement();
             ResultSet resultSet =
                     statement.executeQuery(sql)) {

            assertTrue(resultSet.next());
            assertEquals(0, resultSet.getInt(1));
        }
    }

    // Ellenőrizzük a győzelmek alapértelmezett értékét.
    @Test
    void testWinsShouldDefaultToZero()
            throws SQLException {

        databaseManager.initializeDatabase();

        try (Connection connection =
                     databaseManager.getConnection();
             Statement statement =
                     connection.createStatement()) {

            statement.executeUpdate(
                    "INSERT INTO high_scores (player_name) "
                            + "VALUES ('Teszt')");

            try (ResultSet resultSet =
                         statement.executeQuery(
                                 "SELECT wins FROM high_scores")) {

                assertTrue(resultSet.next());
                assertEquals(0, resultSet.getInt("wins"));
            }
        }
    }

    // Azonos névvel nem hozható létre két rekord.
    @Test
    void testShouldRejectDuplicatePlayerName()
            throws SQLException {

        databaseManager.initializeDatabase();

        try (Connection connection =
                     databaseManager.getConnection();
             Statement statement =
                     connection.createStatement()) {

            String sql =
                    "INSERT INTO high_scores (player_name) "
                            + "VALUES ('Teszt')";

            statement.executeUpdate(sql);

            assertThrows(SQLException.class,
                    () -> statement.executeUpdate(sql));
        }
    }

    // Hibás adatbázis-elérési út kezelése.
    @Test
    void testShouldRejectInvalidDatabasePath() {

        Path invalidPath = tempDir
                .resolve("missing")
                .resolve("test.db");

        DatabaseManager invalidManager =
                new DatabaseManager(
                        "jdbc:sqlite:" + invalidPath);

        assertThrows(SQLException.class,
                invalidManager::getConnection);
    }

    // Az alapértelmezett konstruktor ellenőrzése.
    // Nem nyitunk kapcsolatot a valódi adatbázissal.
    @Test
    void testDefaultConstructorShouldWork() {

        DatabaseManager manager = new DatabaseManager();

        assertNotNull(manager);
    }
}