package com.mayhoo.ranking;

import com.mayhoo.model.Game;
import com.mayhoo.model.League;
import lombok.Builder;

import java.util.Map;

/**
 * The Markov method: losers vote for the teams that beat them, much like PageRank.
 * <p>
 * Each team spreads its votes over its opponents, by the points they scored against it ({@link Vote#POINTS}) or by
 * the games they won against it ({@link Vote#WINS}; a tie gives each side half a vote). A random voter follows the
 * votes, and with chance 1 - damping jumps to any team. The ratings are where the voter spends its time, and sum to 1.
 * Games without a score always vote by wins. Win chances are fitted.
 *
 * @link <a href="https://press.princeton.edu/books/hardcover/9780691154220/whos-1">Langville and Meyer, "Who's #1?"</a>
 */
@Builder
public final class MarkovRank implements RankingAlgorithm {
    /** What each team votes with. */
    public enum Vote {
        POINTS, WINS
    }

    @Builder.Default
    private final Vote vote = Vote.POINTS;
    /** The chance that the voter follows a vote instead of jumping anywhere; 0.85 by default. */
    @Builder.Default
    private final double damping = 0.85;
    /** The home edge in points, taken off the home team's score before voting; 0 by default. */
    @Builder.Default
    private final double homeAdvantage = 0;
    @Builder.Default
    private final int maxIterations = 10_000;

    @Override
    public String name() {
        return "Markov";
    }

    @Override
    public Ranking rank(League league) {
        if (damping <= 0 || damping >= 1) {
            throw new IllegalArgumentException("Damping must be between 0 and 1, not " + damping);
        }
        TeamIndex index = new TeamIndex(league);
        int n = index.size();
        double[][] votes = new double[n][n];
        for (Game game : league.games()) {
            int i = index.of(game.team1());
            int j = index.of(game.team2());
            if (vote == Vote.POINTS && game.scored()) {
                double[] scores = Stats.adjustedScores(game, homeAdvantage);
                votes[i][j] += scores[1];
                votes[j][i] += scores[0];
            } else {
                votes[i][j] += game.resultFor(game.team2());
                votes[j][i] += game.resultFor(game.team1());
            }
        }
        // column-stochastic: transition[j][i] is the chance of moving from i to j
        double[][] transition = new double[n][n];
        for (int i = 0; i < n; i++) {
            double total = 0;
            for (int j = 0; j < n; j++) {
                total += votes[i][j];
            }
            for (int j = 0; j < n; j++) {
                double follow = total == 0 ? 1d / n : votes[i][j] / total;
                transition[j][i] = damping * follow + (1 - damping) / n;
            }
        }
        double[] ratings = n == 0 ? new double[0] : Matrices.perronVector(transition, maxIterations, 1e-14);
        Map<com.mayhoo.model.Team, Double> values = index.values(ratings);
        return Ranking.of(name(), values, Map.of(), Map.of(), Stats.fitLogistic(league.games(), values), Map.of());
    }
}
