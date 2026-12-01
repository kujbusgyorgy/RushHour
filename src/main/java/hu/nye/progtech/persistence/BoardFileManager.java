package hu.nye.progtech.persistence;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Orientation;
import hu.nye.progtech.model.Position;
import hu.nye.progtech.model.Vehicle;
import hu.nye.progtech.service.BoardFactory;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * A játéktábla fájlba mentéséért és betöltéséért felel.
 */
public class BoardFileManager {

  // A fájlkezelési események naplózásáért felelős objektum.
  private static final Logger LOGGER =
      LoggerFactory.getLogger(BoardFileManager.class);

  /**
   * Betölti a játéktáblát egy szöveges fájlból.
   *
   * @param fileName a betöltendő fájl neve
   * @return a betöltött játéktábla
   * @throws IOException ha a fájl nem olvasható vagy hibás
   */
  public Board loadBoard(String fileName) throws IOException {

    // Beolvassuk a fájl összes sorát.
    List<String> lines = Files.readAllLines(Path.of(fileName));

    // Ellenőrizzük, hogy nem üres-e a fájl.
    if (lines.isEmpty() || lines.getFirst().isEmpty()) {
      throw new IOException("A palyafajl ures!");
    }

    // Meghatározzuk a tábla méretét.
    int rows = lines.size();
    int columns = lines.getFirst().length();

    // Létrehozzuk az üres játéktáblát.
    Board board = new Board(rows, columns);

    // A pálya karaktereinek tárolása.
    char[][] grid = new char[rows][columns];

    // A fájl sorainak feldolgozása.
    for (int row = 0; row < rows; row++) {

      // Minden sornak azonos hosszúságúnak kell lennie.
      if (lines.get(row).length() != columns) {
        throw new IOException("Hibas palyameret!");
      }

      grid[row] = lines.get(row).toCharArray();
    }

    // A már feldolgozott járművek azonosítóinak tárolása.
    Set<Character> processed = new HashSet<>();

    // Végigmegyünk a tábla összes mezőjén.
    for (int row = 0; row < rows; row++) {

      for (int column = 0; column < columns; column++) {

        char id = grid[row][column];

        // Az üres mezőket és a feldolgozott
        // járműveket kihagyjuk.
        if (id == '.' || processed.contains(id)) {
          continue;
        }

        // Csak nagybetű lehet a jármű azonosítója.
        if (id < 'A' || id > 'Z') {
          throw new IOException("Hibas jarmuazonosito!");
        }

        // Megvizsgáljuk a jármű elhelyezkedését.
        boolean horizontal = column + 1 < columns
            && grid[row][column + 1] == id;

        boolean vertical = row + 1 < rows
            && grid[row + 1][column] == id;

        // A jármű nem lehet egyszerre kétirányú.
        if (horizontal && vertical) {
          throw new IOException("Hibas jarmualak!");
        }

        // A jármű legalább két mezőből áll.
        if (!horizontal && !vertical) {
          throw new IOException("Tul rovid jarmu!");
        }

        // Meghatározzuk a jármű irányát.
        Orientation orientation = horizontal
            ? Orientation.HORIZONTAL
            : Orientation.VERTICAL;

        int length = 1;

        // Vízszintes jármű hosszának meghatározása.
        if (horizontal) {

          while (column + length < columns
              && grid[row][column + length] == id) {
            length++;
          }

        } else {

          // Függőleges jármű hosszának meghatározása.
          while (row + length < rows
              && grid[row + length][column] == id) {
            length++;
          }
        }

        // Létrehozzuk a járművet.
        Vehicle vehicle = new Vehicle(
            id,
            length,
            orientation,
            new Position(row, column)
        );

        // Hozzáadjuk a járművet a táblához.
        board.addVehicle(vehicle);

        // Megjelöljük feldolgozottként.
        processed.add(id);
      }
    }

    // Ellenőrizzük, hogy a létrehozott tábla
    // pontosan megegyezik-e a fájl tartalmával.
    char[][] loadedGrid = board.createGrid();

    for (int row = 0; row < rows; row++) {
      for (int column = 0; column < columns; column++) {

        if (grid[row][column] != loadedGrid[row][column]) {
          throw new IOException("Hibas jarmuelhelyezes!");
        }
      }
    }

    // Megkeressük a két céljárművet.
    Vehicle vehicleA = board.findVehicle('A');
    Vehicle vehicleB = board.findVehicle('B');

    // Ellenőrizzük a két céljármű meglétét.
    if (vehicleA == null || vehicleB == null) {
      throw new IOException("Hianyzik valamelyik celjarmu!");
    }

    // Mindkét céljárműnek vízszintesnek kell lennie.
    if (vehicleA.getOrientation() != Orientation.HORIZONTAL
        || vehicleB.getOrientation() != Orientation.HORIZONTAL) {
      throw new IOException("Hibas celjarmuirany!");
    }

    // Visszaadjuk a betöltött játéktáblát.
    return board;
  }

  /**
   * Elmenti a játéktábla aktuális állapotát.
   *
   * @param board a mentendő játéktábla
   * @param fileName a mentési fájl neve
   * @throws IOException ha a fájl nem írható
   */
  public void saveBoard(Board board, String fileName)
      throws IOException {

    // Lekérjük a játéktábla aktuális állapotát.
    char[][] grid = board.createGrid();

    // A fájlba írandó sorok listája.
    List<String> lines = new ArrayList<>();

    // A karaktertömb sorait szöveggé alakítjuk.
    for (char[] row : grid) {
      lines.add(new String(row));
    }

    // A sorokat kiírjuk a megadott fájlba.
    Files.write(Path.of(fileName), lines);
  }

  /**
   * Betölti a kezdőpályát, vagy hiba esetén létrehozza
   * az alapértelmezett játéktáblát.
   *
   * @param fileName a kezdőpálya fájlneve
   * @return a betöltött vagy az alapértelmezett játéktábla
   * @throws IOException a korábbi metódusszerződés része
   */
  public Board loadOrDefault(String fileName) throws IOException {

    try {

      // Megpróbáljuk betölteni a megadott pályafájlt.
      return loadBoard(fileName);

    } catch (IOException e) {

      // Naplózzuk a fájl nevét és a hiba okát.
      LOGGER.warn(
          "A palyafajl nem toltheto be: {}. Hiba: {}. "
              + "Az alapertelmezett palya indul.",
          fileName,
          e.getMessage()
      );

      // Hiányzó vagy hibás fájl esetén
      // létrehozzuk az alapértelmezett pályát.
      return new BoardFactory().createDefaultBoard();
    }
  }
}