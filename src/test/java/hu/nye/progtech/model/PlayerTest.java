package hu.nye.progtech.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PlayerTest {

  // A konstruktor és a getter metódusok ellenőrzése.
  @Test
  void testConstructorAndGetters() {

    Player player = new Player("Peter", 'A', false);

    assertEquals("Peter", player.getName());
    assertEquals('A', player.getVehicleId());
    assertFalse(player.isComputer());
  }

  // A számítógépes játékos ellenőrzése.
  @Test
  void testComputerPlayer() {

    Player player = new Player("Computer", 'B', true);

    assertEquals("Computer", player.getName());
    assertEquals('B', player.getVehicleId());
    assertTrue(player.isComputer());
  }

  // Az azonos adatokkal rendelkező játékosok egyenlők.
  @Test
  void testEqualPlayers() {

    Player first = new Player("Peter", 'A', false);
    Player second = new Player("Peter", 'A', false);

    assertEquals(first, second);
  }

  // Eltérő név esetén a játékosok nem egyenlők.
  @Test
  void testDifferentNames() {

    Player first = new Player("Peter", 'A', false);
    Player second = new Player("Adam", 'A', false);

    assertNotEquals(first, second);
  }

  // Eltérő céljármű esetén a játékosok nem egyenlők.
  @Test
  void testDifferentVehicleIds() {

    Player first = new Player("Peter", 'A', false);
    Player second = new Player("Peter", 'B', false);

    assertNotEquals(first, second);
  }

  // Eltérő játékostípus esetén a játékosok nem egyenlők.
  @Test
  void testDifferentComputerValues() {

    Player first = new Player("Peter", 'A', false);
    Player second = new Player("Peter", 'A', true);

    assertNotEquals(first, second);
  }

  // Egy objektum önmagával mindig egyenlő.
  @Test
  void testEqualsSameObject() {

    Player player = new Player("Peter", 'A', false);

    assertTrue(player.equals(player));
  }

  // Egy játékos nem lehet egyenlő null értékkel.
  @Test
  void testEqualsNull() {

    Player player = new Player("Peter", 'A', false);

    assertFalse(player.equals(null));
  }

  // Egy játékos nem egyenlő más típusú objektummal.
  @Test
  void testEqualsDifferentType() {

    Player player = new Player("Peter", 'A', false);

    assertFalse(player.equals("Peter"));
  }

  // Az egyenlő játékosok hashértéke is megegyezik.
  @Test
  void testEqualPlayersHaveSameHashCode() {

    Player first = new Player("Peter", 'A', false);
    Player second = new Player("Peter", 'A', false);

    assertEquals(first.hashCode(), second.hashCode());
  }

  // Ellenőrizzük a null értékű nevek kezelését.
  @Test
  void testEqualsWithNullNames() {

    Player first = new Player(null, 'A', false);
    Player second = new Player(null, 'A', false);

    assertEquals(first, second);
  }

  // A játékos szöveges megjelenítésének ellenőrzése.
  @Test
  void testToString() {

    Player player = new Player("Peter", 'A', false);

    assertEquals(
        "Player{name=Peter, vehicleId=A, computer=false}",
        player.toString());
  }
}