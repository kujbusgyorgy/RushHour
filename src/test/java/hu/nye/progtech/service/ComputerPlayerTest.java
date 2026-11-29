package hu.nye.progtech.service;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Move;
import hu.nye.progtech.model.Orientation;
import hu.nye.progtech.model.Position;
import hu.nye.progtech.model.Vehicle;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ComputerPlayerTest {

    private Board board;
    private ComputerPlayer computerPlayer;
    private MoveValidator moveValidator;

    // Minden teszt előtt létrehozzuk a szükséges objektumokat.
    @BeforeEach
    void setUp() {

        board = new Board(6, 12);
        moveValidator = new MoveValidator();

        // Rögzített kezdőértékkel ismételhetővé tesszük
        // a véletlenszerű választást.
        computerPlayer = new ComputerPlayer(
                moveValidator, new Random(42));
    }

    // Vízszintes jármű lehetséges lépéseinek ellenőrzése.
    @Test
    void testHorizontalVehicleShouldHavePossibleMoves() {

        Vehicle vehicle = new Vehicle(
                'A', 2, Orientation.HORIZONTAL,
                new Position(1, 1));

        board.addVehicle(vehicle);

        List<Move> moves =
                computerPlayer.getPossibleMoves(board, vehicle);

        assertEquals(10, moves.size());

        assertTrue(moves.contains(new Move('A', -1)));
        assertTrue(moves.contains(new Move('A', 2)));

        assertFalse(moves.contains(new Move('A', 0)));
        assertFalse(moves.contains(new Move('A', 10)));
    }

    // Függőleges jármű lehetséges lépéseinek ellenőrzése.
    @Test
    void testVerticalVehicleShouldHavePossibleMoves() {

        Vehicle vehicle = new Vehicle(
                'C', 3, Orientation.VERTICAL,
                new Position(1, 5));

        board.addVehicle(vehicle);

        List<Move> moves =
                computerPlayer.getPossibleMoves(board, vehicle);

        assertEquals(3, moves.size());

        assertTrue(moves.contains(new Move('C', -1)));
        assertTrue(moves.contains(new Move('C', 1)));
        assertTrue(moves.contains(new Move('C', 2)));
    }

    // Akadályozott jármű nem tud mozogni.
    @Test
    void testBlockedVehicleShouldHaveNoPossibleMoves() {

        Vehicle vehicle = new Vehicle(
                'A', 2, Orientation.HORIZONTAL,
                new Position(0, 0));

        board.addVehicle(vehicle);

        board.addVehicle(new Vehicle(
                'C', 2, Orientation.VERTICAL,
                new Position(0, 2)));

        List<Move> moves =
                computerPlayer.getPossibleMoves(board, vehicle);

        assertTrue(moves.isEmpty());
    }

    // A számítógép csak szabályos lépést választhat.
    @Test
    void testComputerShouldChooseValidMove() {

        board.addVehicle(new Vehicle(
                'B', 2, Orientation.HORIZONTAL,
                new Position(4, 8)));

        Move move = computerPlayer.chooseMove(board);

        assertNotNull(move);
        assertTrue(moveValidator.isValidMove(board, move));
    }

    // Több jármű esetén is szabályos lépést kell választania.
    @Test
    void testComputerShouldChooseMoveFromMultipleVehicles() {

        board.addVehicle(new Vehicle(
                'A', 2, Orientation.HORIZONTAL,
                new Position(1, 1)));

        board.addVehicle(new Vehicle(
                'B', 2, Orientation.HORIZONTAL,
                new Position(4, 8)));

        board.addVehicle(new Vehicle(
                'C', 3, Orientation.VERTICAL,
                new Position(0, 5)));

        Move move = computerPlayer.chooseMove(board);

        assertNotNull(move);
        assertTrue(moveValidator.isValidMove(board, move));
    }

    // Üres táblán nincs választható lépés.
    @Test
    void testEmptyBoardShouldReturnNull() {

        assertNull(computerPlayer.chooseMove(board));
    }

    // Teljesen megtelt táblán egyik jármű sem mozgatható.
    @Test
    void testBlockedBoardShouldReturnNull() {

        Board fullBoard = new Board(2, 2);

        fullBoard.addVehicle(new Vehicle(
                'A', 2, Orientation.HORIZONTAL,
                new Position(0, 0)));

        fullBoard.addVehicle(new Vehicle(
                'B', 2, Orientation.HORIZONTAL,
                new Position(1, 0)));

        assertNull(computerPlayer.chooseMove(fullBoard));
    }

    // Mozgásképtelen jármű esetén másik járművet választ.
    @Test
    void testComputerShouldSkipBlockedVehicle() {

        Random random = mock(Random.class);

        // Mindig a lista első elemét választjuk.
        when(random.nextInt(anyInt())).thenReturn(0);

        ComputerPlayer player =
                new ComputerPlayer(moveValidator, random);

        // Az A jármű nem tud mozogni.
        board.addVehicle(new Vehicle(
                'A', 2, Orientation.HORIZONTAL,
                new Position(0, 0)));

        // A C jármű akadályozza az A járművet,
        // de maga képes lefelé mozogni.
        board.addVehicle(new Vehicle(
                'C', 2, Orientation.VERTICAL,
                new Position(0, 2)));

        Move move = player.chooseMove(board);

        assertNotNull(move);
        assertEquals('C', move.getVehicleId());
        assertTrue(moveValidator.isValidMove(board, move));
    }

    // Az alapértelmezett konstruktor ellenőrzése.
    @Test
    void testDefaultConstructorShouldWork() {

        ComputerPlayer player = new ComputerPlayer();

        board.addVehicle(new Vehicle(
                'B', 2, Orientation.HORIZONTAL,
                new Position(4, 8)));

        Move move = player.chooseMove(board);

        assertNotNull(move);
        assertTrue(moveValidator.isValidMove(board, move));
    }
}