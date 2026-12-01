package hu.nye.progtech.model;

import java.util.Objects;

/**
 * A játékos adatait tároló megváltoztathatatlan osztály.
 */
public final class Player {

  // A játékos neve.
  private final String name;

  // A játékos céljárművének azonosítója.
  private final char vehicleId;

  // Megadja, hogy számítógépes játékosról van-e szó.
  private final boolean computer;

  /**
   * Létrehozza a játékost a megadott adatokkal.
   *
   * @param name a játékos neve
   * @param vehicleId a játékos céljárművének azonosítója
   * @param computer igaz, ha számítógépes játékosról van szó
   */
  public Player(String name, char vehicleId, boolean computer) {
    this.name = name;
    this.vehicleId = vehicleId;
    this.computer = computer;
  }

  // Visszaadja a játékos nevét.
  public String getName() {
    return name;
  }

  // Visszaadja a játékos céljárművének azonosítóját.
  public char getVehicleId() {
    return vehicleId;
  }

  // Megadja, hogy a játékos számítógép-e.
  public boolean isComputer() {
    return computer;
  }

  // Két játékos tartalmi egyezését ellenőrzi.
  @Override
  public boolean equals(Object obj) {

    // Ha ugyanaz az objektumpéldány, akkor egyenlők.
    if (this == obj) {
      return true;
    }

    // Ellenőrizzük, hogy a másik objektum is Player típusú-e.
    if (!(obj instanceof Player other)) {
      return false;
    }

    // A játékosok akkor egyenlők, ha minden adatuk megegyezik.
    return vehicleId == other.vehicleId
        && computer == other.computer
        && Objects.equals(name, other.name);
  }

  // A játékos adatai alapján előállítja a hashértéket.
  @Override
  public int hashCode() {
    return Objects.hash(name, vehicleId, computer);
  }

  // Szöveges formában visszaadja a játékos adatait.
  @Override
  public String toString() {
    return "Player{name=" + name
        + ", vehicleId=" + vehicleId
        + ", computer=" + computer + "}";
  }
}