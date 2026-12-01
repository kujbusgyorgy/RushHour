package hu.nye.progtech.service;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Move;
import hu.nye.progtech.model.Orientation;
import hu.nye.progtech.model.Position;
import hu.nye.progtech.model.Vehicle;

/**
 * A szabályos lépések végrehajtásáért felelős osztály.
 */
public class MoveService {

  // A lépések ellenőrzéséért felelős objektum.
  private final MoveValidator moveValidator;

  /**
   * Létrehozza az alapértelmezett lépésellenőrzőt.
   */
  public MoveService() {
    this.moveValidator = new MoveValidator();
  }

  /**
   * Kívülről kapott lépésellenőrzőt használ.
   *
   * @param moveValidator a lépések ellenőrzéséért felelős objektum
   */
  public MoveService(MoveValidator moveValidator) {
    this.moveValidator = moveValidator;
  }

  /**
   * Végrehajtja a megadott szabályos lépést.
   *
   * @param board az aktuális játéktábla
   * @param move a végrehajtandó lépés
   * @return igaz, ha a mozgatás sikeres
   */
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

    // Létrehozunk egy új járműobjektumot az új pozícióval.
    // Az eredeti járműobjektum változatlan marad.
    Vehicle newVehicle = vehicle.withPosition(newPosition);

    // A táblán lecseréljük a régi járművet az újra.
    // Visszaadjuk, hogy sikeres volt-e a csere.
    return board.replaceVehicle(newVehicle);
  }
}