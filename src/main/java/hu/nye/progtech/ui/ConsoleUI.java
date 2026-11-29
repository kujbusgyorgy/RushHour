package hu.nye.progtech.ui;

import hu.nye.progtech.model.Board;

// A játék konzolos megjelenítéséért felel.
public class ConsoleUI {

    // A játéktábla megjelenítése.
    public void printBoard(Board board) {

        // Lekérjük a tábla aktuális állapotát.
        char[][] grid = board.createGrid();

        // Helyet hagyunk a sorok számozásának.
        System.out.print("    ");

        // Az oszlopok betűjeleinek kiírása.
        for (int column = 0; column < board.getColumns(); column++) {
            System.out.print((char) ('a' + column) + " ");
        }

        System.out.println();

        // Végigmegyünk a tábla sorain.
        for (int row = 0; row < board.getRows(); row++) {

            // A sor számának kiírása 1-től kezdve.
            System.out.printf("%3d ", row + 1);

            // Végigmegyünk az adott sor oszlopain.
            for (int column = 0; column < board.getColumns(); column++) {

                // Kiírjuk az adott mező tartalmát.
                System.out.print(grid[row][column] + " ");
            }

            // A következő sorba lépünk.
            System.out.println();
        }
    }
}