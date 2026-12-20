package com.mayhoo.ranking;

import com.mayhoo.model.Game;
import com.mayhoo.model.League;
import com.mayhoo.model.Team;
import lombok.Builder;

import java.util.HashMap;
import java.util.Map;

/**
 * The Offense-Defense method: a good offense scores a lot against good defenses, and a good defense allows little
 * against good offenses.
 * <p>
 * Offense and defense ratings are worked out from each other until they settle: offense(j) = Σ points j scored
 * against i / defense(i), and defense(i) = Σ points scored against i by j / offense(j). A higher offense is better and
 * a lower defense is better; the overall rating is offense / defense. Every game must have a score. Win chances are
 * fitted.
 *
 * @link <a href="https://press.princeton.edu/books/hardcover/9780691154220/whos-1">Langville and Meyer, "Who's #1?"</a>
 */
@Builder
public final class OffenseDefenseRank implements RankingAlgorithm {
    /** {@link Rating#details()} key: the offense rating, higher is better. */
    public static final String OFFENSE = "offense";
    /** {@link Rating#details()} key: the defense rating, lower is better. */
    public static final String DEFENSE = "defense";
    private static final double CONVERGED = 1e-10;

    /** The home edge in points, taken off the home team's score; 0 by default. */
    @Builder.Default
    private final double homeAdvantage = 0;
    @Builder.Default
    private final int maxIterations = 10_000;

    @Override
    public String name() {
        return "Offense-Defense";
    }

    @Override
    public Ranking rank(League league) {
        for (Game game : league.games()) {
            if (!game.scored()) {
                throw new IllegalArgumentException("Offense-Defense needs a score for every game; " + game
                        + " has none. Colley, Bradley-Terry or Markov with Vote.WINS work without scores.");
            }
        }
        TeamIndex index = new TeamIndex(league);
        int n = index.size();
        double[][] against = new double[n][n]; // against[i][j]: points j scored against i
        for (Game game : league.games()) {
            int i = index.of(game.team1());
            int j = index.of(game.team2());
            double[] scores = Stats.adjustedScores(game, homeAdvantage);
            against[i][j] += scores[1];
            against[j][i] += scores[0];
        }
        // A small amount everywhere keeps every team connected, as Langville and Meyer suggest.
        double nudge = 0.01;
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (i != j) {
                    against[i][j] += nudge;
                }
            }
        }
        double[] defense = new double[n];
        double[] offense = new double[n];
        java.util.Arrays.fill(defense, 1);
        for (int iteration = 0; iteration < maxIterations; iteration++) {
            for (int j = 0; j < n; j++) {
                double sum = 0;
                for (int i = 0; i < n; i++) {
                    sum += against[i][j] / defense[i];
                }
                offense[j] = sum;
            }
            double change = 0;
            for (int i = 0; i < n; i++) {
                double sum = 0;
                for (int j = 0; j < n; j++) {
                    sum += against[i][j] / offense[j];
                }
                change = Math.max(change, Math.abs(sum - defense[i]) / sum);
                defense[i] = sum;
            }
            if (change < CONVERGED) {
                break;
            }
        }
        Map<Team, Double> values = new HashMap<>();
        Map<Team, Map<String, Double>> details = new HashMap<>();
        for (int i = 0; i < n; i++) {
            Team team = index.teams.get(i);
            values.put(team, n == 1 ? 1 : offense[i] / defense[i]);
            details.put(team, Map.of(OFFENSE, offense[i], DEFENSE, defense[i]));
        }
        return Ranking.of(name(), values, Map.of(), details, Stats.fitLogistic(league.games(), values), Map.of());
    }
}
