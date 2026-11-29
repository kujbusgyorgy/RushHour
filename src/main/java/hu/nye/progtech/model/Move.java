package hu.nye.progtech.model;

import java.util.Objects;

// Egy jármű mozgatásához szükséges adatokat tárolja.
public final class Move {

    // A mozgatni kívánt jármű azonosítója.
    private final char vehicleId;

    // A mozgatás távolsága és iránya.
    private final int distance;

    // Konstruktor: létrehozza a lépést.
    public Move(char vehicleId, int distance) {
        this.vehicleId = vehicleId;
        this.distance = distance;
    }

    // Visszaadja a jármű azonosítóját.
    public char getVehicleId() {
        return vehicleId;
    }

    // Visszaadja a mozgatás távolságát.
    public int getDistance() {
        return distance;
    }

    // Két lépés tartalmi összehasonlítása.
    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof Move other)) {
            return false;
        }

        return vehicleId == other.vehicleId
                && distance == other.distance;
    }

    // A lépéshez tartozó hash-érték előállítása.
    @Override
    public int hashCode() {
        return Objects.hash(vehicleId, distance);
    }

    // A lépés szöveges megjelenítése.
    @Override
    public String toString() {
        return vehicleId + " " + distance;
    }
}