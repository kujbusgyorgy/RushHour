package hu.nye.progtech.persistence;

import hu.nye.progtech.model.Score;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// A ranglista adatbázis-műveleteiért felelős osztály.
public class ScoreRepository {

    // Az adatbázis-kapcsolatot biztosító objektum.
    private final DatabaseManager databaseManager;

    // Konstruktor: megkapja az adatbáziskezelő objektumot.
    public ScoreRepository(DatabaseManager databaseManager) {
        this.databaseManager = databaseManager;
    }

    // Elmenti a játékos győzelmét az adatbázisba.
    public void saveWin(String playerName) throws SQLException {

        // Új játékos esetén létrehozunk egy bejegyzést.
        // Meglévő játékos esetén növeljük a győzelmek számát.
        String sql = """
                INSERT INTO high_scores (player_name, wins)
                VALUES (?, 1)
                ON CONFLICT(player_name)
                DO UPDATE SET wins = wins + 1
                """;

        // Kapcsolódunk az adatbázishoz.
        try (Connection connection = databaseManager.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            // Beállítjuk a játékos nevét az SQL-utasításban.
            statement.setString(1, playerName);

            // Végrehajtjuk az adatbázis-módosítást.
            statement.executeUpdate();
        }
    }

    // Lekérdezi a ranglistát a győzelmek száma szerint.
    public List<Score> getHighScores() throws SQLException {

        // A játékosokat győzelmeik szerint csökkenő
        // sorrendbe rendezzük.
        String sql = """
                SELECT player_name, wins
                FROM high_scores
                ORDER BY wins DESC, player_name ASC
                """;

        // A ranglista bejegyzéseinek tárolása.
        List<Score> scores = new ArrayList<>();

        // Kapcsolódunk az adatbázishoz és lekérjük az adatokat.
        try (Connection connection = databaseManager.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            // Végigmegyünk a lekérdezés eredményein.
            while (resultSet.next()) {

                // Lekérjük a játékos nevét.
                String playerName =
                        resultSet.getString("player_name");

                // Lekérjük a győzelmek számát.
                int wins = resultSet.getInt("wins");

                // Létrehozzuk a ranglistabejegyzést.
                Score score = new Score(playerName, wins);

                // Hozzáadjuk a bejegyzést a listához.
                scores.add(score);
            }
        }

        // Visszaadjuk az elkészült ranglistát.
        return scores;
    }
}