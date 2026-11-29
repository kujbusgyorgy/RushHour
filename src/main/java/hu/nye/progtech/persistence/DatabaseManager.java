package hu.nye.progtech.persistence;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

// Az SQLite adatbázis kezeléséért felelős osztály.
public class DatabaseManager {

    // Az adatbázis alapértelmezett elérési útja.
    private static final String DEFAULT_URL =
            "jdbc:sqlite:rushhour.db";

    // Az adatbázis kapcsolódási címe.
    private final String databaseUrl;

    // Konstruktor: az alapértelmezett adatbázist használja.
    public DatabaseManager() {
        this(DEFAULT_URL);
    }

    // Konstruktor: egyedi adatbázis megadását teszi lehetővé.
    public DatabaseManager(String databaseUrl) {
        this.databaseUrl = databaseUrl;
    }

    // Kapcsolat létrehozása az SQLite adatbázissal.
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(databaseUrl);
    }

    // Az adatbázistábla létrehozása, ha még nem létezik.
    public void initializeDatabase() throws SQLException {

        // A ranglistát tároló SQL-tábla létrehozása.
        String sql = """
                CREATE TABLE IF NOT EXISTS high_scores (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    player_name TEXT NOT NULL UNIQUE,
                    wins INTEGER NOT NULL DEFAULT 0
                )
                """;

        // Kapcsolódunk az adatbázishoz.
        // A try-with-resources automatikusan bezárja
        // a kapcsolatot és az SQL-utasítást.
        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {

            // Végrehajtjuk az SQL-utasítást.
            statement.executeUpdate(sql);
        }
    }
}