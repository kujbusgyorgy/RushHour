package hu.nye.progtech;

/**
 * A Rush Hour program belépési pontja.
 */
public class Main {

  /**
   * Elindítja a Rush Hour játékot.
   *
   * @param args a parancssori argumentumok
   */
  public static void main(String[] args) {

    // Létrehozzuk a játék objektumát.
    Game game = new Game();

    // Elindítjuk a játékot.
    game.start();
  }
}