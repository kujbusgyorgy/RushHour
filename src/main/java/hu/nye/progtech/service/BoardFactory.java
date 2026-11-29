package hu.nye.progtech.service;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Orientation;
import hu.nye.progtech.model.Position;
import hu.nye.progtech.model.Vehicle;

// Az alapértelmezett játéktábla létrehozásáért felel.
public class BoardFactory {

    // Az alapértelmezett tábla méretei.
    private static final int DEFAULT_ROWS = 6;
    private static final int DEFAULT_COLUMNS = 12;

    // Létrehozza az alapértelmezett kezdőpályát.
    public Board createDefaultBoard() {

        // Létrehozzuk az üres játéktáblát.
        Board board = new Board(DEFAULT_ROWS, DEFAULT_COLUMNS);

        // Az emberi játékos céljárműve.
        board.addVehicle(new Vehicle(
                'A', 2, Orientation.HORIZONTAL,
                new Position(1, 1)
        ));

        // A számítógép céljárműve.
        board.addVehicle(new Vehicle(
                'B', 2, Orientation.HORIZONTAL,
                new Position(4, 8)
        ));

        // Függőleges akadályok elhelyezése.
        board.addVehicle(new Vehicle(
                'C', 3, Orientation.VERTICAL,
                new Position(0, 5)
        ));

        board.addVehicle(new Vehicle(
                'D', 2, Orientation.VERTICAL,
                new Position(3, 4)
        ));

        board.addVehicle(new Vehicle(
                'E', 3, Orientation.VERTICAL,
                new Position(2, 7)
        ));

        board.addVehicle(new Vehicle(
                'F', 2, Orientation.VERTICAL,
                new Position(0, 10)
        ));

        // Vízszintes akadályok elhelyezése.
        board.addVehicle(new Vehicle(
                'G', 3, Orientation.HORIZONTAL,
                new Position(0, 0)
        ));

        board.addVehicle(new Vehicle(
                'H', 2, Orientation.HORIZONTAL,
                new Position(3, 0)
        ));

        board.addVehicle(new Vehicle(
                'I', 3, Orientation.HORIZONTAL,
                new Position(5, 8)
        ));

        board.addVehicle(new Vehicle(
                'J', 2, Orientation.HORIZONTAL,
                new Position(2, 2)
        ));

        // Visszaadjuk az elkészült játéktáblát.
        return board;
    }
}