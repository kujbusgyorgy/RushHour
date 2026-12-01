package hu.nye.progtech.model;

import java.util.ArrayList;
import java.util.List;

/**
 * A játék tábláját és a rajta lévő járműveket kezeli.
 */
public class Board {

  // A tábla sorainak száma.
  private final int rows;

  // A tábla oszlopainak száma.
  private final int columns;

  // A táblán található járművek listája.
  private final List<Vehicle> vehicles;

  /**
   * Létrehozza a megadott méretű játéktáblát.
   *
   * @param rows a sorok száma
   * @param columns az oszlopok száma
   */
  public Board(int rows, int columns) {

    // Ellenőrizzük a tábla méretét.
    if (rows <= 0 || columns <= 0) {
      throw new IllegalArgumentException(
          "Ervenytelen tablameret!"
      );
    }

    this.rows = rows;
    this.columns = columns;
    this.vehicles = new ArrayList<>();
  }

  // Visszaadja a sorok számát.
  public int getRows() {
    return rows;
  }

  // Visszaadja az oszlopok számát.
  public int getColumns() {
    return columns;
  }

  // Visszaadja a járműlista másolatát.
  public List<Vehicle> getVehicles() {
    return new ArrayList<>(vehicles);
  }

  /**
   * Ellenőrzi, hogy egy mező a táblán belül van-e.
   *
   * @param row a mező sorindexe
   * @param column a mező oszlopindexe
   * @return igaz, ha a mező a táblán belül van
   */
  public boolean isInside(int row, int column) {
    return row >= 0 && row < rows
        && column >= 0 && column < columns;
  }

  /**
   * Megkeresi a járművet az azonosítója alapján.
   *
   * @param id a keresett jármű azonosítója
   * @return a megtalált jármű vagy null
   */
  public Vehicle findVehicle(char id) {

    for (Vehicle vehicle : vehicles) {
      if (vehicle.getId() == id) {
        return vehicle;
      }
    }

    return null;
  }

  /**
   * Hozzáad egy szabályosan elhelyezhető járművet a táblához.
   *
   * @param vehicle a hozzáadandó jármű
   */
  public void addVehicle(Vehicle vehicle) {

    // Ellenőrizzük a jármű alapvető adatait.
    if (vehicle == null
        || vehicle.getLength() <= 0
        || vehicle.getPosition() == null
        || vehicle.getOrientation() == null
        || vehicle.getId() == '.') {
      throw new IllegalArgumentException(
          "Ervenytelen jarmu!"
      );
    }

    // Nem lehet két azonos azonosítójú jármű.
    if (findVehicle(vehicle.getId()) != null) {
      throw new IllegalArgumentException(
          "Mar letezik ilyen jarmu!"
      );
    }

    // Lekérjük a tábla aktuális állapotát.
    char[][] grid = createGrid();

    // Ellenőrizzük a jármű által elfoglalt mezőket.
    for (int i = 0; i < vehicle.getLength(); i++) {

      int row = vehicle.getPosition().getRow();
      int column = vehicle.getPosition().getColumn();

      if (vehicle.getOrientation() == Orientation.HORIZONTAL) {
        column += i;
      } else {
        row += i;
      }

      // A jármű nem lóghat ki a tábláról.
      if (!isInside(row, column)) {
        throw new IllegalArgumentException(
            "A jarmu kilog a tablarol!"
        );
      }

      // A járművek nem fedhetik egymást.
      if (grid[row][column] != '.') {
        throw new IllegalArgumentException(
            "A mezo mar foglalt!"
        );
      }
    }

    // A szabályos jármű hozzáadása.
    vehicles.add(vehicle);
  }

  /**
   * Lecseréli a régi járművet az új pozíciójú járműre.
   *
   * @param newVehicle az új járműobjektum
   * @return igaz, ha a csere sikeres
   */
  public boolean replaceVehicle(Vehicle newVehicle) {

    // Ellenőrizzük az új objektumot.
    if (newVehicle == null
        || newVehicle.getPosition() == null) {
      return false;
    }

    // Megkeressük a régi járművet a listában.
    for (int i = 0; i < vehicles.size(); i++) {

      Vehicle oldVehicle = vehicles.get(i);

      // Az azonosító alapján keressük a lecserélendő járművet.
      if (oldVehicle.getId() == newVehicle.getId()) {

        // A jármű hossza és iránya nem változhat.
        if (oldVehicle.getLength() != newVehicle.getLength()
            || oldVehicle.getOrientation()
            != newVehicle.getOrientation()) {
          return false;
        }

        // Lekérjük a tábla aktuális állapotát.
        char[][] grid = createGrid();

        // Ellenőrizzük az új pozíció mezőit.
        for (int j = 0; j < newVehicle.getLength(); j++) {

          int row = newVehicle.getPosition().getRow();
          int column = newVehicle.getPosition().getColumn();

          if (newVehicle.getOrientation()
              == Orientation.HORIZONTAL) {
            column += j;
          } else {
            row += j;
          }

          // A jármű nem lóghat ki a tábláról.
          if (!isInside(row, column)) {
            return false;
          }

          // Más jármű által elfoglalt mezőre nem kerülhet.
          if (grid[row][column] != '.'
              && grid[row][column] != oldVehicle.getId()) {
            return false;
          }
        }

        // A régi objektum helyére az új objektum kerül.
        vehicles.set(i, newVehicle);

        return true;
      }
    }

    // Nem található ilyen azonosítójú jármű.
    return false;
  }

  /**
   * Eltávolít egy járművet a tábláról.
   *
   * @param id az eltávolítandó jármű azonosítója
   * @return igaz, ha az eltávolítás sikeres
   */
  public boolean removeVehicle(char id) {

    Vehicle vehicle = findVehicle(id);

    if (vehicle == null) {
      return false;
    }

    return vehicles.remove(vehicle);
  }

  /**
   * Elkészíti a tábla aktuális állapotát.
   *
   * @return a táblát ábrázoló kétdimenziós karaktertömb
   */
  public char[][] createGrid() {

    char[][] grid = new char[rows][columns];

    // Az üres mezőket ponttal jelöljük.
    for (int row = 0; row < rows; row++) {
      for (int column = 0; column < columns; column++) {
        grid[row][column] = '.';
      }
    }

    // Elhelyezzük a járműveket a táblán.
    for (Vehicle vehicle : vehicles) {

      int row = vehicle.getPosition().getRow();
      int column = vehicle.getPosition().getColumn();

      for (int i = 0; i < vehicle.getLength(); i++) {

        if (vehicle.getOrientation() == Orientation.HORIZONTAL) {
          grid[row][column + i] = vehicle.getId();
        } else {
          grid[row + i][column] = vehicle.getId();
        }
      }
    }

    return grid;
  }
}