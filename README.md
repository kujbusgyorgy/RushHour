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
- Hiányzó vagy hibás pályafájl automatikus kezelése
- Játékos nevének bekérése
- Játéktábla konzolos megjelenítése
- Koordinátaalapú lépésmegadás
- Hibás koordináták kezelése
- Lépések ellenőrzése és végrehajtása
- Számítógépes ellenfél
- Győzelem ellenőrzése
- Játékállás mentése és visszatöltése
- Adatbázis-alapú ranglista
- Naplózás
- Egységtesztelés
- Automatikus tesztlefedettség-ellenőrzés
- Automatikus kódminőség-ellenőrzés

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

A build során automatikusan megtörténik:

- A Checkstyle ellenőrzés
- A forráskód fordítása
- Az egységtesztek futtatása
- A tesztlefedettség ellenőrzése
- A JaCoCo-jelentés elkészítése
- A JAR-fájl elkészítése
- A függőségeket tartalmazó futtatható JAR elkészítése
- A projekt telepítése a helyi Maven-tárolóba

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

## Koordinátaalapú lépésmegadás

A játéktábla oszlopait kisbetűk, a sorait
1-től kezdődő számok jelölik.

Az alapértelmezett játéktábla:

```text
    a b c d e f g h i j k l
  1 G G G . . C . . . . F .
  2 . A A . . C . . . . F .
  3 . . J J . C . E . . . .
  4 H H . . D . . E . . . .
  5 . . . . D . . E B B . .
  6 . . . . . . . . I I I .
```

A pontok az üres mezőket jelölik.

A játékos két koordináta megadásával mozgathat
egy járművet.

A parancs formátuma:

```text
kezdőkoordináta célkoordináta
```

Például:

```text
b2 d2
```

A program megkeresi a b2 mezőn található járművet,
majd a megadott célkoordináta alapján meghatározza
a mozgatás irányát és távolságát.

A példában az A jármű két mezővel jobbra mozdul.

A jármű bármelyik mezője kiválasztható.
A mozgatás során mindig a teljes jármű elmozdul.

A koordináták kis- és nagybetűvel is megadhatók.

## Játék közbeni parancsok

Az alábbi példák az alapértelmezett kezdőpályára
vonatkoznak.

| Parancs | Jelentés |
|---------|----------|
| b2 d2 | Az A jármű mozgatása két mezővel jobbra |
| b2 a2 | Az A jármű mozgatása egy mezővel balra |
| f1 f3 | A C jármű mozgatása két mezővel lefelé |
| e4 e3 | A D jármű mozgatása egy mezővel felfelé |
| SAVE | Az aktuális játékállás mentése |
| EXIT | A saját céljármű kijuttatása |
| MENU | Visszatérés a főmenübe |

## Hibás lépések kezelése

A program ellenőrzi a megadott koordinátákat
és a mozgatás szabályosságát.

A következő esetekben hibaüzenetet jelenít meg:

- Hibás koordinátaformátum
- Táblán kívüli koordináta
- Üres kezdőmező
- Azonos kezdő- és célkoordináta
- Átlós mozgatás
- A jármű tengelyétől eltérő mozgatás
- Másik járművel történő ütközés
- Táblán kívülre történő szabálytalan mozgatás
- Akadályozott kijutás

Hibás lépés esetén a játékos újra megadhatja
a lépését, és nem következik a számítógép.

## Fájlkezelés

| Fájl | Funkció |
|------|---------|
| board.txt | A játék kezdőállapota |
| save.txt | A mentett játékállás |
| rushhour.db | SQLite-adatbázis |
| rushhour.log | Naplófájl |

Amennyiben a board.txt fájl hiányzik vagy hibás,
a program automatikusan létrehozza az alapértelmezett
játéktáblát.

A sikertelen pályabetöltést a program
figyelmeztetésként naplózza.

Az adatbázis és a naplófájl automatikusan létrejön.

A játékállás mentése jelenleg a save.txt fájlba
történik, az emberi játékos körében.

A mentett játékállás a főmenü második
menüpontjával tölthető vissza.

## Adatbázis-kezelés

A program SQLite-adatbázisban tárolja
az emberi játékosok nevét és győzelmeinek számát.

Az adatbázis elérése JDBC segítségével történik.

Új játékos győzelme esetén új rekord jön létre.
Már létező játékos esetén a győzelmek száma növekszik.

A ranglista a győzelmek száma szerint csökkenő
sorrendben jeleníti meg a játékosokat.

Azonos számú győzelem esetén a játékosok
név szerint kerülnek rendezésre.

## A projekt felépítése

- model: a játék adatmodelljei
- service: a játék üzleti logikája
- persistence: fájlkezelés és adatbázis-kezelés
- ui: konzolos megjelenítés és koordinátafeldolgozás
- Game: a játékmenet vezérlése
- Main: az alkalmazás belépési pontja

### Könyvtárszerkezet

```text
RushHour/
├── src/
│   ├── main/
│   │   ├── java/hu/nye/progtech/
│   │   │   ├── model/
│   │   │   ├── persistence/
│   │   │   ├── service/
│   │   │   ├── ui/
│   │   │   ├── Game.java
│   │   │   └── Main.java
│   │   └── resources/
│   │       └── logback.xml
│   └── test/
│       └── java/hu/nye/progtech/
├── board.txt
├── pom.xml
├── README.md
└── .gitignore
```

## Objektumorientált megvalósítás

A projekt objektumorientált szemléletben készült.

A különböző feladatokat önálló osztályok
és csomagok valósítják meg.

A Vehicle osztály megváltoztathatatlan
(immutable) objektumokat hoz létre.

A jármű mozgatásakor nem módosul a meglévő
Vehicle objektum, hanem egy új példány jön létre
a withPosition metódus segítségével.

A Position és Player osztályok szintén
megváltoztathatatlanok, és felülírják az equals,
hashCode és toString metódusokat.

A Move és Score osztályok szintén megvalósítják
az érték szerinti egyenlőség ellenőrzését.

A koordináták feldolgozása a ConsoleUi osztályban
történik, elkülönítve a játék üzleti logikájától.

A Game osztály a játékmenetet vezérli,
a Main osztály pedig kizárólag az alkalmazás
elindításáért felel.

A függőségek konstruktoron keresztüli átadása
elősegíti az osztályok tesztelhetőségét.

## Tesztelés

A projekt JUnit 5 és Mockito segítségével
megvalósított automatizált teszteket tartalmaz.

A tesztek futtatása:

```bash
mvn test
```

### Tesztosztályok

| Tesztosztály | Tesztek száma |
|--------------|--------------:|
| GameTest | 26 |
| BoardTest | 25 |
| PlayerTest | 12 |
| PositionTest | 9 |
| BoardFileManagerTest | 22 |
| DatabaseManagerTest | 9 |
| ScoreRepositoryTest | 9 |
| BoardFactoryTest | 8 |
| ComputerPlayerTest | 9 |
| MoveServiceTest | 9 |
| MoveValidatorTest | 12 |
| WinServiceTest | 16 |
| ConsoleUiTest | 33 |
| Összesen | 199 |

Az egységtesztek többek között ellenőrzik:

- A játéktábla működését
- A járművek szabályos mozgatását
- A járművek megváltoztathatatlanságát
- A győzelmi feltételeket
- A számítógépes ellenfél működését
- Az objektumok érték szerinti egyenlőségét
- A koordináták feldolgozását
- A hibás lépések kezelését
- A fájlkezelést
- A hibás pályafájlok kezelését
- A játékállás mentését és visszatöltését
- Az adatbázis-kezelést
- A ranglista működését
- A játékmenet vezérlését
- Az emberi játékos és a számítógép győzelmét

### Tesztlefedettség

A tesztlefedettség ellenőrzése:

```bash
mvn clean verify
```

A JaCoCo-jelentés elérési útja:

```text
target/site/jacoco/index.html
```

A Maven automatikusan ellenőrzi a minimum
80%-os összesített utasításlefedettséget.

A Game osztály tesztlefedettsége 89%.

A projekt teljesíti a beállított
JaCoCo-lefedettségi követelményt.

### Legutóbbi tesztelési eredmények

| Ellenőrzés | Eredmény |
|------------|----------|
| Tesztosztályok száma | 13 |
| Összes teszt | 199 |
| Sikeres tesztek | 199 |
| Sikertelen tesztek | 0 |
| Futtatási hibák | 0 |
| Kihagyott tesztek | 0 |
| Game tesztlefedettsége | 89% |
| JaCoCo minimumkövetelmény | Teljesítve |
| Checkstyle-szabálysértések | 0 |
| Maven build | BUILD SUCCESS |

## Kódminőség ellenőrzése

A projekt a Google Java Style szabályain alapuló
Checkstyle konfigurációt használja.

A Checkstyle ellenőrzés automatikusan lefut
a Maven build validate fázisában.

Az ellenőrzés külön is futtatható:

```bash
mvn checkstyle:check
```

A Checkstyle hibái és figyelmeztetései
egyaránt megszakítják a buildet.

A legutóbbi ellenőrzés során a Checkstyle
nem talált szabálysértést.

A forráskód magyar nyelvű megjegyzéseket
és Javadoc dokumentációt tartalmaz.

## Naplózás

A program SLF4J és Logback segítségével
naplózza a fontosabb eseményeket.

A naplózott események közé tartoznak:

- Az alkalmazás indítása és leállítása
- A játékosok lépései
- A szabálytalan lépések
- A játékállás mentése
- A győzelmek
- A fájlkezelési hibák
- Az adatbázis-kezelési hibák

A naplófájl neve:

```text
rushhour.log
```

## Verziókezelés

A projekt Git verziókezelést használ,
és nyilvános GitHub-tárolóban érhető el.

A .gitignore fájl kizárja a verziókezelésből
a generált fájlokat, a fordítási eredményeket,
az IDE beállításait, az adatbázist,
a naplófájlokat és a mentett játékállást.

## Fejlesztési környezet

IntelliJ IDEA

## Szerző

Kujbus György

