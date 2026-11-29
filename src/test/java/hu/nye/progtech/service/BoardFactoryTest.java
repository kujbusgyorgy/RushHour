package hu.nye.progtech.service;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Orientation;
import hu.nye.progtech.model.Vehicle;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BoardFactoryTest {

    private BoardFactory boardFactory;
    private Board board;

    // Minden teszt előtt létrehozzuk az alapértelmezett pályát.
    @BeforeEach
    void setUp() {

        boardFactory = new BoardFactory();
        board = boardFactory.createDefaultBoard();
    }

    // Ellenőrizzük, hogy létrejött-e a tábla.
    @Test
    void testDefaultBoardShouldExist() {

        assertNotNull(board);
    }

    // Ellenőrizzük a tábla méretét.
    @Test
    void testDefaultBoardShouldHaveCorrectDimensions() {

        assertEquals(6, board.getRows());
        assertEquals(12, board.getColumns());
    }

    // Ellenőrizzük a járművek számát.
    @Test
    void testDefaultBoardShouldContainTenVehicles() {

        assertEquals(10, board.getVehicles().size());
    }

    // Ellenőrizzük az emberi játékos céljárművét.
    @Test
    void testDefaultBoardShouldContainHumanVehicle() {

        Vehicle vehicle = board.findVehicle('A');

        assertNotNull(vehicle);
        assertEquals(2, vehicle.getLength());
        assertEquals(Orientation.HORIZONTAL,
                vehicle.getOrientation());

        assertEquals(1, vehicle.getPosition().getRow());
        assertEquals(1, vehicle.getPosition().getColumn());
    }

    // Ellenőrizzük a számítógép céljárművét.
    @Test
    void testDefaultBoardShouldContainComputerVehicle() {

        Vehicle vehicle = board.findVehicle('B');

        assertNotNull(vehicle);
        assertEquals(2, vehicle.getLength());
        assertEquals(Orientation.HORIZONTAL,
                vehicle.getOrientation());

        assertEquals(4, vehicle.getPosition().getRow());
        assertEquals(8, vehicle.getPosition().getColumn());
    }

    // Ellenőrizzük, hogy minden jármű megtalálható-e.
    @Test
    void testDefaultBoardShouldContainAllVehicles() {

        for (char id = 'A'; id <= 'J'; id++) {

            assertNotNull(board.findVehicle(id));
        }
    }

    // Ellenőrizzük az alapértelmezett pálya elrendezését.
    @Test
    void testDefaultBoardShouldHaveCorrectLayout() {

        String[] expected = {
                "GGG..C....F.",
                ".AA..C....F.",
                "..JJ.C.E....",
                "HH..D..E....",
                "....D..EBB..",
                "........III."
        };

        char[][] grid = board.createGrid();

        for (int row = 0; row < expected.length; row++) {

            assertArrayEquals(
                    expected[row].toCharArray(),
                    grid[row]);
        }
    }

    // Minden új játékhoz külön tábla jöjjön létre.
    @Test
    void testFactoryShouldCreateIndependentBoards() {

        Board secondBoard =
                boardFactory.createDefaultBoard();

        assertNotSame(board, secondBoard);

        // Az első tábláról eltávolítjuk az A járművet.
        board.removeVehicle('A');

        // A második táblán továbbra is megtalálható.
        assertNull(board.findVehicle('A'));
        assertNotNull(secondBoard.findVehicle('A'));
    }
}