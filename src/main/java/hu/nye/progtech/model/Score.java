package hu.nye.progtech.model;

import java.util.Objects;

// A ranglista egy bejegyzését tároló értékobjektum.
public final class Score {

    // A játékos neve.
    private final String playerName;

    // A játékos győzelmeinek száma.
    private final int wins;

    // Konstruktor: létrehozza a ranglista bejegyzését.
    public Score(String playerName, int wins) {
        this.playerName = playerName;
        this.wins = wins;
    }

    // Visszaadja a játékos nevét.
    public String getPlayerName() {
        return playerName;
    }

    // Visszaadja a győzelmek számát.
    public int getWins() {
        return wins;
    }

    // Két ranglistabejegyzés tartalmi összehasonlítása.
    @Override
    public boolean equals(Object object) {

        // Ellenőrizzük, hogy ugyanaz-e a két objektum.
        if (this == object) {
            return true;
        }

        // Ellenőrizzük az objektum típusát.
        if (!(object instanceof Score other)) {
            return false;
        }

        // Összehasonlítjuk a nevet és a győzelmek számát.
        return wins == other.wins
                && Objects.equals(playerName, other.playerName);
    }

    // A ranglistabejegyzés hash-értékének előállítása.
    @Override
    public int hashCode() {
        return Objects.hash(playerName, wins);
    }

    // A ranglistabejegyzés szöveges megjelenítése.
    @Override
    public String toString() {
        return playerName + " - " + wins + " gyozelem";
    }
}