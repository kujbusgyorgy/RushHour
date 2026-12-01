package hu.nye.progtech.service;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Move;
import hu.nye.progtech.model.Orientation;
import hu.nye.progtech.model.Vehicle;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * A számítógépes ellenfél működéséért felel.
 */
public class ComputerPlayer {

  // A lépések szabályosságát ellenőrző objektum.
  private final MoveValidator moveValidator;

  // A véletlenszerű választáshoz szükséges objektum.
  private final Random random;

  // Konstruktor: létrehozza a gépi ellenfelet.
  public ComputerPlayer() {
    this(new MoveValidator(), new Random());
  }

  // Konstruktor: lehetővé teszi a függőségek átadását.
  public ComputerPlayer(MoveValidator moveValidator, Random random) {
    this.moveValidator = moveValidator;
    this.random = random;
  }

  /**
   * Összegyűjti egy jármű összes szabályos lépését.
   *
   * @param board az aktuális játéktábla
   * @param vehicle a vizsgált jármű
   * @return a jármű szabályos lépéseinek listája
   */
  public List<Move> getPossibleMoves(Board board, Vehicle vehicle) {

    // A lehetséges lépések tárolására szolgáló lista.
    List<Move> possibleMoves = new ArrayList<>();

    // Meghatározzuk a maximális mozgatási távolságot.
    int maxDistance;

    if (vehicle.getOrientation() == Orientation.HORIZONTAL) {
      maxDistance = board.getColumns() - vehicle.getLength();
    } else {
      maxDistance = board.getRows() - vehicle.getLength();
    }

    // Megvizsgáljuk a pozitív és negatív irányú lépéseket.
    for (int distance = -maxDistance;
         distance <= maxDistance; distance++) {

      // A nulla távolságot kihagyjuk.
      if (distance == 0) {
        continue;
      }

      // Létrehozzuk a vizsgálandó lépést.
      Move move = new Move(vehicle.getId(), distance);

      // Csak a szabályos lépéseket tároljuk el.
      if (moveValidator.isValidMove(board, move)) {
        possibleMoves.add(move);
      }
    }

    // Visszaadjuk az összes szabályos lépést.
    return possibleMoves;
  }

  /**
   * Véletlenszerű szabályos lépést választ.
   *
   * @param board az aktuális játéktábla
   * @return a kiválasztott lépés, vagy null, ha nincs szabályos lépés
   */
  public Move chooseMove(Board board) {

    // Lekérjük a táblán található járművek listáját.
    List<Vehicle> candidates = board.getVehicles();

    // Addig keresünk, amíg van vizsgálható jármű.
    while (!candidates.isEmpty()) {

      // Véletlenszerűen kiválasztunk egy járművet.
      int vehicleIndex = random.nextInt(candidates.size());

      Vehicle vehicle = candidates.get(vehicleIndex);

      // Lekérjük a kiválasztott jármű szabályos lépéseit.
      List<Move> possibleMoves = getPossibleMoves(board, vehicle);

      // Ha a jármű mozgatható, választunk egy lépést.
      if (!possibleMoves.isEmpty()) {

        int moveIndex = random.nextInt(possibleMoves.size());

        return possibleMoves.get(moveIndex);
      }

      // A nem mozgatható járművet kivesszük a jelöltek közül.
      candidates.remove(vehicleIndex);
    }

    // Ha egyetlen jármű sem mozgatható, nincs lehetséges lépés.
    return null;
  }
}