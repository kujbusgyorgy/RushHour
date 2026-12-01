package hu.nye.progtech.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Move;
import hu.nye.progtech.model.Position;
import hu.nye.progtech.service.BoardFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ConsoleUiTest {

  private ConsoleUi consoleUi;
  private Board board;

  // Minden teszt előtt létrehozzuk a felületet és a pályát.
  @BeforeEach
  void setUp() {
    consoleUi = new ConsoleUi();
    board = new BoardFactory().createDefaultBoard();
  }

  // Az első mező koordinátájának ellenőrzése.
  @Test
  void testShouldParseFirstCoordinate() {

    Position position = consoleUi.parseCoordinate("a1", board);

    assertEquals(0, position.getRow());
    assertEquals(0, position.getColumn());
  }

  // Egy köztes mező koordinátájának ellenőrzése.
  @Test
  void testShouldParseCoordinate() {

    Position position = consoleUi.parseCoordinate("c3", board);

    assertEquals(2, position.getRow());
    assertEquals(2, position.getColumn());
  }

  // Az utolsó mező koordinátájának ellenőrzése.
  @Test
  void testShouldParseLastCoordinate() {

    Position position = consoleUi.parseCoordinate("l6", board);

    assertEquals(5, position.getRow());
    assertEquals(11, position.getColumn());
  }

  // A nagybetűs koordinátákat is elfogadjuk.
  @Test
  void testShouldAcceptUppercaseCoordinate() {

    Position position = consoleUi.parseCoordinate("B2", board);

    assertEquals(1, position.getRow());
    assertEquals(1, position.getColumn());
  }

  // A felesleges szóközök nem okozhatnak hibát.
  @Test
  void testShouldAcceptWhitespace() {

    Position position = consoleUi.parseCoordinate("  b2  ", board);

    assertEquals(1, position.getRow());
    assertEquals(1, position.getColumn());
  }

  // Több számjegyből álló sorszám ellenőrzése.
  @Test
  void testShouldParseMultiDigitRow() {

    Board largerBoard = new Board(12, 12);

    Position position =
        consoleUi.parseCoordinate("c10", largerBoard);

    assertEquals(9, position.getRow());
    assertEquals(2, position.getColumn());
  }

  // Hiányzó koordináta elutasítása.
  @Test
  void testShouldRejectNullCoordinate() {

    assertThrows(IllegalArgumentException.class,
        () -> consoleUi.parseCoordinate(null, board));
  }

  // Üres koordináta elutasítása.
  @Test
  void testShouldRejectEmptyCoordinate() {

    assertThrows(IllegalArgumentException.class,
        () -> consoleUi.parseCoordinate("", board));
  }

  // Hibás koordinátaformátum elutasítása.
  @Test
  void testShouldRejectInvalidCoordinateFormat() {

    assertThrows(IllegalArgumentException.class,
        () -> consoleUi.parseCoordinate("2b", board));
  }

  // Nulla nem lehet érvényes sorszám.
  @Test
  void testShouldRejectZeroRow() {

    assertThrows(IllegalArgumentException.class,
        () -> consoleUi.parseCoordinate("b0", board));
  }

  // Negatív sorszám elutasítása.
  @Test
  void testShouldRejectNegativeRow() {

    assertThrows(IllegalArgumentException.class,
        () -> consoleUi.parseCoordinate("b-2", board));
  }

  // Táblán kívüli oszlop elutasítása.
  @Test
  void testShouldRejectOutsideColumn() {

    assertThrows(IllegalArgumentException.class,
        () -> consoleUi.parseCoordinate("z2", board));
  }

  // Táblán kívüli sor elutasítása.
  @Test
  void testShouldRejectOutsideRow() {

    assertThrows(IllegalArgumentException.class,
        () -> consoleUi.parseCoordinate("b7", board));
  }

  // Túl nagy sorszám elutasítása.
  @Test
  void testShouldRejectTooLargeRowNumber() {

    assertThrows(IllegalArgumentException.class,
        () -> consoleUi.parseCoordinate(
            "b999999999999999999", board));
  }

  // Vízszintes jármű jobbra mozgatásának feldolgozása.
  @Test
  void testShouldParseMoveRight() {

    Move move = consoleUi.parseMove("b2 d2", board);

    assertEquals('A', move.getVehicleId());
    assertEquals(2, move.getDistance());
  }

  // Vízszintes jármű balra mozgatásának feldolgozása.
  @Test
  void testShouldParseMoveLeft() {

    Move move = consoleUi.parseMove("b2 a2", board);

    assertEquals('A', move.getVehicleId());
    assertEquals(-1, move.getDistance());
  }

  // Függőleges jármű lefelé mozgatásának feldolgozása.
  @Test
  void testShouldParseMoveDown() {

    Move move = consoleUi.parseMove("f1 f3", board);

    assertEquals('C', move.getVehicleId());
    assertEquals(2, move.getDistance());
  }

  // Függőleges jármű felfelé mozgatásának feldolgozása.
  @Test
  void testShouldParseMoveUp() {

    Move move = consoleUi.parseMove("e4 e3", board);

    assertEquals('D', move.getVehicleId());
    assertEquals(-1, move.getDistance());
  }

  // A jármű bármelyik mezője kiválasztható.
  @Test
  void testShouldAcceptAnyVehicleCell() {

    Move move = consoleUi.parseMove("c2 e2", board);

    assertEquals('A', move.getVehicleId());
    assertEquals(2, move.getDistance());
  }

  // Nagybetűs koordináták használata mozgatásnál.
  @Test
  void testShouldAcceptUppercaseMove() {

    Move move = consoleUi.parseMove("B2 D2", board);

    assertEquals('A', move.getVehicleId());
    assertEquals(2, move.getDistance());
  }

  // Több szóközt is elfogadunk a koordináták között.
  @Test
  void testShouldAcceptMultipleSpaces() {

    Move move = consoleUi.parseMove("  b2   d2  ", board);

    assertEquals('A', move.getVehicleId());
    assertEquals(2, move.getDistance());
  }

  // Hiányzó parancs elutasítása.
  @Test
  void testShouldRejectNullMove() {

    assertThrows(IllegalArgumentException.class,
        () -> consoleUi.parseMove(null, board));
  }

  // Üres parancs elutasítása.
  @Test
  void testShouldRejectEmptyMove() {

    assertThrows(IllegalArgumentException.class,
        () -> consoleUi.parseMove("   ", board));
  }

  // Egyetlen koordináta nem elegendő.
  @Test
  void testShouldRejectMissingTarget() {

    assertThrows(IllegalArgumentException.class,
        () -> consoleUi.parseMove("b2", board));
  }

  // Három koordináta megadása szabálytalan.
  @Test
  void testShouldRejectTooManyCoordinates() {

    assertThrows(IllegalArgumentException.class,
        () -> consoleUi.parseMove("b2 d2 e2", board));
  }

  // Üres mezőről nem lehet járművet mozgatni.
  @Test
  void testShouldRejectEmptyStartingCell() {

    assertThrows(IllegalArgumentException.class,
        () -> consoleUi.parseMove("d1 e1", board));
  }

  // Azonos kezdő- és célmező elutasítása.
  @Test
  void testShouldRejectZeroDistance() {

    assertThrows(IllegalArgumentException.class,
        () -> consoleUi.parseMove("b2 b2", board));
  }

  // Átlós mozgatás elutasítása.
  @Test
  void testShouldRejectDiagonalMove() {

    assertThrows(IllegalArgumentException.class,
        () -> consoleUi.parseMove("b2 d4", board));
  }

  // Vízszintes jármű nem mozoghat függőlegesen.
  @Test
  void testShouldRejectVerticalMoveForHorizontalVehicle() {

    assertThrows(IllegalArgumentException.class,
        () -> consoleUi.parseMove("b2 b3", board));
  }

  // Függőleges jármű nem mozoghat vízszintesen.
  @Test
  void testShouldRejectHorizontalMoveForVerticalVehicle() {

    assertThrows(IllegalArgumentException.class,
        () -> consoleUi.parseMove("f1 g1", board));
  }

  // Táblán kívüli célmező elutasítása.
  @Test
  void testShouldRejectOutsideTarget() {

    assertThrows(IllegalArgumentException.class,
        () -> consoleUi.parseMove("b2 z2", board));
  }

  // A régi, járműazonosítós formátum elutasítása.
  @Test
  void testShouldRejectOldMoveFormat() {

    assertThrows(IllegalArgumentException.class,
        () -> consoleUi.parseMove("A 2", board));
  }

  // Ellenőrizzük a hibás koordináta hibaüzenetét.
  @Test
  void testShouldReturnClearErrorMessage() {

    IllegalArgumentException exception = assertThrows(
        IllegalArgumentException.class,
        () -> consoleUi.parseCoordinate("z99", board));

    assertEquals(
        "A koordinata a tablan kivul van!",
        exception.getMessage());
  }
}