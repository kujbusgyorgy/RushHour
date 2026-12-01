package hu.nye.progtech.persistence;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Orientation;
import hu.nye.progtech.service.BoardFactory;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BoardFileManagerTest {

  private BoardFileManager fileManager;

  // Ideiglenes mappa a tesztfájlok számára.
  @TempDir
  Path tempDir;

  // Minden teszt előtt létrehozzuk a fájlkezelőt.
  @BeforeEach
  void setUp() {
    fileManager = new BoardFileManager();
  }

  // Segédmetódus egy ideiglenes pályafájl létrehozásához.
  private Path createBoardFile(String... rows)
      throws IOException {

    Path file = tempDir.resolve("testboard.txt");

    Files.write(file, List.of(rows));

    return file;
  }

  // Szabályos pálya betöltésének ellenőrzése.
  @Test
  void testShouldLoadValidBoard() throws IOException {

    Path file = createBoardFile(
        "GGG..C....F.",
        ".AA..C....F.",
        "..JJ.C.E....",
        "HH..D..E....",
        "....D..EBB..",
        "........III."
    );

    Board board = fileManager.loadBoard(file.toString());

    assertNotNull(board);
    assertEquals(6, board.getRows());
    assertEquals(12, board.getColumns());
    assertEquals(10, board.getVehicles().size());
  }

  // Vízszintes jármű felismerésének ellenőrzése.
  @Test
  void testShouldLoadHorizontalVehicle() throws IOException {

    Path file = createBoardFile(
        "AA....",
        "......",
        "....BB"
    );

    Board board = fileManager.loadBoard(file.toString());

    assertEquals(Orientation.HORIZONTAL,
        board.findVehicle('A').getOrientation());

    assertEquals(2, board.findVehicle('A').getLength());
  }

  // Függőleges jármű felismerésének ellenőrzése.
  @Test
  void testShouldLoadVerticalVehicle() throws IOException {

    Path file = createBoardFile(
        "AA.C..",
        "...C..",
        "...C..",
        "....BB"
    );

    Board board = fileManager.loadBoard(file.toString());

    assertEquals(Orientation.VERTICAL,
        board.findVehicle('C').getOrientation());

    assertEquals(3, board.findVehicle('C').getLength());
  }

  // Ellenőrizzük, hogy a mentés létrehozza-e a fájlt.
  @Test
  void testShouldCreateSaveFile() throws IOException {

    Board board = new BoardFactory().createDefaultBoard();

    Path file = tempDir.resolve("save.txt");

    fileManager.saveBoard(board, file.toString());

    assertTrue(Files.exists(file));
  }

  // Ellenőrizzük a mentett fájl tartalmát.
  @Test
  void testShouldSaveCorrectBoardContent() throws IOException {

    Board board = new BoardFactory().createDefaultBoard();

    Path file = tempDir.resolve("save.txt");

    fileManager.saveBoard(board, file.toString());

    List<String> lines = Files.readAllLines(file);

    assertEquals(6, lines.size());
    assertEquals("GGG..C....F.", lines.get(0));
    assertEquals(".AA..C....F.", lines.get(1));
    assertEquals("........III.", lines.get(5));
  }

  // A mentett és visszatöltött pályának egyeznie kell.
  @Test
  void testSavedAndLoadedBoardShouldBeEqual()
      throws IOException {

    Board original = new BoardFactory().createDefaultBoard();

    Path file = tempDir.resolve("save.txt");

    fileManager.saveBoard(original, file.toString());

    Board loaded = fileManager.loadBoard(file.toString());

    char[][] originalGrid = original.createGrid();
    char[][] loadedGrid = loaded.createGrid();

    assertEquals(original.getRows(), loaded.getRows());
    assertEquals(original.getColumns(), loaded.getColumns());

    for (int row = 0; row < original.getRows(); row++) {

      assertArrayEquals(
          originalGrid[row],
          loadedGrid[row]);
    }
  }

  // Nem létező fájl esetén kivételt várunk.
  @Test
  void testShouldRejectMissingFile() {

    Path file = tempDir.resolve("missing.txt");

    assertThrows(IOException.class,
        () -> fileManager.loadBoard(file.toString()));
  }

  // Üres fájl nem tartalmaz érvényes pályát.
  @Test
  void testShouldRejectEmptyFile() throws IOException {

    Path file = tempDir.resolve("empty.txt");

    Files.createFile(file);

    assertThrows(IOException.class,
        () -> fileManager.loadBoard(file.toString()));
  }

  // A pálya sorainak azonos hosszúságúnak kell lenniük.
  @Test
  void testShouldRejectDifferentRowLengths()
      throws IOException {

    Path file = createBoardFile(
        "AA....",
        "....",
        "....BB"
    );

    assertThrows(IOException.class,
        () -> fileManager.loadBoard(file.toString()));
  }

  // Szabálytalan karakter nem szerepelhet a pályán.
  @Test
  void testShouldRejectInvalidCharacter() throws IOException {

    Path file = createBoardFile(
        "AA....",
        "..#...",
        "....BB"
    );

    assertThrows(IOException.class,
        () -> fileManager.loadBoard(file.toString()));
  }

  // Egyetlen mezőből álló jármű nem érvényes.
  @Test
  void testShouldRejectSingleCellVehicle()
      throws IOException {

    Path file = createBoardFile(
        "AA....",
        "..C...",
        "....BB"
    );

    assertThrows(IOException.class,
        () -> fileManager.loadBoard(file.toString()));
  }

  // Egy jármű nem állhat egymástól elszakadt részekből.
  @Test
  void testShouldRejectDisconnectedVehicle()
      throws IOException {

    Path file = createBoardFile(
        "AA....",
        "CC..CC",
        "....BB"
    );

    assertThrows(IOException.class,
        () -> fileManager.loadBoard(file.toString()));
  }

  // L alakú jármű nem helyezhető el a pályán.
  @Test
  void testShouldRejectInvalidVehicleShape()
      throws IOException {

    Path file = createBoardFile(
        "AA....",
        "..CC..",
        "..C.BB"
    );

    assertThrows(IOException.class,
        () -> fileManager.loadBoard(file.toString()));
  }

  // Az emberi játékos céljárműve kötelező.
  @Test
  void testShouldRejectMissingHumanVehicle()
      throws IOException {

    Path file = createBoardFile(
        "......",
        "......",
        "....BB"
    );

    assertThrows(IOException.class,
        () -> fileManager.loadBoard(file.toString()));
  }

  // A számítógép céljárműve kötelező.
  @Test
  void testShouldRejectMissingComputerVehicle()
      throws IOException {

    Path file = createBoardFile(
        "AA....",
        "......",
        "......"
    );

    assertThrows(IOException.class,
        () -> fileManager.loadBoard(file.toString()));
  }

  // A céljárműveknek vízszintesnek kell lenniük.
  @Test
  void testShouldRejectVerticalHumanVehicle()
      throws IOException {

    Path file = createBoardFile(
        "A.....",
        "A.....",
        "....BB"
    );

    assertThrows(IOException.class,
        () -> fileManager.loadBoard(file.toString()));
  }

  // A számítógép céljárműve sem lehet függőleges.
  @Test
  void testShouldRejectVerticalComputerVehicle()
      throws IOException {

    Path file = createBoardFile(
        "AA...B",
        ".....B",
        "......"
    );

    assertThrows(IOException.class,
        () -> fileManager.loadBoard(file.toString()));
  }

  // Hiányzó kezdőfájl esetén az alapértelmezett pálya indul.
  @Test
  void testShouldLoadDefaultBoardWhenFileIsMissing()
      throws IOException {

    Path file = tempDir.resolve("missing.txt");

    Board board = fileManager.loadOrDefault(file.toString());

    assertNotNull(board);
    assertEquals(6, board.getRows());
    assertEquals(12, board.getColumns());
    assertEquals(10, board.getVehicles().size());
  }

  // Létező kezdőfájl esetén annak tartalmát töltjük be.
  @Test
  void testShouldLoadExistingFileInsteadOfDefault()
      throws IOException {

    Path file = createBoardFile(
        "AA....",
        "......",
        "....BB"
    );

    Board board = fileManager.loadOrDefault(file.toString());

    assertEquals(3, board.getRows());
    assertEquals(6, board.getColumns());
    assertEquals(2, board.getVehicles().size());
  }
  // Hibás karakter esetén az alapértelmezett pályát várjuk.
  @Test
  void givenInvalidFileWhenLoadOrDefaultThenReturnsDefaultBoard()
      throws IOException {

    // GIVEN: létrehozunk egy hibás pályafájlt.
    Path file = createBoardFile(
        "AA....",
        "..#...",
        "....BB"
    );

    // WHEN: megpróbáljuk betölteni a pályát.
    Board board = fileManager.loadOrDefault(file.toString());

    // THEN: az alapértelmezett pályát kell visszakapnunk.
    assertDefaultBoard(board);
  }

  // Üres fájl esetén az alapértelmezett pályát várjuk.
  @Test
  void givenEmptyFileWhenLoadOrDefaultThenReturnsDefaultBoard()
      throws IOException {

    // GIVEN: létrehozunk egy üres fájlt.
    Path file = tempDir.resolve("empty.txt");
    Files.createFile(file);

    // WHEN: megpróbáljuk betölteni a pályát.
    Board board = fileManager.loadOrDefault(file.toString());

    // THEN: az alapértelmezett pályát kell visszakapnunk.
    assertDefaultBoard(board);
  }

  // Eltérő sorhosszúság esetén is az alapértelmezett pályát várjuk.
  @Test
  void givenUnequalRowsWhenLoadOrDefaultThenReturnsDefaultBoard()
      throws IOException {

    // GIVEN: eltérő hosszúságú sorokat tartalmazó fájl.
    Path file = createBoardFile(
        "AA....",
        "....",
        "....BB"
    );

    // WHEN: megpróbáljuk betölteni a pályát.
    Board board = fileManager.loadOrDefault(file.toString());

    // THEN: az alapértelmezett pályát kell visszakapnunk.
    assertDefaultBoard(board);
  }

  // Segédmetódus az alapértelmezett pálya ellenőrzéséhez.
  private void assertDefaultBoard(Board board) {

    // Létrehozzuk az elvárt alapértelmezett pályát.
    Board expected = new BoardFactory().createDefaultBoard();

    // Ellenőrizzük a pálya méretét és a járművek számát.
    assertNotNull(board);
    assertEquals(expected.getRows(), board.getRows());
    assertEquals(expected.getColumns(), board.getColumns());
    assertEquals(expected.getVehicles().size(),
        board.getVehicles().size());

    // Lekérjük mindkét pálya mezőit.
    char[][] expectedGrid = expected.createGrid();
    char[][] actualGrid = board.createGrid();

    // Soronként összehasonlítjuk a két pálya tartalmát.
    for (int row = 0; row < expected.getRows(); row++) {
      assertArrayEquals(expectedGrid[row], actualGrid[row]);
    }
  }
}