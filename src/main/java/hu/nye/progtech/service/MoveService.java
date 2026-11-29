package hu.nye.progtech.service;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Move;
import hu.nye.progtech.model.Orientation;
import hu.nye.progtech.model.Position;
import hu.nye.progtech.model.Vehicle;

// A szabályos lépések végrehajtásáért felel.
public class MoveService {

    // A lépések ellenőrzéséért felelős objektum.
    private final MoveValidator moveValidator;

    // Konstruktor: létrehozza a lépésellenőrzőt.
    public MoveService() {
        this.moveValidator = new MoveValidator();
    }

    // Konstruktor: kívülről kapott ellenőrző használata.
    public MoveService(MoveValidator moveValidator) {
        this.moveValidator = moveValidator;
    }

    // Végrehajtja a megadott lépést.
    public boolean moveVehicle(Board board, Move move) {

        // Szabálytalan lépést nem hajtunk végre.
        if (!moveValidator.isValidMove(board, move)) {
            return false;
        }

        // Megkeressük a mozgatni kívánt járművet.
        Vehicle vehicle = board.findVehicle(move.getVehicleId());

        // Lekérjük a jármű aktuális koordinátáit.
        int row = vehicle.getPosition().getRow();
        int column = vehicle.getPosition().getColumn();

        // A jármű irányának megfelelő mozgatás.
        if (vehicle.getOrientation() == Orientation.HORIZONTAL) {
            column += move.getDistance();
        } else {
            row += move.getDistance();
        }

        // Létrehozzuk az új pozíciót.
        Position newPosition = new Position(row, column);

        // Módosítjuk a jármű helyzetét.
        vehicle.setPosition(newPosition);

        // A mozgatás sikeres volt.
        return true;
    }
}