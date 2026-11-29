package hu.nye.progtech.persistence;

import hu.nye.progtech.model.Score;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ScoreRepositoryTest {

    private DatabaseManager databaseManager;
    private ScoreRepository scoreRepository;

    // Ideiglenes mappa a tesztadatbázis számára.
    @TempDir
    Path tempDir;

    // Minden teszt előtt új adatbázist hozunk létre.
    @BeforeEach
    void setUp() throws SQLException {

        Path databasePath = tempDir.resolve("test.db");

        databaseManager = new DatabaseManager(
                "jdbc:sqlite:" + databasePath);

        // Létrehozzuk a ranglistához szükséges táblát.
        databaseManager.initializeDatabase();

        scoreRepository = new ScoreRepository(
                databaseManager);
    }

    // Az új adatbázis ranglistája üres.
    @Test
    void testHighScoresShouldBeEmptyInitially()
            throws SQLException {

        List<Score> scores =
                scoreRepository.getHighScores();

        assertTrue(scores.isEmpty());
    }

    // Egy játékos első győzelmének mentése.
    @Test
    void testShouldSaveFirstWin() throws SQLException {

        scoreRepository.saveWin("Gyorgy");

        List<Score> scores =
                scoreRepository.getHighScores();

        assertEquals(1, scores.size());

        assertEquals("Gyorgy",
                scores.get(0).getPlayerName());

        assertEquals(1, scores.get(0).getWins());
    }

    // Ismételt győzelem esetén növekszik a győzelmek száma.
    @Test
    void testShouldIncreaseExistingPlayerWins()
            throws SQLException {

        scoreRepository.saveWin("Gyorgy");
        scoreRepository.saveWin("Gyorgy");
        scoreRepository.saveWin("Gyorgy");

        List<Score> scores =
                scoreRepository.getHighScores();

        assertEquals(1, scores.size());
        assertEquals(3, scores.get(0).getWins());
    }

    // Több különböző játékos mentésének ellenőrzése.
    @Test
    void testShouldSaveMultiplePlayers()
            throws SQLException {

        scoreRepository.saveWin("Gyorgy");
        scoreRepository.saveWin("Peter");
        scoreRepository.saveWin("Anna");

        List<Score> scores =
                scoreRepository.getHighScores();

        assertEquals(3, scores.size());
    }

    // A legtöbb győzelemmel rendelkező játékos kerül előre.
    @Test
    void testShouldOrderPlayersByWins()
            throws SQLException {

        scoreRepository.saveWin("Anna");

        scoreRepository.saveWin("Peter");
        scoreRepository.saveWin("Peter");

        scoreRepository.saveWin("Gyorgy");
        scoreRepository.saveWin("Gyorgy");
        scoreRepository.saveWin("Gyorgy");

        List<Score> scores =
                scoreRepository.getHighScores();

        assertEquals("Gyorgy",
                scores.get(0).getPlayerName());

        assertEquals("Peter",
                scores.get(1).getPlayerName());

        assertEquals("Anna",
                scores.get(2).getPlayerName());

        assertEquals(3, scores.get(0).getWins());
        assertEquals(2, scores.get(1).getWins());
        assertEquals(1, scores.get(2).getWins());
    }

    // Azonos győzelmi szám esetén név szerint rendezünk.
    @Test
    void testShouldOrderEqualScoresByName()
            throws SQLException {

        scoreRepository.saveWin("Peter");
        scoreRepository.saveWin("Gyorgy");
        scoreRepository.saveWin("Anna");

        List<Score> scores =
                scoreRepository.getHighScores();

        assertEquals("Anna",
                scores.get(0).getPlayerName());

        assertEquals("Gyorgy",
                scores.get(1).getPlayerName());

        assertEquals("Peter",
                scores.get(2).getPlayerName());
    }

    // Az egyik játékos győzelme nem módosíthatja
    // a többi játékos eredményét.
    @Test
    void testShouldUpdateOnlyWinningPlayer()
            throws SQLException {

        scoreRepository.saveWin("Gyorgy");
        scoreRepository.saveWin("Peter");
        scoreRepository.saveWin("Gyorgy");

        List<Score> scores =
                scoreRepository.getHighScores();

        assertEquals("Gyorgy",
                scores.get(0).getPlayerName());

        assertEquals(2, scores.get(0).getWins());

        assertEquals("Peter",
                scores.get(1).getPlayerName());

        assertEquals(1, scores.get(1).getWins());
    }

    // Új repository létrehozása után is megmaradnak az adatok.
    @Test
    void testScoresShouldRemainAfterCreatingNewRepository()
            throws SQLException {

        scoreRepository.saveWin("Gyorgy");

        ScoreRepository newRepository =
                new ScoreRepository(databaseManager);

        List<Score> scores =
                newRepository.getHighScores();

        assertEquals(1, scores.size());

        assertEquals("Gyorgy",
                scores.get(0).getPlayerName());

        assertEquals(1, scores.get(0).getWins());
    }

    // Speciális karaktereket tartalmazó név mentése.
    @Test
    void testShouldSaveNameWithSpecialCharacters()
            throws SQLException {

        scoreRepository.saveWin("O'Connor");

        List<Score> scores =
                scoreRepository.getHighScores();

        assertEquals("O'Connor",
                scores.get(0).getPlayerName());

        assertEquals(1, scores.get(0).getWins());
    }
}