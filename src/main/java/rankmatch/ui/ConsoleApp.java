package rankmatch.ui;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import rankmatch.model.Card;
import rankmatch.model.Deck;
import rankmatch.model.GameReplay;
import rankmatch.model.TurnResult;
import rankmatch.model.TurnSetup;
import rankmatch.persistence.HighScoreManager;
import rankmatch.persistence.ScoreEntry;
import rankmatch.service.ComputerPlayer;
import rankmatch.service.ProbabilityService;
import rankmatch.service.ScoreCalculator;
import rankmatch.service.TurnEngine;

/** Main menu and game flow. */
public final class ConsoleApp {
    private final ConsoleIO io;
    private final HighScoreManager scores;
    private final Random random;
    private final ComputerPlayer computer;
    private final TurnEngine engine = new TurnEngine();
    private final ProbabilityService probability = new ProbabilityService();
    private GameReplay lastReplay;

    public ConsoleApp(ConsoleIO io, HighScoreManager scores, Random random) {
        this.io = Objects.requireNonNull(io);
        this.scores = Objects.requireNonNull(scores);
        this.random = Objects.requireNonNull(random);
        this.computer = new ComputerPlayer(random);
    }

    /** Runs the main menu until the user exits. */
    public void run() {
        io.println("==============================");
        io.println("        R A N K M A T C H");
        io.println("==============================");
        for (String w : scores.getWarnings()) {
            io.println("[Warning] " + w);
        }
        boolean running = true;
        while (running) {
            io.println();
            io.println("--- Main Menu ---");
            io.println("1. Play Game");
            io.println("2. View High Scores");
            io.println("3. View Last Replay");
            io.println("4. Rules / Stats");
            io.println("5. Exit");
            switch (io.readInt("Choose an option (1-5): ", 1, 5)) {
                case 1:
                    playGame();
                    break;
                case 2:
                    showHighScores();
                    break;
                case 3:
                    if (lastReplay == null) {
                        io.println("No game has been played yet this session.");
                    } else {
                        showReplay(lastReplay);
                    }
                    break;
                case 4:
                    showRules();
                    break;
                default:
                    running = false;
                    break;
            }
        }
        io.println("Thanks for playing RankMatch. Goodbye!");
    }

    private void playGame() {
        int players = io.readInt("Number of players (1-4): ", 1, 4);
        GameReplay replay = new GameReplay();
        List<TurnResult> results = new ArrayList<>();
        for (int i = 1; i <= players; i++) {
            io.println();
            io.println("=== Player " + i + " of " + players + " ===");
            String name = io.readName("Enter your name: ");
            TurnSetup setup = ComputerPlayer.isComputer(name) ? computerSetup(name) : humanSetup(name);
            TurnResult result = playTurn(setup);
            replay.addTurn(result);
            results.add(result);
        }
        lastReplay = replay;
        showRoundSummary(results);
        saveScores(results);

        if (io.readYesNo("\nView high scores now? (y/n): ")) {
            showHighScores();
        }
        if (io.readYesNo("Replay this game step-by-step? (y/n): ")) {
            showReplay(replay);
        }
    }

    private TurnSetup computerSetup(String name) {
        TurnSetup s = computer.chooseSetup(name);
        io.println("Computer player detected. Choosing automatically...");
        io.println("  Target rank : " + s.getTargetRank().getSymbol());
        io.println("  Matches     : " + s.getMatchesRequired());
        io.println("  Guess       : " + s.getGuess() + " (expected value " + s.getMatchesRequired()
                + " x 53 / 5, rounded)");
        return s;
    }

    private TurnSetup humanSetup(String name) {
        io.println("Hello, " + name + "!");
        var rank = io.readRank("Target rank (A, 2-10, J, Q, K): ");
        int matches = io.readInt("Rank matches required (2, 3 or 4): ",
                TurnSetup.MIN_MATCHES, TurnSetup.MAX_MATCHES);
        io.println(probability.hint(matches));
        int guess = io.readInt("Guess how many cards will be dealt (" + matches + "-" + Deck.SIZE + "): ",
                matches, Deck.SIZE);
        return new TurnSetup(name, rank, matches, guess);
    }

    private TurnResult playTurn(TurnSetup s) {
        io.println();
        io.println("Shuffling a fresh deck for " + s.getPlayerName() + "...");
        io.println("Looking for " + s.getMatchesRequired() + " x " + s.getTargetRank().getDisplayName()
                + " (guess: " + s.getGuess() + " cards).");
        Deck deck = Deck.shuffled(random);
        TurnResult r = engine.play(s, deck, (pos, card, isMatch, soFar, needed) -> {
            if (isMatch) {
                io.println(String.format("  Card %2d: %-18s MATCH! (%d/%d)", pos, card, soFar, needed));
                if (soFar == needed) {
                    io.println("  -> All matches found!");
                } else {
                    io.println("  -> " + (needed - soFar) + " more to go.");
                }
            } else {
                io.println(String.format("  Card %2d: %-18s no match (%d/%d)", pos, card, soFar, needed));
            }
        });
        int diff = Math.abs(s.getGuess() - r.getCardsDealt());
        io.println();
        io.println("Cards dealt: " + r.getCardsDealt() + ", your guess: " + s.getGuess()
                + ", difference: " + diff);
        io.println("Score = " + diff + " / " + s.getMatchesRequired() + " = "
                + ScoreCalculator.format(r.getScore()));
        io.println(probability.analyse(s.getMatchesRequired(), r.getCardsDealt()));
        return r;
    }

    private void showRoundSummary(List<TurnResult> results) {
        io.println();
        io.println("========== ROUND SUMMARY ==========");
        io.println(String.format("%-20s %-6s %-8s %-6s %-6s %s", "Player", "Rank", "Matches", "Guess", "Dealt",
                "Score"));
        for (TurnResult r : results) {
            TurnSetup s = r.getSetup();
            io.println(String.format("%-20s %-6s %-8d %-6d %-6d %s", s.getPlayerName(),
                    s.getTargetRank().getSymbol(), s.getMatchesRequired(), s.getGuess(), r.getCardsDealt(),
                    ScoreCalculator.format(r.getScore())));
        }
        List<TurnResult> winners = ScoreCalculator.findWinners(results);
        if (results.size() == 1) {
            io.println("Single-player game: your score is " + ScoreCalculator.format(results.get(0).getScore())
                    + ".");
        } else if (winners.size() == 1) {
            io.println("Winner (highest score): " + winners.get(0).getSetup().getPlayerName() + " with "
                    + ScoreCalculator.format(winners.get(0).getScore()) + "!");
        } else {
            StringBuilder sb = new StringBuilder();
            for (TurnResult w : winners) {
                if (sb.length() > 0) {
                    sb.append(", ");
                }
                sb.append(w.getSetup().getPlayerName());
            }
            io.println("It's a tie between " + sb + " on "
                    + ScoreCalculator.format(winners.get(0).getScore()) + "!");
        }
    }

    private void saveScores(List<TurnResult> results) {
        boolean allSaved = true;
        for (TurnResult r : results) {
            allSaved &= scores.addScore(r.getSetup().getMatchesRequired(), r.getSetup().getPlayerName(),
                    r.getScore());
        }
        if (!allSaved) {
            io.println("[Warning] Some scores could not be written to disk and will be lost on exit.");
        }
    }

    private void showHighScores() {
        io.println();
        io.println("========== HIGH SCORES (top " + HighScoreManager.TOP_N + ") ==========");
        for (int m = TurnSetup.MIN_MATCHES; m <= TurnSetup.MAX_MATCHES; m++) {
            io.println("-- " + m + " matches --");
            List<ScoreEntry> top = scores.getTop(m);
            if (top.isEmpty()) {
                io.println("   (no scores yet)");
            }
            int rank = 1;
            for (ScoreEntry e : top) {
                io.println(String.format("   %d. %-20s %s", rank++, e.getName(),
                        ScoreCalculator.format(e.getScore())));
            }
        }
    }

    /** Replays the recorded cards one at a time; nothing is re-shuffled. */
    private void showReplay(GameReplay replay) {
        io.println();
        io.println("========== GAME REPLAY ==========");
        int turnNo = 1;
        for (TurnResult r : replay.getTurns()) {
            TurnSetup s = r.getSetup();
            io.println();
            io.println("Turn " + turnNo++ + ": " + s.getPlayerName() + " | target " + s.getTargetRank().getSymbol()
                    + " | matches " + s.getMatchesRequired() + " | guess " + s.getGuess());
            int matches = 0;
            int pos = 0;
            for (Card c : r.getDealtCards()) {
                pos++;
                io.readLine("  [Enter] for next card... ");
                boolean isMatch = r.getMatchPositions().contains(pos);
                if (isMatch) {
                    matches++;
                }
                io.println(String.format("  Card %2d: %-18s %s", pos, c,
                        isMatch ? "MATCH " + matches + "/" + s.getMatchesRequired() : "-"));
            }
            io.println("  Milestones (card numbers of matches): " + r.getMatchPositions());
            io.println("  Dealt " + r.getCardsDealt() + ", guess " + s.getGuess() + ", score "
                    + ScoreCalculator.format(r.getScore()));
        }
        io.println();
        io.println("End of replay.");
    }

    private void showRules() {
        io.println();
        io.println("========== RULES ==========");
        io.println("1. Choose a target rank and how many matches (2-4) to wait for.");
        io.println("2. Guess how many cards will be dealt from a freshly shuffled deck before that");
        io.println("   many cards of the target rank appear.");
        io.println("3. Score = |guess - dealt| / matches (1 decimal place).");
        io.println("4. As specified, the player with the HIGHEST score wins the round.");
        io.println("5. Name a player 'Computer' to let the computer play automatically.");
        io.println();
        io.println("========== EXPECTED CARDS (52-card deck, 4 per rank) ==========");
        for (int k = TurnSetup.MIN_MATCHES; k <= TurnSetup.MAX_MATCHES; k++) {
            io.println(String.format("  %d matches: expected %.1f cards, std dev %.1f, "
                    + "P(done within %d cards) = %.1f%%",
                    k, probability.expectedCards(k), probability.standardDeviation(k),
                    (int) Math.round(probability.expectedCards(k)),
                    100.0 * probability.probabilityWithin(k, (int) Math.round(probability.expectedCards(k)))));
        }
    }
}
