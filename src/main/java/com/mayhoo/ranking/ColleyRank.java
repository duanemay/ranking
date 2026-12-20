package com.mayhoo.ranking;

import com.mayhoo.model.Game;
import com.mayhoo.model.League;
import lombok.Builder;

import java.util.Map;

/**
 * Wesley Colley's method: wins and losses only, adjusted for strength of schedule.
 * <p>
 * Solves C r = b, where C has 2 + games played on the diagonal and minus the number of meetings off it, and
 * b = 1 + (wins - losses) / 2. A tie counts as a game played and adds nothing to b, the same as half a win and half
 * a loss. Ratings average exactly 0.5. Scores, home field and dates are ignored. Win chances are fitted.
 *
 * @link <a href="https://www.colleyrankings.com/">Colley's paper, "Colley's Bias Free College Football Ranking Method"</a>
 */
@Builder
public final class ColleyRank implements RankingAlgorithm {
    @Override
    public String name() {
        return "Colley";
    }

    @Override
    public Ranking rank(League league) {
        TeamIndex index = new TeamIndex(league);
        int n = index.size();
        double[][] c = new double[n][n];
        double[] b = new double[n];
        for (int i = 0; i < n; i++) {
            c[i][i] = 2;
            b[i] = 1;
        }
        for (Game game : league.games()) {
            int i = index.of(game.team1());
            int j = index.of(game.team2());
            c[i][i]++;
            c[j][j]++;
            c[i][j]--;
            c[j][i]--;
            if (!game.isTie()) {
                int winner = game.score1() > game.score2() ? i : j;
                int loser = winner == i ? j : i;
                b[winner] += 0.5;
                b[loser] -= 0.5;
            }
        }
        Map<com.mayhoo.model.Team, Double> values = index.values(n == 0 ? new double[0] : Matrices.solve(c, b));
        return Ranking.of(name(), values, Map.of(), Map.of(), Stats.fitLogistic(league.games(), values),
                Map.of(Ranking.AVERAGE, 0.5));
    }
}
