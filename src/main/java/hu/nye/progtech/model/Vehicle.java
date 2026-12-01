package hu.nye.progtech.model;

/**
 * Egy megváltoztathatatlan jármű tulajdonságait tároló osztály.
 */
public final class Vehicle {

  // A jármű egyedi azonosítója, például A vagy B.
  private final char id;

  // A jármű hosszúsága mezőkben megadva.
  private final int length;

  // A jármű iránya: vízszintes vagy függőleges.
  private final Orientation orientation;

  // A jármű aktuális kezdőpozíciója a táblán.
  private final Position position;

  /**
   * Létrehozza a járművet a megadott tulajdonságokkal.
   *
   * @param id a jármű egyedi azonosítója
   * @param length a jármű hosszúsága
   * @param orientation a jármű iránya
   * @param position a jármű kezdőpozíciója
   */
  public Vehicle(char id, int length,
                 Orientation orientation, Position position) {

    this.id = id;
    this.length = length;
    this.orientation = orientation;
    this.position = position;
  }

  // Visszaadja a jármű azonosítóját.
  public char getId() {
    return id;
  }

  // Visszaadja a jármű hosszúságát.
  public int getLength() {
    return length;
  }

  // Visszaadja a jármű irányát.
  public Orientation getOrientation() {
    return orientation;
  }

  // Visszaadja a jármű aktuális pozícióját.
  public Position getPosition() {
    return position;
  }

  /**
   * Új járműobjektumot hoz létre a megadott pozícióval.
   * Az eredeti jármű változatlan marad.
   *
   * @param newPosition a jármű új pozíciója
   * @return az új pozícióval rendelkező jármű
   */
  public Vehicle withPosition(Position newPosition) {

    // Az eredeti jármű tulajdonságait megtartjuk,
    // de az új objektum már az új pozíciót kapja.
    return new Vehicle(id, length, orientation, newPosition);
  }
}