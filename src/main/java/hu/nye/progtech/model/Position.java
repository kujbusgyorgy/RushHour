package hu.nye.progtech.model;

import java.util.Objects;

/**
 * Egy megváltoztathatatlan pozíciót tárol a játéktáblán.
 */
public final class Position {

  // A pozíció sorának száma.
  private final int row;

  // A pozíció oszlopának száma.
  private final int column;

  /**
   * Létrehozza a pozíciót a megadott koordinátákkal.
   *
   * @param row a pozíció sorindexe
   * @param column a pozíció oszlopindexe
   */
  public Position(int row, int column) {
    this.row = row;
    this.column = column;
  }

  // Visszaadja a sor számát.
  public int getRow() {
    return row;
  }

  // Visszaadja az oszlop számát.
  public int getColumn() {
    return column;
  }

  // Két pozíció tartalmi egyezését ellenőrzi.
  @Override
  public boolean equals(Object obj) {

    // Ha ugyanaz az objektumpéldány, akkor egyenlők.
    if (this == obj) {
      return true;
    }

    // Ellenőrizzük, hogy a másik objektum is Position típusú-e.
    if (!(obj instanceof Position other)) {
      return false;
    }

    // A két pozíció akkor egyenlő, ha a koordinátáik megegyeznek.
    return row == other.row && column == other.column;
  }

  // A koordináták alapján előállítja a hashértéket.
  @Override
  public int hashCode() {
    return Objects.hash(row, column);
  }

  // Szöveges formában visszaadja a pozíció adatait.
  @Override
  public String toString() {
    return "Position{row=" + row + ", column=" + column + "}";
  }
}