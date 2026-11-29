package hu.nye.progtech.model;

// Egy pozíciót tárol a játéktáblán.
public class Position {

    // A pozíció sorának száma.
    private final int row;

    // A pozíció oszlopának száma.
    private final int column;

    // Konstruktor: létrehozza a pozíciót a megadott adatokkal.
    public Position(int row, int column) {
        this.row = row;
        this.column = column;
    }

    // Visszaadja a sor számát.
    public int getRow() {
        return row;
    }

    // Visszaadja az oszlop számát.
    public int getColumn() {
        return column;
    }
}