package hu.nye.progtech;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class GameTest {

    private InputStream originalInput;
    private PrintStream originalOutput;
    private ByteArrayOutputStream output;

    // Elmentjük az eredeti beviteli és kimeneti csatornákat.
    @BeforeEach
    void setUp() {

        originalInput = System.in;
        originalOutput = System.out;

        output = new ByteArrayOutputStream();

        // A konzolos kiírásokat eltároljuk.
        System.setOut(new PrintStream(
                output, true, StandardCharsets.UTF_8));
    }

    // Minden teszt után visszaállítjuk az eredeti állapotot.
    @AfterEach
    void tearDown() {

        System.setIn(originalInput);
        System.setOut(originalOutput);
    }

    // Segédmetódus a felhasználói bevitel szimulálására.
    private void runGame(String input) {

        System.setIn(new ByteArrayInputStream(
                input.getBytes(StandardCharsets.UTF_8)));

        Game game = new Game();

        game.start();
    }

    // A játék elindítása és azonnali bezárása.
    @Test
    void testGameShouldStartAndExit() {

        assertDoesNotThrow(() -> runGame("0\n"));

        assertFalse(output.toString().isBlank());
    }

    // Érvénytelen menüpont megadása.
    @Test
    void testGameShouldHandleInvalidMenuOption() {

        assertDoesNotThrow(() -> runGame("9\n0\n"));
    }

    // Szöveges menüpont megadása.
    @Test
    void testGameShouldHandleTextMenuOption() {

        assertDoesNotThrow(() -> runGame("abc\n0\n"));
    }

    // Új játék indítása és visszatérés a menübe.
    @Test
    void testGameShouldStartNewGame() {

        assertDoesNotThrow(() ->
                runGame("1\nTeszt\nMENU\n0\n"));
    }

    // Üres játékosnév kezelése.
    @Test
    void testGameShouldHandleEmptyPlayerName() {

        assertDoesNotThrow(() ->
                runGame("1\n\nTeszt\nMENU\n0\n"));
    }

    // Hibás formátumú lépés kezelése.
    @Test
    void testGameShouldHandleInvalidMoveFormat() {

        assertDoesNotThrow(() ->
                runGame("1\nTeszt\nabc\nMENU\n0\n"));
    }

    // Nem számként megadott lépéstávolság kezelése.
    @Test
    void testGameShouldHandleInvalidMoveDistance() {

        assertDoesNotThrow(() ->
                runGame("1\nTeszt\nA abc\nMENU\n0\n"));
    }

    // Nem létező jármű mozgatásának kezelése.
    @Test
    void testGameShouldHandleUnknownVehicle() {

        assertDoesNotThrow(() ->
                runGame("1\nTeszt\nZ 2\nMENU\n0\n"));
    }

    // Nulla távolságú lépés kezelése.
    @Test
    void testGameShouldHandleZeroDistance() {

        assertDoesNotThrow(() ->
                runGame("1\nTeszt\nA 0\nMENU\n0\n"));
    }

    // Pályán kívülre történő szabálytalan lépés kezelése.
    @Test
    void testGameShouldHandleOutOfBoundsMove() {

        assertDoesNotThrow(() ->
                runGame("1\nTeszt\nA 100\nMENU\n0\n"));
    }

    // Szabályos emberi lépés és gépi válaszlépés.
    @Test
    void testGameShouldHandleValidMove() {

        assertDoesNotThrow(() ->
                runGame("1\nTeszt\nA 1\nMENU\n0\n"));
    }

    // A ranglista megjelenítésének ellenőrzése.
    @Test
    void testGameShouldDisplayHighScores() {

        assertDoesNotThrow(() -> runGame("3\n0\n"));
    }

    // A bemenet lezárásának kezelése.
    @Test
    void testGameShouldHandleEndOfInput() {

        assertDoesNotThrow(() -> runGame(""));
    }

    // A bemenet játék közbeni lezárásának kezelése.
    @Test
    void testGameShouldHandleEndOfInputDuringGame() {

        assertDoesNotThrow(() ->
                runGame("1\nTeszt\n"));
    }
}