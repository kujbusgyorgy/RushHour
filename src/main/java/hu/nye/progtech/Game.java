package hu.nye.progtech;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Move;
import hu.nye.progtech.model.Player;
import hu.nye.progtech.model.Score;
import hu.nye.progtech.persistence.BoardFileManager;
import hu.nye.progtech.persistence.DatabaseManager;
import hu.nye.progtech.persistence.ScoreRepository;
import hu.nye.progtech.service.ComputerPlayer;
import hu.nye.progtech.service.MoveService;
import hu.nye.progtech.service.WinService;
import hu.nye.progtech.ui.ConsoleUi;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * A teljes játékmenet vezérléséért felelős osztály.
 */
public class Game {

  // A program eseményeinek naplózására szolgáló objektum.
  private static final Logger LOGGER =
      LoggerFactory.getLogger(Game.class);

  // A kezdőpálya és a mentés konfigurálható fájlneve.
  private final String boardFile;
  private final String saveFile;

  // A játék működéséhez szükséges objektumok.
  private final Scanner scanner;
  private final ConsoleUi consoleUi;
  private final BoardFileManager boardFileManager;
  private final MoveService moveService;
  private final WinService winService;
  private final ComputerPlayer computerPlayer;
  private final DatabaseManager databaseManager;
  private final ScoreRepository scoreRepository;

  /**
   * Létrehozza a játékot az alapértelmezett beállításokkal.
   */
  public Game() {

    // A normál játék az eredeti fájlokat és adatbázist használja.
    this("board.txt", "save.txt", new DatabaseManager());
  }

  /**
   * Létrehozza a játékot egyedi fájlokkal és adatbázissal.
   *
   * @param boardFile a kezdőpálya fájlneve
   * @param saveFile a mentés fájlneve
   * @param databaseManager az adatbázis-kezelő objektum
   */
  public Game(String boardFile, String saveFile,
              DatabaseManager databaseManager) {

    // Eltároljuk a megadott fájlneveket.
    this.boardFile = boardFile;
    this.saveFile = saveFile;

    // Létrehozzuk a játék működéséhez szükséges objektumokat.
    scanner = new Scanner(System.in);
    consoleUi = new ConsoleUi();
    boardFileManager = new BoardFileManager();
    moveService = new MoveService();
    winService = new WinService();
    computerPlayer = new ComputerPlayer();

    // A paraméterként kapott adatbázis-kezelőt használjuk.
    this.databaseManager = databaseManager;

    // Létrehozzuk a ranglista kezeléséért felelős objektumot.
    scoreRepository = new ScoreRepository(databaseManager);
  }

  /**
   * Elindítja a játékot, inicializálja az adatbázist
   * és megjeleníti a főmenüt.
   */
  public void start() {

    LOGGER.info("A RushHour program elindult.");

    // Az adatbázis inicializálása.
    try {
      databaseManager.initializeDatabase();

    } catch (SQLException exception) {

      LOGGER.error("Adatbazis inicializalasi hiba.",
          exception);

      System.out.println("Adatbazis hiba!");
      return;
    }

    // A főmenü addig fut, amíg a játékos ki nem lép.
    boolean running = true;

    while (running) {

      printMenu();

      if (!scanner.hasNextLine()) {
        break;
      }

      String choice = scanner.nextLine().trim();

      switch (choice) {

        case "1" -> startNewGame();

        case "2" -> loadSavedGame();

        case "3" -> printHighScores();

        case "0" -> running = false;

        default -> System.out.println("Ervenytelen valasztas!");
      }
    }

    LOGGER.info("A RushHour program leallt.");

    System.out.println("Viszontlatasra!");
  }

  // A főmenü megjelenítése.
  private void printMenu() {

    System.out.println();
    System.out.println("==========================");
    System.out.println("         RUSH HOUR");
    System.out.println("==========================");
    System.out.println("1. Uj jatek");
    System.out.println("2. Mentett jatek betoltese");
    System.out.println("3. Ranglista");
    System.out.println("0. Kilepes");
    System.out.print("Valasztas: ");
  }

  // Új játék indítása.
  private void startNewGame() {

    try {

      // Betöltjük a kezdőpályát.
      Board board =
          boardFileManager.loadOrDefault(boardFile);

      // Bekérjük a játékos nevét.
      String playerName = readPlayerName();

      LOGGER.info("Uj jatek indult: {}", playerName);

      // Elindítjuk a játékmenetet.
      play(board, playerName);

    } catch (IOException exception) {

      LOGGER.error("A kezdopalya betoltese sikertelen.",
          exception);

      System.out.println("A palya nem toltheto be!");
    }
  }

  // Korábban mentett játék betöltése.
  private void loadSavedGame() {

    try {

      // Betöltjük a mentett játéktáblát.
      Board board =
          boardFileManager.loadBoard(saveFile);

      // Bekérjük a játékos nevét.
      String playerName = readPlayerName();

      LOGGER.info("Mentett jatek betoltve.");

      // Folytatjuk a játékot.
      play(board, playerName);

    } catch (IOException exception) {

      LOGGER.error("A mentett jatek betoltese sikertelen.",
          exception);

      System.out.println("Nincs betoltheto mentes!");
    }
  }

  // A játékos nevének bekérése.
  private String readPlayerName() {

    while (true) {

      System.out.print("Add meg a neved: ");

      if (!scanner.hasNextLine()) {
        return "Jatekos";
      }

      String name = scanner.nextLine().trim();

      // Üres nevet nem fogadunk el.
      if (!name.isEmpty()) {
        return name;
      }

      System.out.println("A nev nem lehet ures!");
    }
  }

  // A teljes játékmenet vezérlése.
  private void play(Board board, String playerName) {

    // Az emberi játékos létrehozása.
    Player human = new Player(playerName, 'A', false);

    // A számítógépes játékos létrehozása.
    Player computer = new Player("Szamitogep", 'B', true);

    // A játék szabályainak megjelenítése.
    printInstructions();

    // A játék addig fut, amíg valaki nem nyer,
    // vagy az emberi játékos ki nem lép.
    while (true) {

      // Megjelenítjük az aktuális játéktáblát.
      consoleUi.printBoard(board);

      System.out.println();
      System.out.println(human.getName() + " kovetkezik.");

      // Bekérjük az emberi játékos lépését.
      Move humanMove = readHumanMove(board);

      // Null esetén a játékos visszalépett a főmenübe.
      if (humanMove == null) {
        return;
      }

      // Ellenőrizzük, hogy győztes lépés történt-e.
      if (winService.executeWinningMove(
          board, human, humanMove)) {

        consoleUi.printBoard(board);

        System.out.println("Gratulalok, nyertel!");

        LOGGER.info("A jatekos nyert: {}",
            human.getName());

        // Elmentjük a győzelmet az adatbázisba.
        saveWinner(human.getName());

        return;
      }

      // Végrehajtjuk az emberi játékos normál lépését.
      if (!moveService.moveVehicle(board, humanMove)) {

        System.out.println("Szabalytalan lepes!");

        // Hibás lépés esetén újra az ember következik.
        continue;
      }

      LOGGER.info("Emberi jatekos lepese: {}", humanMove);

      // Megjelenítjük az ember lépése utáni táblát.
      consoleUi.printBoard(board);

      System.out.println();
      System.out.println("A szamitogep kovetkezik.");

      // Ellenőrizzük, hogy a számítógép kijuthat-e.
      if (winService.canExit(board, computer)) {

        // Meghatározzuk a kijutáshoz szükséges távolságot.
        int distance =
            winService.getExitDistance(board, computer);

        // Létrehozzuk a számítógép győztes lépését.
        Move winningMove =
            new Move(computer.getVehicleId(), distance);

        // Végrehajtjuk a győztes lépést.
        if (winService.executeWinningMove(
            board, computer, winningMove)) {

          consoleUi.printBoard(board);

          System.out.println("A szamitogep nyert!");

          LOGGER.info("A szamitogep megnyerte a jatekot.");

          return;
        }
      }

      // A számítógép véletlenszerű lépést választ.
      Move computerMove =
          computerPlayer.chooseMove(board);

      // Ellenőrizzük, hogy van-e lehetséges lépése.
      if (computerMove == null) {

        System.out.println("Nincs lehetseges lepes.");
        System.out.println("A jatek veget ert.");

        LOGGER.info("A jatek lepeslehetoseg nelkul veget ert.");

        return;
      }

      // Végrehajtjuk a számítógép lépését.
      if (moveService.moveVehicle(board, computerMove)) {

        System.out.println(
            "A szamitogep lepese: " + computerMove);

        LOGGER.info("Szamitogep lepese: {}", computerMove);
      }
    }
  }

  // A játék szabályainak megjelenítése.
  private void printInstructions() {

    System.out.println();
    System.out.println("========== SZABALYOK ==========");
    System.out.println("A: a te jarmuved.");
    System.out.println("B: a szamitogep jarmuve.");
    System.out.println("Az A jarmu jobbra hagyhatja el a palyat.");
    System.out.println("A B jarmu balra hagyhatja el a palyat.");

    // A koordinátaalapú lépésmegadás ismertetése.
    System.out.println("A lepes formatuma: kezdo- es celkoordinata");
    System.out.println("Pelda: b2 d2");
    System.out.println("Az oszlopokat betuk jelolik.");
    System.out.println("A sorokat szamok jelolik.");
    System.out.println("A jarmu barmelyik mezoje kivalaszthato.");
    System.out.println("A jarmu csak a sajat iranyaban mozoghat.");

    // A különleges parancsok megjelenítése.
    System.out.println("EXIT - kijutas a celjarmuvel");
    System.out.println("SAVE - jatek mentese");
    System.out.println("MENU - vissza a fomenube");
    System.out.println("===============================");
  }

  // Az emberi játékos lépésének bekérése.
  private Move readHumanMove(Board board) {

    while (true) {

      // Bekérjük a koordinátákat vagy egy különleges parancsot.
      System.out.print("Lepes (pl. b2 d2): ");

      if (!scanner.hasNextLine()) {
        return null;
      }

      String input = scanner.nextLine().trim();

      // Visszalépés a főmenübe.
      if (input.equalsIgnoreCase("MENU")) {
        return null;
      }

      // Az aktuális játéktábla mentése.
      if (input.equalsIgnoreCase("SAVE")) {

        saveGame(board);

        continue;
      }

      // Kijutási parancs kezelése.
      if (input.equalsIgnoreCase("EXIT")) {

        Player human = new Player("Jatekos", 'A', false);

        if (winService.canExit(board, human)) {

          int distance =
              winService.getExitDistance(board, human);

          return new Move('A', distance);
        }

        System.out.println("A kijarat meg nem szabad!");

        continue;
      }

      try {

        // A konzolos felület feldolgozza a két koordinátát.
        // A koordinátákból létrehozza a Move objektumot.
        return consoleUi.parseMove(input, board);

      } catch (IllegalArgumentException exception) {

        // Hibás koordináta vagy mozgatási irány esetén
        // megjelenítjük a konkrét hibaüzenetet.
        System.out.println(exception.getMessage());

        // A hibás parancsot naplózzuk.
        LOGGER.warn("Ervenytelen lepes: {}. Hiba: {}",
            input, exception.getMessage());

        // A ciklus újra bekéri a játékos lépését.
      }
    }
  }

  // A játék aktuális állapotának mentése.
  private void saveGame(Board board) {

    try {

      // A konfigurált mentési fájlba írjuk a játéktáblát.
      boardFileManager.saveBoard(board, saveFile);

      System.out.println("A jatek sikeresen elmentve!");

      LOGGER.info("A jatek mentese sikeres.");

    } catch (IOException exception) {

      LOGGER.error("A jatek mentese sikertelen.",
          exception);

      System.out.println("Nem sikerult a mentes!");
    }
  }

  // Az emberi játékos győzelmének mentése.
  private void saveWinner(String playerName) {

    try {

      scoreRepository.saveWin(playerName);

      System.out.println("A gyozelem elmentve!");

    } catch (SQLException exception) {

      LOGGER.error("A gyozelem mentese sikertelen.",
          exception);

      System.out.println("A gyozelmet nem sikerult menteni!");
    }
  }

  // A ranglista megjelenítése.
  private void printHighScores() {

    try {

      // Lekérjük a ranglista bejegyzéseit.
      List<Score> scores =
          scoreRepository.getHighScores();

      System.out.println();
      System.out.println("========== RANGLISTA ==========");

      // Ellenőrizzük, hogy üres-e a ranglista.
      if (scores.isEmpty()) {

        System.out.println("Meg nincs elmentett gyozelem.");

        return;
      }

      // A helyezések számozása.
      int position = 1;

      // Megjelenítjük a ranglista összes bejegyzését.
      for (Score score : scores) {

        System.out.println(
            position + ". "
                + score.getPlayerName()
                + " - "
                + score.getWins()
                + " gyozelem"
        );

        position++;
      }

    } catch (SQLException exception) {

      LOGGER.error("A ranglista lekerdezese sikertelen.",
          exception);

      System.out.println("A ranglista nem erheto el!");
    }
  }
}