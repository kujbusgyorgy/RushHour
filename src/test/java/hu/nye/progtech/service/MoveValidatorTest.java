package hu.nye.progtech.service;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Move;
import hu.nye.progtech.model.Orientation;
import hu.nye.progtech.model.Position;
import hu.nye.progtech.model.Vehicle;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MoveValidatorTest {

    private Board board;
    private MoveValidator moveValidator;

    // Minden teszt előtt létrehozunk egy új táblát.
    @BeforeEach
    void setUp() {
        board = new Board(6, 12);
        moveValidator = new MoveValidator();

        // Vízszintes céljármű.
        board.addVehicle(new Vehicle(
                'A', 2, Orientation.HORIZONTAL,
                new Position(1, 1)));

        // Függőleges akadályjármű.
        board.addVehicle(new Vehicle(
                'C', 3, Orientation.VERTICAL,
                new Position(0, 5)));
    }

    // Szabályos jobbra mozgás ellenőrzése.
    @Test
    void testMoveShouldBeValidWhenMovingRight() {
        assertTrue(moveValidator.isValidMove(
                board, new Move('A', 2)));
    }

    // Szabályos balra mozgás ellenőrzése.
    @Test
    void testMoveShouldBeValidWhenMovingLeft() {
        assertTrue(moveValidator.isValidMove(
                board, new Move('A', -1)));
    }

    // Szabályos lefelé mozgás ellenőrzése.
    @Test
    void testMoveShouldBeValidWhenMovingDown() {
        assertTrue(moveValidator.isValidMove(
                board, new Move('C', 2)));
    }

    // Szabályos felfelé mozgás ellenőrzése.
    @Test
    void testMoveShouldBeValidWhenMovingUp() {

        board.addVehicle(new Vehicle(
                'D', 2, Orientation.VERTICAL,
                new Position(3, 8)));

        assertTrue(moveValidator.isValidMove(
                board, new Move('D', -2)));
    }

    // Nulla távolság nem számít érvényes lépésnek.
    @Test
    void testMoveShouldBeInvalidWhenDistanceIsZero() {
        assertFalse(moveValidator.isValidMove(
                board, new Move('A', 0)));
    }

    // Nem létező jármű ellenőrzése.
    @Test
    void testMoveShouldBeInvalidWhenVehicleDoesNotExist() {
        assertFalse(moveValidator.isValidMove(
                board, new Move('Z', 1)));
    }

    // Jobb oldali pályahatár ellenőrzése.
    @Test
    void testMoveShouldBeInvalidWhenOutsideRightBoundary() {
        assertFalse(moveValidator.isValidMove(
                board, new Move('A', 20)));
    }

    // Bal oldali pályahatár ellenőrzése.
    @Test
    void testMoveShouldBeInvalidWhenOutsideLeftBoundary() {
        assertFalse(moveValidator.isValidMove(
                board, new Move('A', -2)));
    }

    // Felső pályahatár ellenőrzése.
    @Test
    void testMoveShouldBeInvalidWhenOutsideTopBoundary() {
        assertFalse(moveValidator.isValidMove(
                board, new Move('C', -1)));
    }

    // Alsó pályahatár ellenőrzése.
    @Test
    void testMoveShouldBeInvalidWhenOutsideBottomBoundary() {
        assertFalse(moveValidator.isValidMove(
                board, new Move('C', 4)));
    }

    // Másik járművel való ütközés ellenőrzése.
    @Test
    void testMoveShouldBeInvalidWhenVehicleBlocksPath() {
        assertFalse(moveValidator.isValidMove(
                board, new Move('A', 3)));
    }

    // Másik jármű átugrásának megakadályozása.
    @Test
    void testMoveShouldBeInvalidWhenJumpingOverVehicle() {
        assertFalse(moveValidator.isValidMove(
                board, new Move('A', 6)));
    }
}