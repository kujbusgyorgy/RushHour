package hu.nye.progtech.service;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Move;
import hu.nye.progtech.model.Orientation;
import hu.nye.progtech.model.Player;
import hu.nye.progtech.model.Vehicle;

/**
 * A győzelmi feltételek ellenőrzéséért felel.
 */
public class WinService {

  /**
   * Ellenőrzi, hogy a játékos kijuthat-e a tábláról.
   *
   * @param board az aktuális játéktábla
   * @param player a vizsgált játékos
   * @return true, ha a kijárathoz vezető út szabad, egyébként false
   */
  public boolean canExit(Board board, Player player) {

    // Megkeressük a játékos céljárművét.
    Vehicle vehicle = board.findVehicle(player.getVehicleId());

    // Csak létező, vízszintes jármű hagyhatja el a táblát.
    if (vehicle == null
        || vehicle.getOrientation() != Orientation.HORIZONTAL) {
      return false;
    }

    // Lekérjük a jármű koordinátáit.
    int row = vehicle.getPosition().getRow();
    int column = vehicle.getPosition().getColumn();

    // Lekérjük a tábla aktuális állapotát.
    char[][] grid = board.createGrid();

    // A számítógép a bal oldali kijáratot használja.
    if (player.isComputer()) {

      // Ellenőrizzük a járműtől balra lévő mezőket.
      for (int i = column - 1; i >= 0; i--) {
        if (grid[row][i] != '.') {
          return false;
        }
      }

    } else {

      // Az emberi játékos a jobb oldali kijáratot használja.
      int startColumn = column + vehicle.getLength();

      // Ellenőrizzük a járműtől jobbra lévő mezőket.
      for (int i = startColumn; i < board.getColumns(); i++) {
        if (grid[row][i] != '.') {
          return false;
        }
      }
    }

    // A kijárathoz vezető út szabad.
    return true;
  }

  /**
   * Kiszámítja a teljes kijutáshoz szükséges távolságot.
   *
   * @param board az aktuális játéktábla
   * @param player a vizsgált játékos
   * @return a kijutási távolság, vagy 0, ha a jármű nem létezik
   */
  public int getExitDistance(Board board, Player player) {

    Vehicle vehicle = board.findVehicle(player.getVehicleId());

    // Nem létező jármű esetén nincs kijutási távolság.
    if (vehicle == null) {
      return 0;
    }

    int column = vehicle.getPosition().getColumn();

    // A számítógép balra hagyja el a táblát.
    if (player.isComputer()) {
      return -(column + vehicle.getLength());
    }

    // Az emberi játékos jobbra hagyja el a táblát.
    return board.getColumns() - column;
  }

  /**
   * Ellenőrzi, hogy a megadott lépés győztes lépés-e.
   *
   * @param board az aktuális játéktábla
   * @param player a lépést végrehajtó játékos
   * @param move az ellenőrizendő lépés
   * @return true, ha a lépés győzelmet eredményez, egyébként false
   */
  public boolean isWinningMove(Board board, Player player, Move move) {

    // Csak a saját céljárművel lehet győzni.
    if (move.getVehicleId() != player.getVehicleId()) {
      return false;
    }

    // Ellenőrizzük a kijárathoz vezető utat.
    if (!canExit(board, player)) {
      return false;
    }

    // Ellenőrizzük a kijutáshoz szükséges távolságot.
    return move.getDistance() == getExitDistance(board, player);
  }

  /**
   * Végrehajtja a győztes lépést, és eltávolítja a céljárművet.
   *
   * @param board az aktuális játéktábla
   * @param player a lépést végrehajtó játékos
   * @param move a végrehajtandó lépés
   * @return true, ha a kijutás sikeres, egyébként false
   */
  public boolean executeWinningMove(
      Board board, Player player, Move move) {

    // Szabálytalan kijutást nem engedélyezünk.
    if (!isWinningMove(board, player, move)) {
      return false;
    }

    // A kijutott jármű eltávolítása a tábláról.
    return board.removeVehicle(player.getVehicleId());
  }
}