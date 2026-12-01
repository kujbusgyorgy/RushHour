package hu.nye.progtech.ui;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Move;
import hu.nye.progtech.model.Orientation;
import hu.nye.progtech.model.Position;
import hu.nye.progtech.model.Vehicle;
import java.util.Locale;

/**
 * A játék konzolos megjelenítéséért és a koordináták
 * feldolgozásáért felel.
 */
public class ConsoleUi {

  /**
   * Megjeleníti a játéktáblát.
   *
   * @param board a megjelenítendő játéktábla
   */
  public void printBoard(Board board) {

    // Lekérjük a tábla aktuális állapotát.
    char[][] grid = board.createGrid();

    // Helyet hagyunk a sorok számozásának.
    System.out.print("    ");

    // Az oszlopok betűjeleinek kiírása.
    for (int column = 0; column < board.getColumns(); column++) {
      System.out.print((char) ('a' + column) + " ");
    }

    System.out.println();

    // Végigmegyünk a tábla sorain.
    for (int row = 0; row < board.getRows(); row++) {

      // A sor számának kiírása 1-től kezdve.
      System.out.printf("%3d ", row + 1);

      // Végigmegyünk az adott sor oszlopain.
      for (int column = 0; column < board.getColumns(); column++) {

        // Kiírjuk az adott mező tartalmát.
        System.out.print(grid[row][column] + " ");
      }

      // A következő sorba lépünk.
      System.out.println();
    }
  }

  /**
   * A szöveges koordinátát belső pozícióvá alakítja.
   *
   * @param coordinate a megadott koordináta
   * @param board az aktuális játéktábla
   * @return a koordinátához tartozó pozíció
   */
  public Position parseCoordinate(String coordinate, Board board) {

    // Ellenőrizzük, hogy kaptunk-e koordinátát.
    if (coordinate == null) {
      throw new IllegalArgumentException("Hianyzo koordinata!");
    }

    // Eltávolítjuk a felesleges szóközöket,
    // és kisbetűssé alakítjuk a koordinátát.
    String normalized = coordinate.trim().toLowerCase(Locale.ROOT);

    // A koordináta egy betűből és pozitív sorszámból áll.
    if (!normalized.matches("[a-z][1-9][0-9]*")) {
      throw new IllegalArgumentException(
          "Hibas koordinata! Pelda: b2");
    }

    // Az oszlop betűjelét számmá alakítjuk.
    int column = normalized.charAt(0) - 'a';

    int row;

    try {

      // A sorszámot nullától kezdődő indexszé alakítjuk.
      row = Integer.parseInt(normalized.substring(1)) - 1;

    } catch (NumberFormatException e) {

      // Túl nagy sorszám esetén hibaüzenetet adunk.
      throw new IllegalArgumentException("Hibas sorszam!", e);
    }

    // Ellenőrizzük, hogy a koordináta a táblán belül van-e.
    if (!board.isInside(row, column)) {
      throw new IllegalArgumentException(
          "A koordinata a tablan kivul van!");
    }

    // Visszaadjuk a belső pozíciót.
    return new Position(row, column);
  }

  /**
   * Két koordinátából létrehozza a mozgatást.
   *
   * @param input a játékos által megadott parancs
   * @param board az aktuális játéktábla
   * @return a létrehozott mozgatás
   */
  public Move parseMove(String input, Board board) {

    // Ellenőrizzük, hogy kaptunk-e parancsot.
    if (input == null || input.isBlank()) {
      throw new IllegalArgumentException("Hianyzo parancs!");
    }

    // Szétválasztjuk a két megadott koordinátát.
    String[] parts = input.trim().split("\\s+");

    // Pontosan két koordinátát kell megadni.
    if (parts.length != 2) {
      throw new IllegalArgumentException(
          "Ket koordinatat adj meg! Pelda: b2 d2");
    }

    // Feldolgozzuk a kezdő- és célkoordinátát.
    Position start = parseCoordinate(parts[0], board);
    Position target = parseCoordinate(parts[1], board);

    // Lekérjük a játéktábla aktuális állapotát.
    char[][] grid = board.createGrid();

    // Megkeressük a kezdőmezőn található jármű azonosítóját.
    char vehicleId = grid[start.getRow()][start.getColumn()];

    // Üres mezőről nem lehet járművet mozgatni.
    if (vehicleId == '.') {
      throw new IllegalArgumentException(
          "A kezdomezoben nincs jarmu!");
    }

    // Megkeressük a kiválasztott járművet.
    Vehicle vehicle = board.findVehicle(vehicleId);

    // Ellenőrizzük, hogy létezik-e a jármű.
    if (vehicle == null) {
      throw new IllegalArgumentException("Nem letezo jarmu!");
    }

    // Kiszámítjuk a sorok és oszlopok közötti különbséget.
    int rowDifference = target.getRow() - start.getRow();
    int columnDifference = target.getColumn() - start.getColumn();

    // A kezdő- és célmező nem lehet azonos.
    if (rowDifference == 0 && columnDifference == 0) {
      throw new IllegalArgumentException(
          "A jarmuvet legalabb egy mezovel mozgatni kell!");
    }

    // A jármű nem mozoghat átlósan.
    if (rowDifference != 0 && columnDifference != 0) {
      throw new IllegalArgumentException(
          "Atlos mozgas nem megengedett!");
    }

    int distance;

    // Vízszintes jármű csak jobbra vagy balra mozoghat.
    if (vehicle.getOrientation() == Orientation.HORIZONTAL) {

      if (rowDifference != 0) {
        throw new IllegalArgumentException(
            "A vizszintes jarmu csak vizszintesen mozoghat!");
      }

      distance = columnDifference;

    } else {

      // Függőleges jármű csak felfelé vagy lefelé mozoghat.
      if (columnDifference != 0) {
        throw new IllegalArgumentException(
            "A fuggoleges jarmu csak fuggolegesen mozoghat!");
      }

      distance = rowDifference;
    }

    // Létrehozzuk a belső játéklogika által használt lépést.
    return new Move(vehicleId, distance);
  }
}