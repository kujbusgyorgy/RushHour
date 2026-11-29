package hu.nye.progtech.model;

import java.util.ArrayList;
import java.util.List;

// A játék tábláját és a rajta lévő járműveket kezeli.
public class Board {

    // A tábla sorainak száma.
    private final int rows;

    // A tábla oszlopainak száma.
    private final int columns;

    // A táblán található járművek listája.
    private final List<Vehicle> vehicles;

    // Konstruktor: létrehozza a játéktáblát.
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

    // Ellenőrzi, hogy egy mező a táblán belül van-e.
    public boolean isInside(int row, int column) {
        return row >= 0 && row < rows
                && column >= 0 && column < columns;
    }

    // Megkeresi a járművet az azonosítója alapján.
    public Vehicle findVehicle(char id) {

        for (Vehicle vehicle : vehicles) {
            if (vehicle.getId() == id) {
                return vehicle;
            }
        }

        return null;
    }

    // Hozzáad egy járművet a táblához.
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

    // Eltávolít egy járművet a tábláról.
    public boolean removeVehicle(char id) {

        Vehicle vehicle = findVehicle(id);

        if (vehicle == null) {
            return false;
        }

        return vehicles.remove(vehicle);
    }

    // Elkészíti a tábla aktuális állapotát.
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