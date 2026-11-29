package hu.nye.progtech.service;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Move;
import hu.nye.progtech.model.Orientation;
import hu.nye.progtech.model.Vehicle;

// A járművek mozgatásának szabályosságát ellenőrzi.
public class MoveValidator {

    // Ellenőrzi, hogy végrehajtható-e a megadott lépés.
    public boolean isValidMove(Board board, Move move) {

        // Megkeressük a mozgatni kívánt járművet.
        Vehicle vehicle = board.findVehicle(move.getVehicleId());

        // Nem létező jármű nem mozgatható.
        if (vehicle == null) {
            return false;
        }

        int distance = move.getDistance();

        // A nulla távolság nem számít lépésnek.
        if (distance == 0) {
            return false;
        }

        // Lekérjük a jármű aktuális pozícióját.
        int row = vehicle.getPosition().getRow();
        int column = vehicle.getPosition().getColumn();

        // Kiszámítjuk a célpozíciót.
        long targetRow = row;
        long targetColumn = column;

        if (vehicle.getOrientation() == Orientation.HORIZONTAL) {
            targetColumn += distance;
        } else {
            targetRow += distance;
        }

        // Ellenőrizzük a célpozíció határait.
        if (targetRow < 0 || targetRow >= board.getRows()
                || targetColumn < 0
                || targetColumn >= board.getColumns()) {
            return false;
        }

        // Ellenőrizzük, hogy a teljes jármű elfér-e.
        if (vehicle.getOrientation() == Orientation.HORIZONTAL
                && targetColumn + vehicle.getLength()
                > board.getColumns()) {
            return false;
        }

        if (vehicle.getOrientation() == Orientation.VERTICAL
                && targetRow + vehicle.getLength()
                > board.getRows()) {
            return false;
        }

        // Lekérjük a tábla aktuális állapotát.
        char[][] grid = board.createGrid();

        // Meghatározzuk a mozgatás irányát.
        int direction = Integer.signum(distance);

        // Meghatározzuk a mozgatás hosszát.
        int steps = Math.abs(distance);

        // Egyesével ellenőrizzük a köztes pozíciókat.
        for (int step = 1; step <= steps; step++) {

            int newRow = row;
            int newColumn = column;

            if (vehicle.getOrientation() == Orientation.HORIZONTAL) {
                newColumn += step * direction;
            } else {
                newRow += step * direction;
            }

            // Ellenőrizzük a jármű minden mezőjét.
            for (int i = 0; i < vehicle.getLength(); i++) {

                int checkRow = newRow;
                int checkColumn = newColumn;

                if (vehicle.getOrientation()
                        == Orientation.HORIZONTAL) {
                    checkColumn += i;
                } else {
                    checkRow += i;
                }

                // Ellenőrizzük a tábla határait.
                if (!board.isInside(checkRow, checkColumn)) {
                    return false;
                }

                char cell = grid[checkRow][checkColumn];

                // Másik jármű által elfoglalt mezőre
                // nem lehet rálépni.
                if (cell != '.' && cell != vehicle.getId()) {
                    return false;
                }
            }
        }

        // A lépés minden ellenőrzésen megfelelt.
        return true;
    }
}