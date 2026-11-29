package hu.nye.progtech.service;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Move;
import hu.nye.progtech.model.Orientation;
import hu.nye.progtech.model.Player;
import hu.nye.progtech.model.Position;
import hu.nye.progtech.model.Vehicle;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WinServiceTest {

    private Board board;
    private WinService winService;
    private Player human;
    private Player computer;

    // Minden teszt előtt létrehozzuk a kezdőállapotot.
    @BeforeEach
    void setUp() {

        board = new Board(6, 12);
        winService = new WinService();

        // A két játékos létrehozása.
        human = new Player("Jatekos", 'A', false);
        computer = new Player("Szamitogep", 'B', true);

        // Az emberi játékos céljárműve.
        board.addVehicle(new Vehicle(
                'A', 2, Orientation.HORIZONTAL,
                new Position(1, 1)));

        // A számítógép céljárműve.
        board.addVehicle(new Vehicle(
                'B', 2, Orientation.HORIZONTAL,
                new Position(4, 8)));
    }

    // Az ember kijuthat, ha szabad a jobb oldali út.
    @Test
    void testHumanShouldExitWhenPathIsClear() {

        assertTrue(winService.canExit(board, human));
    }

    // A számítógép kijuthat, ha szabad a bal oldali út.
    @Test
    void testComputerShouldExitWhenPathIsClear() {

        assertTrue(winService.canExit(board, computer));
    }

    // Az ember nem juthat ki, ha akadály van előtte.
    @Test
    void testHumanShouldNotExitWhenPathIsBlocked() {

        board.addVehicle(new Vehicle(
                'C', 3, Orientation.VERTICAL,
                new Position(0, 5)));

        assertFalse(winService.canExit(board, human));
    }

    // A számítógép nem juthat ki, ha akadály van előtte.
    @Test
    void testComputerShouldNotExitWhenPathIsBlocked() {

        board.addVehicle(new Vehicle(
                'D', 2, Orientation.VERTICAL,
                new Position(3, 4)));

        assertFalse(winService.canExit(board, computer));
    }

    // Az ember kijutásához szükséges távolság ellenőrzése.
    @Test
    void testHumanExitDistance() {

        assertEquals(11,
                winService.getExitDistance(board, human));
    }

    // A számítógép kijutási távolságának ellenőrzése.
    @Test
    void testComputerExitDistance() {

        assertEquals(-10,
                winService.getExitDistance(board, computer));
    }

    // Az ember győztes lépésének ellenőrzése.
    @Test
    void testHumanWinningMove() {

        Move move = new Move('A', 11);

        assertTrue(winService.isWinningMove(
                board, human, move));
    }

    // A számítógép győztes lépésének ellenőrzése.
    @Test
    void testComputerWinningMove() {

        Move move = new Move('B', -10);

        assertTrue(winService.isWinningMove(
                board, computer, move));
    }

    // Másik játékos járművével nem lehet győzni.
    @Test
    void testWrongVehicleShouldNotWin() {

        Move move = new Move('B', -10);

        assertFalse(winService.isWinningMove(
                board, human, move));
    }

    // Nem megfelelő távolsággal nem lehet győzni.
    @Test
    void testWrongDistanceShouldNotWin() {

        Move move = new Move('A', 5);

        assertFalse(winService.isWinningMove(
                board, human, move));
    }

    // Akadály esetén a győztes lépés érvénytelen.
    @Test
    void testBlockedPathShouldPreventWinningMove() {

        board.addVehicle(new Vehicle(
                'C', 3, Orientation.VERTICAL,
                new Position(0, 5)));

        Move move = new Move('A', 11);

        assertFalse(winService.isWinningMove(
                board, human, move));
    }

    // Sikeres kijutáskor eltávolítjuk az A járművet.
    @Test
    void testHumanWinningMoveShouldRemoveVehicle() {

        Move move = new Move('A', 11);

        assertTrue(winService.executeWinningMove(
                board, human, move));

        assertNull(board.findVehicle('A'));
    }

    // Sikeres kijutáskor eltávolítjuk a B járművet.
    @Test
    void testComputerWinningMoveShouldRemoveVehicle() {

        Move move = new Move('B', -10);

        assertTrue(winService.executeWinningMove(
                board, computer, move));

        assertNull(board.findVehicle('B'));
    }

    // Érvénytelen kijutáskor a jármű a táblán marad.
    @Test
    void testInvalidWinningMoveShouldKeepVehicle() {

        Move move = new Move('A', 3);

        assertFalse(winService.executeWinningMove(
                board, human, move));

        assertNotNull(board.findVehicle('A'));
    }

    // Nem létező céljármű nem juthat ki.
    @Test
    void testMissingVehicleShouldNotExit() {

        board.removeVehicle('A');

        assertFalse(winService.canExit(board, human));

        assertEquals(0,
                winService.getExitDistance(board, human));
    }

    // Függőleges jármű nem juthat ki oldalsó kijáraton.
    @Test
    void testVerticalVehicleShouldNotExit() {

        board.removeVehicle('A');

        board.addVehicle(new Vehicle(
                'A', 2, Orientation.VERTICAL,
                new Position(1, 1)));

        assertFalse(winService.canExit(board, human));
    }
}