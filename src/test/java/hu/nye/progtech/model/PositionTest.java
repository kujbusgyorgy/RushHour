package hu.nye.progtech.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PositionTest {

  // A konstruktor és a getter metódusok ellenőrzése.
  @Test
  void testConstructorAndGetters() {

    Position position = new Position(2, 4);

    assertEquals(2, position.getRow());
    assertEquals(4, position.getColumn());
  }

  // Az azonos koordinátájú pozíciók egyenlők.
  @Test
  void testEqualPositions() {

    Position first = new Position(1, 3);
    Position second = new Position(1, 3);

    assertEquals(first, second);
  }

  // Eltérő sor esetén a pozíciók nem egyenlők.
  @Test
  void testDifferentRows() {

    Position first = new Position(1, 3);
    Position second = new Position(2, 3);

    assertNotEquals(first, second);
  }

  // Eltérő oszlop esetén a pozíciók nem egyenlők.
  @Test
  void testDifferentColumns() {

    Position first = new Position(1, 3);
    Position second = new Position(1, 4);

    assertNotEquals(first, second);
  }

  // Egy objektum önmagával mindig egyenlő.
  @Test
  void testEqualsSameObject() {

    Position position = new Position(1, 3);

    assertTrue(position.equals(position));
  }

  // Egy pozíció nem lehet egyenlő null értékkel.
  @Test
  void testEqualsNull() {

    Position position = new Position(1, 3);

    assertFalse(position.equals(null));
  }

  // Egy pozíció nem egyenlő más típusú objektummal.
  @Test
  void testEqualsDifferentType() {

    Position position = new Position(1, 3);

    assertFalse(position.equals("Position"));
  }

  // Az egyenlő objektumok hashértéke is megegyezik.
  @Test
  void testEqualPositionsHaveSameHashCode() {

    Position first = new Position(1, 3);
    Position second = new Position(1, 3);

    assertEquals(first.hashCode(), second.hashCode());
  }

  // A szöveges megjelenítés ellenőrzése.
  @Test
  void testToString() {

    Position position = new Position(1, 3);

    assertEquals(
        "Position{row=1, column=3}",
        position.toString());
  }
}