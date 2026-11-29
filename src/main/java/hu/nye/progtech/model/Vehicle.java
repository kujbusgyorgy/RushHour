package hu.nye.progtech.model;

// Egy jármű tulajdonságait tároló osztály.
public class Vehicle {

    // A jármű egyedi azonosítója, például A vagy B.
    private final char id;

    // A jármű hosszúsága mezőkben megadva.
    private final int length;

    // A jármű iránya: vízszintes vagy függőleges.
    private final Orientation orientation;

    // A jármű aktuális kezdőpozíciója a táblán.
    private Position position;

    // Konstruktor: létrehozza a járművet.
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

    // Beállítja a jármű új pozícióját.
    public void setPosition(Position position) {
        this.position = position;
    }
}