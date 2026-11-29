# Rush Hour

## A projekt bemutatása

A projekt a Programozási technológiák tantárgy
keretében készült Java nyelven.

Az alkalmazás egy parancssoros, kétszemélyes
Rush Hour stratégiai játék, amelyben a felhasználó
egy számítógépes ellenfél ellen játszik.

## Játékszabályok

- Az alapértelmezett játéktábla mérete 6x12.
- A játékot az emberi játékos kezdi.
- Az emberi játékos céljárműve az A.
- A számítógép céljárműve a B.
- Az A járműnek a jobb oldalon kell kijutnia.
- A B járműnek a bal oldalon kell kijutnia.
- A járművek csak a saját tengelyük mentén mozoghatnak.
- A járművek nem ugorhatnak át más járműveken.
- A játékosok bármelyik járművet mozgathatják.
- A számítógép véletlenszerű szabályos lépéseket hajt végre,
  illetve győzelmi lehetőség esetén kijut a pályáról.
- Az a játékos nyer, aki elsőként kijuttatja
  a saját céljárművét.

## Funkcionalitások

- Új játék indítása
- Kezdőpálya betöltése szövegfájlból
- Alapértelmezett pálya létrehozása
- Játékos nevének bekérése
- Játéktábla konzolos megjelenítése
- Lépések ellenőrzése és végrehajtása
- Számítógépes ellenfél
- Győzelem ellenőrzése
- Játékállás mentése és visszatöltése
- Adatbázis-alapú ranglista
- Naplózás
- Egységtesztelés

## Felhasznált technológiák

- Java 21
- Apache Maven
- JUnit 5
- Mockito
- JaCoCo
- Checkstyle
- SLF4J
- Logback
- SQLite
- JDBC
- Git és GitHub

## Rendszerkövetelmények

- Java Development Kit (JDK) 21
- Apache Maven

## Fordítás és telepítés

A projekt főkönyvtárában futtatandó parancs:

```bash
mvn clean install
```

## A játék indítása

A fordítást követően az alkalmazás a következő
paranccsal indítható:

```bash
java -jar target/rushhour-1.0-SNAPSHOT-jar-with-dependencies.jar
```

## Főmenü

| Menüpont | Funkció |
|----------|---------|
| 1 | Új játék indítása |
| 2 | Mentett játék betöltése |
| 3 | Ranglista megjelenítése |
| 0 | Kilépés |

## Játék közbeni parancsok

| Parancs | Jelentés |
|---------|----------|
| A 2 | Az A jármű mozgatása két mezővel jobbra |
| A -2 | Az A jármű mozgatása két mezővel balra |
| C 1 | A függőleges C jármű mozgatása lefelé |
| C -1 | A függőleges C jármű mozgatása felfelé |
| SAVE | Az aktuális játékállás mentése |
| EXIT | A saját céljármű kijuttatása |
| MENU | Visszatérés a főmenübe |

## Fájlkezelés

- board.txt: a játék kezdőállapota
- save.txt: a mentett játékállás
- rushhour.db: SQLite-adatbázis
- rushhour.log: naplófájl

Az adatbázis és a naplófájl automatikusan létrejön.

## A projekt felépítése

- model: a játék adatmodelljei
- service: a játék üzleti logikája
- persistence: fájlkezelés és adatbázis-kezelés
- ui: konzolos megjelenítés
- Game: a játékmenet vezérlése
- Main: az alkalmazás belépési pontja

## Tesztelés

A tesztek futtatása:

```bash
mvn test
```

A tesztlefedettség ellenőrzése:

```bash
mvn clean verify
```

A JaCoCo-jelentés elérési útja:

target/site/jacoco/index.html

A projekt mért utasításlefedettsége 87%.

A Maven automatikusan ellenőrzi a minimum
80%-os összesített tesztlefedettséget.

## Kódminőség ellenőrzése

```bash
mvn checkstyle:check
```

## Fejlesztési környezet

IntelliJ IDEA

## Szerző

Kujbus György

