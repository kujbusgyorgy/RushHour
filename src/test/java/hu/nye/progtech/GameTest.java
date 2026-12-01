package hu.nye.progtech;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import hu.nye.progtech.persistence.DatabaseManager;
import hu.nye.progtech.persistence.ScoreRepository;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class GameTest {

  // A JUnit minden teszthez ideiglenes mappát biztosít.
  @TempDir
  Path tempDir;

  private InputStream originalInput;
  private PrintStream originalOutput;
  private ByteArrayOutputStream output;

  private Path boardFile;
  private Path saveFile;
  private DatabaseManager databaseManager;

  // A tesztelési környezet előkészítése.
  @BeforeEach
  void setUp() {

    originalInput = System.in;
    originalOutput = System.out;

    output = new ByteArrayOutputStream();

    // A konzolos kiírásokat eltároljuk.
    System.setOut(new PrintStream(
        output, true, StandardCharsets.UTF_8));

    // Ideiglenes fájlokat használunk.
    boardFile = tempDir.resolve("board.txt");
    saveFile = tempDir.resolve("save.txt");

    // A tesztek saját SQLite-adatbázist kapnak.
    databaseManager = new DatabaseManager(
        "jdbc:sqlite:" + tempDir.resolve("test.db"));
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

    // A játékot ideiglenes fájlokkal indítjuk.
    Game game = new Game(
        boardFile.toString(),
        saveFile.toString(),
        databaseManager);

    game.start();
  }

  // Segédmetódus a konzolon megjelent szöveg lekérésére.
  private String getOutput() {

    return output.toString(StandardCharsets.UTF_8);
  }

  // A játék elindítása és azonnali bezárása.
  @Test
  void testGameShouldStartAndExit() {

    assertDoesNotThrow(() -> runGame("0\n"));

    assertFalse(getOutput().isBlank());
    assertTrue(getOutput().contains("RUSH HOUR"));
    assertTrue(getOutput().contains("Viszontlatasra!"));
  }

  // Érvénytelen menüpont megadása.
  @Test
  void testGameShouldHandleInvalidMenuOption() {

    assertDoesNotThrow(() -> runGame("9\n0\n"));

    assertTrue(getOutput().contains(
        "Ervenytelen valasztas!"));
  }

  // Szöveges menüpont megadása.
  @Test
  void testGameShouldHandleTextMenuOption() {

    assertDoesNotThrow(() -> runGame("abc\n0\n"));

    assertTrue(getOutput().contains(
        "Ervenytelen valasztas!"));
  }

  // Új játék indítása és visszatérés a menübe.
  @Test
  void testGameShouldStartNewGame() {

    assertDoesNotThrow(() ->
        runGame("1\nTeszt\nMENU\n0\n"));

    assertTrue(getOutput().contains("SZABALYOK"));
    assertTrue(getOutput().contains("Teszt kovetkezik."));
    assertTrue(getOutput().contains("Viszontlatasra!"));
  }

  // Üres játékosnév kezelése.
  @Test
  void testGameShouldHandleEmptyPlayerName() {

    assertDoesNotThrow(() ->
        runGame("1\n\nTeszt\nMENU\n0\n"));

    assertTrue(getOutput().contains(
        "A nev nem lehet ures!"));

    assertTrue(getOutput().contains(
        "Teszt kovetkezik."));
  }

  // Hibás formátumú lépés kezelése.
  @Test
  void testGameShouldHandleInvalidMoveFormat() {

    assertDoesNotThrow(() ->
        runGame("1\nTeszt\nabc\nMENU\n0\n"));

    assertTrue(getOutput().contains(
        "Ket koordinatat adj meg!"));
  }

  // Hibás célkoordináta kezelése.
  @Test
  void testGameShouldHandleInvalidTargetCoordinate() {

    assertDoesNotThrow(() ->
        runGame("1\nTeszt\nb2 abc\nMENU\n0\n"));

    assertTrue(getOutput().contains(
        "Hibas koordinata!"));
  }

  // Üres kezdőmezőről történő mozgatás kezelése.
  @Test
  void testGameShouldHandleEmptyStartingCell() {

    assertDoesNotThrow(() ->
        runGame("1\nTeszt\nd1 e1\nMENU\n0\n"));

    assertTrue(getOutput().contains(
        "A kezdomezoben nincs jarmu!"));
  }

  // Nulla távolságú lépés kezelése.
  @Test
  void testGameShouldHandleZeroDistance() {

    assertDoesNotThrow(() ->
        runGame("1\nTeszt\nb2 b2\nMENU\n0\n"));

    assertTrue(getOutput().contains(
        "A jarmuvet legalabb egy mezovel mozgatni kell!"));
  }

  // Pályán kívüli koordináta kezelése.
  @Test
  void testGameShouldHandleOutOfBoundsMove() {

    assertDoesNotThrow(() ->
        runGame("1\nTeszt\nb2 z99\nMENU\n0\n"));

    assertTrue(getOutput().contains(
        "A koordinata a tablan kivul van!"));
  }

  // Szabályos emberi lépés és a számítógép köre.
  @Test
  void testGameShouldHandleValidMove() {

    assertDoesNotThrow(() ->
        runGame("1\nTeszt\nb2 c2\nMENU\n0\n"));

    assertTrue(getOutput().contains(
        "A szamitogep kovetkezik."));
  }

  // Az üres ranglista megjelenítésének ellenőrzése.
  @Test
  void testGameShouldDisplayHighScores() {

    assertDoesNotThrow(() -> runGame("3\n0\n"));

    assertTrue(getOutput().contains("RANGLISTA"));

    assertTrue(getOutput().contains(
        "Meg nincs elmentett gyozelem."));
  }

  // A bemenet lezárásának kezelése.
  @Test
  void testGameShouldHandleEndOfInput() {

    assertDoesNotThrow(() -> runGame(""));

    assertTrue(getOutput().contains("Viszontlatasra!"));
  }

  // A bemenet játék közbeni lezárásának kezelése.
  @Test
  void testGameShouldHandleEndOfInputDuringGame() {

    assertDoesNotThrow(() ->
        runGame("1\nTeszt\n"));

    assertTrue(getOutput().contains(
        "Teszt kovetkezik."));

    assertTrue(getOutput().contains("Viszontlatasra!"));
  }

  // Átlós mozgatás elutasítása.
  @Test
  void testGameShouldRejectDiagonalMove() {

    assertDoesNotThrow(() ->
        runGame("1\nTeszt\nb2 d4\nMENU\n0\n"));

    assertTrue(getOutput().contains(
        "Atlos mozgas nem megengedett!"));
  }

  // Vízszintes jármű függőleges mozgatásának elutasítása.
  @Test
  void testGameShouldRejectWrongDirection() {

    assertDoesNotThrow(() ->
        runGame("1\nTeszt\nb2 b3\nMENU\n0\n"));

    assertTrue(getOutput().contains(
        "A vizszintes jarmu csak vizszintesen mozoghat!"));
  }

  // A régi lépésformátum elutasítása.
  @Test
  void testGameShouldRejectOldMoveFormat() {

    assertDoesNotThrow(() ->
        runGame("1\nTeszt\nA 2\nMENU\n0\n"));

    assertTrue(getOutput().contains(
        "Hibas koordinata!"));
  }

  // Másik járműbe ütköző lépés elutasítása.
  @Test
  void testGameShouldRejectBlockedMove() {

    assertDoesNotThrow(() ->
        runGame("1\nTeszt\nb2 f2\nMENU\n0\n"));

    assertTrue(getOutput().contains(
        "Szabalytalan lepes!"));

    // Szabálytalan lépés után nem következhet a számítógép.
    assertFalse(getOutput().contains(
        "A szamitogep kovetkezik."));
  }

  // Elzárt kijárat esetén nem lehet nyerni.
  @Test
  void testGameShouldRejectBlockedExit() {

    assertDoesNotThrow(() ->
        runGame("1\nTeszt\nEXIT\nMENU\n0\n"));

    assertTrue(getOutput().contains(
        "A kijarat meg nem szabad!"));

    assertFalse(getOutput().contains(
        "Gratulalok, nyertel!"));
  }

  // ==========================================
  // ÚJ TESZTEK – A GAME LEFEDETTSÉGÉNEK JAVÍTÁSA
  // ==========================================

  // A játékállás sikeres mentésének ellenőrzése.
  @Test
  void testGameShouldSaveGame() throws Exception {

    runGame("1\nTeszt\nSAVE\nMENU\n0\n");

    // Ellenőrizzük, hogy létrejött-e a mentési fájl.
    assertTrue(Files.exists(saveFile));

    // Ellenőrizzük, hogy a mentési fájl nem üres.
    assertFalse(Files.readString(saveFile).isBlank());

    assertTrue(getOutput().contains(
        "A jatek sikeresen elmentve!"));
  }

  // Egy korábban mentett játék visszatöltése.
  @Test
  void testGameShouldLoadSavedGame() throws Exception {

    // Létrehozunk egy érvényes mentett játéktáblát.
    Files.writeString(saveFile,
        "AA....\n"
            + "......\n"
            + "....BB\n");

    // A főmenü második pontjával betöltjük a mentést.
    runGame("2\nTeszt\nMENU\n0\n");

    assertTrue(getOutput().contains("SZABALYOK"));

    assertTrue(getOutput().contains(
        "Teszt kovetkezik."));

    assertFalse(getOutput().contains(
        "Nincs betoltheto mentes!"));
  }

  // Nem létező mentés betöltésének kezelése.
  @Test
  void testGameShouldHandleMissingSave() {

    // Nem hozunk létre mentési fájlt.
    assertFalse(Files.exists(saveFile));

    runGame("2\n0\n");

    assertTrue(getOutput().contains(
        "Nincs betoltheto mentes!"));
  }

  // Az emberi játékos győzelmének ellenőrzése.
  @Test
  void testGameShouldHandleHumanVictory() throws Exception {

    // Olyan pályát készítünk, ahol az A kijárata szabad.
    Files.writeString(boardFile,
        "AA....\n"
            + "......\n"
            + "....BB\n");

    // Az EXIT paranccsal a játékos megnyeri a játékot.
    runGame("1\nTeszt\nEXIT\n0\n");

    assertTrue(getOutput().contains(
        "Gratulalok, nyertel!"));

    assertTrue(getOutput().contains(
        "A gyozelem elmentve!"));
  }

  // A győzelem adatbázisba történő mentésének ellenőrzése.
  @Test
  void testGameShouldSaveWinner() throws Exception {

    // Létrehozunk egy azonnal megnyerhető pályát.
    Files.writeString(boardFile,
        "AA....\n"
            + "......\n"
            + "....BB\n");

    runGame("1\nTeszt\nEXIT\n0\n");

    // Lekérjük az ideiglenes adatbázis eredményeit.
    ScoreRepository repository =
        new ScoreRepository(databaseManager);

    var scores = repository.getHighScores();

    // Pontosan egy győzelemnek kell szerepelnie.
    assertEquals(1, scores.size());

    assertEquals("Teszt",
        scores.get(0).getPlayerName());

    assertEquals(1, scores.get(0).getWins());
  }

  // A számítógépes játékos győzelmének ellenőrzése.
  @Test
  void testGameShouldHandleComputerVictory() throws Exception {

    // A B jármű előtt szabad a bal oldali kijárat.
    Files.writeString(boardFile,
        "AA....\n"
            + "......\n"
            + "....BB\n");

    // Az ember lépése után a számítógép nyer.
    runGame("1\nTeszt\na1 b1\n0\n");

    assertTrue(getOutput().contains(
        "A szamitogep nyert!"));

    assertFalse(getOutput().contains(
        "Gratulalok, nyertel!"));
  }

  // Nem üres ranglista megjelenítésének ellenőrzése.
  @Test
  void testGameShouldDisplaySavedHighScores() throws Exception {

    // Előkészítjük az ideiglenes adatbázist.
    databaseManager.initializeDatabase();

    ScoreRepository repository =
        new ScoreRepository(databaseManager);

    // Két győzelmet mentünk el ugyanahhoz a játékoshoz.
    repository.saveWin("Teszt");
    repository.saveWin("Teszt");

    // Megnyitjuk a ranglistát.
    runGame("3\n0\n");

    assertTrue(getOutput().contains("RANGLISTA"));

    assertTrue(getOutput().contains(
        "1. Teszt - 2 gyozelem"));
  }
}