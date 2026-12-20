package com.mayhoo.ranking;

import com.mayhoo.model.Game;
import com.mayhoo.model.League;
import lombok.Builder;

import java.util.Map;

/**
 * James Keener's method: a team is strong when it does well against strong teams.
 * <p>
 * For each pair that met, the share of points team i took, (S_ij + 1) / (S_ij + S_ji + 2), is skewed so that
 * blowouts don't count for too much and divided by the games i played. The ratings are the Perron vector of that
 * matrix: each team's rating is proportional to its shares against others, weighted by their ratings. Ratings sum to
 * 1. A game without a score counts a win as 1 point and a tie as half. Win chances are fitted.
 *
 * @link <a href="https://doi.org/10.1137/1035004">Keener, "The Perron-Frobenius theorem and the ranking of football
 * teams", SIAM Review 35 (1993)</a>
 */
@Builder
public final class KeenerRank implements RankingAlgorithm {
    /** The home edge in points, taken off the home team's score before rating; 0 by default. */
    @Builder.Default
    private final double homeAdvantage = 0;
    /** Most power-iteration passes. */
    @Builder.Default
    private final int maxIterations = 10_000;

    @Override
    public String name() {
        return "Keener";
    }

    @Override
    public Ranking rank(League league) {
        TeamIndex index = new TeamIndex(league);
        int n = index.size();
        double[][] points = new double[n][n];
        boolean[][] met = new boolean[n][n];
        int[] games = new int[n];
        for (Game game : league.games()) {
            int i = index.of(game.team1());
            int j = index.of(game.team2());
            double[] scores = game.scored() ? Stats.adjustedScores(game, homeAdvantage)
                    : new double[]{game.resultFor(game.team1()), game.resultFor(game.team2())};
            points[i][j] += scores[0];
            points[j][i] += scores[1];
            met[i][j] = true;
            met[j][i] = true;
            games[i]++;
            games[j]++;
        }
        double[][] matrix = new double[n][n];
        double nudge = 1e-6 / Math.max(1, n);
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                matrix[i][j] = nudge;
                if (met[i][j]) {
                    double share = (points[i][j] + 1) / (points[i][j] + points[j][i] + 2);
                    matrix[i][j] += skew(share) / games[i];
                }
            }
        }
        double[] ratings = n == 0 ? new double[0] : Matrices.perronVector(matrix, maxIterations, 1e-13);
        Map<com.mayhoo.model.Team, Double> values = index.values(ratings);
        return Ranking.of(name(), values, Map.of(), Map.of(), Stats.fitLogistic(league.games(), values), Map.of());
    }

    /** Keener's skewing function: 1/2 + sign(x - 1/2) * sqrt(|2x - 1|) / 2. */
    static double skew(double x) {
        return 0.5 + Math.signum(x - 0.5) * Math.sqrt(Math.abs(2 * x - 1)) / 2;
    }
}
