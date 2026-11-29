package hu.nye.progtech.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BoardTest {

    private Board board;

    // Minden teszt előtt létrehozunk egy üres táblát.
    @BeforeEach
    void setUp() {
        board = new Board(6, 12);
    }

    // A tábla méretének ellenőrzése.
    @Test
    void testBoardShouldHaveCorrectDimensions() {

        assertEquals(6, board.getRows());
        assertEquals(12, board.getColumns());
    }

    // Nulla sorral nem hozható létre tábla.
    @Test
    void testBoardShouldRejectZeroRows() {

        assertThrows(IllegalArgumentException.class,
                () -> new Board(0, 12));
    }

    // Nulla oszloppal nem hozható létre tábla.
    @Test
    void testBoardShouldRejectZeroColumns() {

        assertThrows(IllegalArgumentException.class,
                () -> new Board(6, 0));
    }

    // Negatív mérettel nem hozható létre tábla.
    @Test
    void testBoardShouldRejectNegativeDimensions() {

        assertThrows(IllegalArgumentException.class,
                () -> new Board(-6, -12));
    }

    // Az új tábla nem tartalmaz járműveket.
    @Test
    void testNewBoardShouldBeEmpty() {

        assertTrue(board.getVehicles().isEmpty());
    }

    // Táblán belüli koordináták ellenőrzése.
    @Test
    void testPositionShouldBeInsideBoard() {

        assertTrue(board.isInside(0, 0));
        assertTrue(board.isInside(5, 11));
        assertTrue(board.isInside(3, 6));
    }

    // Táblán kívüli koordináták ellenőrzése.
    @Test
    void testPositionShouldBeOutsideBoard() {

        assertFalse(board.isInside(-1, 0));
        assertFalse(board.isInside(0, -1));
        assertFalse(board.isInside(6, 0));
        assertFalse(board.isInside(0, 12));
    }

    // Vízszintes jármű hozzáadásának ellenőrzése.
    @Test
    void testBoardShouldAddHorizontalVehicle() {

        Vehicle vehicle = new Vehicle(
                'A', 2, Orientation.HORIZONTAL,
                new Position(1, 1));

        board.addVehicle(vehicle);

        assertEquals(1, board.getVehicles().size());
        assertSame(vehicle, board.findVehicle('A'));
    }

    // Függőleges jármű hozzáadásának ellenőrzése.
    @Test
    void testBoardShouldAddVerticalVehicle() {

        Vehicle vehicle = new Vehicle(
                'C', 3, Orientation.VERTICAL,
                new Position(0, 5));

        board.addVehicle(vehicle);

        assertEquals(1, board.getVehicles().size());
        assertSame(vehicle, board.findVehicle('C'));
    }

    // Nem létező jármű keresésekor null értéket kapunk.
    @Test
    void testMissingVehicleShouldReturnNull() {

        assertNull(board.findVehicle('Z'));
    }

    // Azonos azonosítójú járművek nem adhatók hozzá.
    @Test
    void testBoardShouldRejectDuplicateVehicleId() {

        board.addVehicle(new Vehicle(
                'A', 2, Orientation.HORIZONTAL,
                new Position(1, 1)));

        Vehicle duplicate = new Vehicle(
                'A', 2, Orientation.HORIZONTAL,
                new Position(3, 3));

        assertThrows(IllegalArgumentException.class,
                () -> board.addVehicle(duplicate));
    }

    // Két jármű nem fedheti át egymást.
    @Test
    void testBoardShouldRejectOverlappingVehicles() {

        board.addVehicle(new Vehicle(
                'A', 2, Orientation.HORIZONTAL,
                new Position(1, 1)));

        Vehicle overlapping = new Vehicle(
                'C', 3, Orientation.VERTICAL,
                new Position(0, 2));

        assertThrows(IllegalArgumentException.class,
                () -> board.addVehicle(overlapping));
    }

    // Vízszintes jármű nem lóghat ki a tábláról.
    @Test
    void testBoardShouldRejectHorizontalVehicleOutsideBoard() {

        Vehicle vehicle = new Vehicle(
                'A', 2, Orientation.HORIZONTAL,
                new Position(1, 11));

        assertThrows(IllegalArgumentException.class,
                () -> board.addVehicle(vehicle));
    }

    // Függőleges jármű nem lóghat ki a tábláról.
    @Test
    void testBoardShouldRejectVerticalVehicleOutsideBoard() {

        Vehicle vehicle = new Vehicle(
                'C', 3, Orientation.VERTICAL,
                new Position(5, 5));

        assertThrows(IllegalArgumentException.class,
                () -> board.addVehicle(vehicle));
    }

    // Null érték nem adható hozzá járműként.
    @Test
    void testBoardShouldRejectNullVehicle() {

        assertThrows(IllegalArgumentException.class,
                () -> board.addVehicle(null));
    }

    // Nulla hosszúságú jármű nem helyezhető el.
    @Test
    void testBoardShouldRejectZeroLengthVehicle() {

        assertThrows(IllegalArgumentException.class, () -> {

            Vehicle vehicle = new Vehicle(
                    'A', 0, Orientation.HORIZONTAL,
                    new Position(1, 1));

            board.addVehicle(vehicle);
        });
    }

    // Hiányzó pozícióval nem adható hozzá jármű.
    @Test
    void testBoardShouldRejectNullPosition() {

        assertThrows(IllegalArgumentException.class, () -> {

            Vehicle vehicle = new Vehicle(
                    'A', 2, Orientation.HORIZONTAL, null);

            board.addVehicle(vehicle);
        });
    }

    // Hiányzó orientációval nem adható hozzá jármű.
    @Test
    void testBoardShouldRejectNullOrientation() {

        assertThrows(IllegalArgumentException.class, () -> {

            Vehicle vehicle = new Vehicle(
                    'A', 2, null, new Position(1, 1));

            board.addVehicle(vehicle);
        });
    }

    // A pont karakter az üres mezőt jelöli,
    // ezért nem használható járműazonosítóként.
    @Test
    void testBoardShouldRejectEmptyCellAsVehicleId() {

        assertThrows(IllegalArgumentException.class, () -> {

            Vehicle vehicle = new Vehicle(
                    '.', 2, Orientation.HORIZONTAL,
                    new Position(1, 1));

            board.addVehicle(vehicle);
        });
    }

    // Létező jármű eltávolításának ellenőrzése.
    @Test
    void testBoardShouldRemoveExistingVehicle() {

        board.addVehicle(new Vehicle(
                'A', 2, Orientation.HORIZONTAL,
                new Position(1, 1)));

        assertTrue(board.removeVehicle('A'));
        assertNull(board.findVehicle('A'));
        assertTrue(board.getVehicles().isEmpty());
    }

    // Nem létező jármű nem távolítható el.
    @Test
    void testBoardShouldNotRemoveMissingVehicle() {

        assertFalse(board.removeVehicle('Z'));
    }

    // Az üres tábla minden mezője pont karakter.
    @Test
    void testEmptyGridShouldContainOnlyDots() {

        char[][] grid = board.createGrid();

        for (int row = 0; row < board.getRows(); row++) {

            for (int column = 0;
                 column < board.getColumns(); column++) {

                assertEquals('.', grid[row][column]);
            }
        }
    }

    // A vízszintes jármű megfelelő megjelenítése.
    @Test
    void testGridShouldDisplayHorizontalVehicle() {

        board.addVehicle(new Vehicle(
                'A', 2, Orientation.HORIZONTAL,
                new Position(1, 1)));

        char[][] grid = board.createGrid();

        assertEquals('A', grid[1][1]);
        assertEquals('A', grid[1][2]);
        assertEquals('.', grid[1][3]);
    }

    // A függőleges jármű megfelelő megjelenítése.
    @Test
    void testGridShouldDisplayVerticalVehicle() {

        board.addVehicle(new Vehicle(
                'C', 3, Orientation.VERTICAL,
                new Position(0, 5)));

        char[][] grid = board.createGrid();

        assertEquals('C', grid[0][5]);
        assertEquals('C', grid[1][5]);
        assertEquals('C', grid[2][5]);
        assertEquals('.', grid[3][5]);
    }

    // A visszaadott lista módosítása nem törölheti
    // a tábla eredeti járműveit.
    @Test
    void testVehicleListShouldBeIndependent() {

        board.addVehicle(new Vehicle(
                'A', 2, Orientation.HORIZONTAL,
                new Position(1, 1)));

        board.getVehicles().clear();

        assertEquals(1, board.getVehicles().size());
        assertNotNull(board.findVehicle('A'));
    }
}