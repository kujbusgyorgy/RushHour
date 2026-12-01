package hu.nye.progtech.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Move;
import hu.nye.progtech.model.Orientation;
import hu.nye.progtech.model.Position;
import hu.nye.progtech.model.Vehicle;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MoveServiceTest {

  private Board board;
  private MoveValidator moveValidator;
  private MoveService moveService;

  // Minden teszt előtt előkészítjük a táblát.
  @BeforeEach
  void setUp() {

    board = new Board(6, 12);

    // A MoveValidator helyettesítése Mockito segítségével.
    moveValidator = mock(MoveValidator.class);

    // A helyettesített objektum átadása a szolgáltatásnak.
    moveService = new MoveService(moveValidator);

    // Vízszintes jármű hozzáadása.
    board.addVehicle(new Vehicle(
        'A', 2, Orientation.HORIZONTAL,
        new Position(1, 1)));

    // Függőleges jármű hozzáadása.
    board.addVehicle(new Vehicle(
        'C', 3, Orientation.VERTICAL,
        new Position(1, 5)));
  }

  // Jobbra történő mozgás ellenőrzése.
  @Test
  void testMoveVehicleShouldMoveRight() {

    Move move = new Move('A', 2);

    // A validátor érvényesnek tekinti a lépést.
    when(moveValidator.isValidMove(board, move))
        .thenReturn(true);

    assertTrue(moveService.moveVehicle(board, move));

    Vehicle vehicle = board.findVehicle('A');

    assertEquals(1, vehicle.getPosition().getRow());
    assertEquals(3, vehicle.getPosition().getColumn());

    // Ellenőrizzük, hogy a validátor meghívása megtörtént.
    verify(moveValidator).isValidMove(board, move);
  }

  // Balra történő mozgás ellenőrzése.
  @Test
  void testMoveVehicleShouldMoveLeft() {

    Move move = new Move('A', -1);

    when(moveValidator.isValidMove(board, move))
        .thenReturn(true);

    assertTrue(moveService.moveVehicle(board, move));

    Vehicle vehicle = board.findVehicle('A');

    assertEquals(1, vehicle.getPosition().getRow());
    assertEquals(0, vehicle.getPosition().getColumn());
  }

  // Lefelé történő mozgás ellenőrzése.
  @Test
  void testMoveVehicleShouldMoveDown() {

    Move move = new Move('C', 2);

    when(moveValidator.isValidMove(board, move))
        .thenReturn(true);

    assertTrue(moveService.moveVehicle(board, move));

    Vehicle vehicle = board.findVehicle('C');

    assertEquals(3, vehicle.getPosition().getRow());
    assertEquals(5, vehicle.getPosition().getColumn());
  }

  // Felfelé történő mozgás ellenőrzése.
  @Test
  void testMoveVehicleShouldMoveUp() {

    Move move = new Move('C', -1);

    when(moveValidator.isValidMove(board, move))
        .thenReturn(true);

    assertTrue(moveService.moveVehicle(board, move));

    Vehicle vehicle = board.findVehicle('C');

    assertEquals(0, vehicle.getPosition().getRow());
    assertEquals(5, vehicle.getPosition().getColumn());
  }

  // Szabálytalan lépés esetén a pozíció nem változhat.
  @Test
  void testMoveVehicleShouldRejectInvalidMove() {

    Move move = new Move('A', 100);

    when(moveValidator.isValidMove(board, move))
        .thenReturn(false);

    assertFalse(moveService.moveVehicle(board, move));

    Vehicle vehicle = board.findVehicle('A');

    assertEquals(1, vehicle.getPosition().getRow());
    assertEquals(1, vehicle.getPosition().getColumn());

    verify(moveValidator).isValidMove(board, move);
  }

  // Az alapértelmezett konstruktor működésének ellenőrzése.
  @Test
  void testDefaultConstructorShouldWork() {

    MoveService service = new MoveService();

    assertTrue(service.moveVehicle(
        board, new Move('A', 1)));

    assertEquals(2, board.findVehicle('A')
        .getPosition().getColumn());
  }

  // Ellenőrizzük, hogy mozgatáskor új objektum jön létre.
  @Test
  void testMoveVehicleShouldCreateNewInstance() {

    // Eltároljuk az eredeti járműobjektumot.
    Vehicle originalVehicle = board.findVehicle('A');

    Move move = new Move('A', 2);

    when(moveValidator.isValidMove(board, move))
        .thenReturn(true);

    assertTrue(moveService.moveVehicle(board, move));

    // Lekérjük a mozgatás után létrejött járműobjektumot.
    Vehicle newVehicle = board.findVehicle('A');

    // A két objektum nem lehet ugyanaz a példány.
    assertNotSame(originalVehicle, newVehicle);

    // Ellenőrizzük az új jármű pozícióját.
    assertEquals(1, newVehicle.getPosition().getRow());
    assertEquals(3, newVehicle.getPosition().getColumn());
  }

  // Ellenőrizzük, hogy az eredeti jármű változatlan marad.
  @Test
  void testOriginalVehicleShouldRemainUnchanged() {

    Vehicle originalVehicle = board.findVehicle('A');

    Move move = new Move('A', 2);

    when(moveValidator.isValidMove(board, move))
        .thenReturn(true);

    assertTrue(moveService.moveVehicle(board, move));

    Vehicle newVehicle = board.findVehicle('A');

    // Az eredeti jármű pozíciója nem változhat.
    assertEquals(1, originalVehicle.getPosition().getRow());
    assertEquals(1, originalVehicle.getPosition().getColumn());

    // Az új jármű már az új pozícióval rendelkezik.
    assertEquals(1, newVehicle.getPosition().getRow());
    assertEquals(3, newVehicle.getPosition().getColumn());

    // A jármű többi tulajdonsága változatlan marad.
    assertEquals(originalVehicle.getId(), newVehicle.getId());
    assertEquals(originalVehicle.getLength(), newVehicle.getLength());
    assertEquals(originalVehicle.getOrientation(),
        newVehicle.getOrientation());
  }

  // Szabálytalan lépés esetén nem jöhet létre csere.
  @Test
  void testInvalidMoveShouldKeepOriginalInstance() {

    Vehicle originalVehicle = board.findVehicle('A');

    Move move = new Move('A', 100);

    when(moveValidator.isValidMove(board, move))
        .thenReturn(false);

    assertFalse(moveService.moveVehicle(board, move));

    // A táblán továbbra is az eredeti objektum található.
    assertSame(originalVehicle, board.findVehicle('A'));
  }
}