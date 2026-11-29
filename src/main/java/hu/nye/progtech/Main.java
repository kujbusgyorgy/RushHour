package hu.nye.progtech;

// A program belépési pontját tartalmazó osztály.
public class Main {

    // A program futtatása innen indul.
    public static void main(String[] args) {

        // Létrehozzuk a játékot vezérlő objektumot.
        Game game = new Game();

        // Elindítjuk a játékot.
        game.start();
    }
}