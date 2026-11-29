package hu.nye.progtech.model;

// A játékos adatait tároló osztály.
public class Player {

    // A játékos neve.
    private final String name;

    // A játékos céljárművének azonosítója.
    private final char vehicleId;

    // Megadja, hogy számítógépes játékosról van-e szó.
    private final boolean computer;

    // Konstruktor: létrehozza a játékost.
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
}