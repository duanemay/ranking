package com.mayhoo.ranking;

import com.mayhoo.model.Game;
import com.mayhoo.model.League;
import com.mayhoo.model.Team;
import lombok.Builder;

import java.util.Map;

/**
 * Kenneth Massey's least-squares method: ratings whose differences best match the score margins.
 * <p>
 * Each game says rating(team1) - rating(team2) + home edge ≈ margin. The ratings that fit every game best, in the
 * least-squares sense, average 0 and are in points: the gap between two teams is the margin the method predicts. A
 * game without a score counts as a 1-point win (0 for a tie), which turns Massey into a least-squares fit on wins and
 * losses. Win chances come from a normal curve on the predicted margin, with the spread of the league's own misses,
 * as Massey describes.
 *
 * @link <a href="https://masseyratings.com/theory/massey.htm">Massey Ratings description</a>
 */
@Builder
public final class MasseyRank implements RankingAlgorithm {
    /** Margins above this many points count as this many; null for no cap. */
    private final Integer marginCap;
    /** The home edge in points; null (the default) estimates it from the games when any game has a home team. */
    private final Double homeAdvantage;

    @Override
    public String name() {
        return "Massey";
    }

    @Override
    public Ranking rank(League league) {
        TeamIndex index = new TeamIndex(league);
        int n = index.size();
        boolean estimateHome = homeAdvantage == null && league.games().stream().anyMatch(g -> g.homeTeam() != null);
        double fixedHome = homeAdvantage == null ? 0 : homeAdvantage;
        int size = n + (estimateHome ? 1 : 0);
        double[][] normal = new double[size][size];
        double[] rhs = new double[size];
        for (Game game : league.games()) {
            double[] row = new double[size];
            row[index.of(game.team1())] = 1;
            row[index.of(game.team2())] = -1;
            int side = game.homeSideFor(game.team1());
            double margin = margin(game);
            if (estimateHome) {
                row[n] = side;
            } else {
                margin -= side * fixedHome;
            }
            for (int a = 0; a < size; a++) {
                if (row[a] == 0) {
                    continue;
                }
                rhs[a] += row[a] * margin;
                for (int b = 0; b < size; b++) {
                    normal[a][b] += row[a] * row[b];
                }
            }
        }
        // A tiny ridge keeps the system solvable for teams with no games and for leagues in separate pieces.
        for (int a = 0; a < size; a++) {
            normal[a][a] += 1e-9 * Math.max(1, league.games().size());
        }
        double[] solution = size == 0 ? new double[0] : Matrices.solve(normal, rhs);
        double[] ratings = new double[n];
        double mean = 0;
        for (int i = 0; i < n; i++) {
            mean += solution[i] / n;
        }
        for (int i = 0; i < n; i++) {
            ratings[i] = solution[i] - mean;
        }
        double home = estimateHome ? solution[n] : fixedHome;

        double squares = 0;
        int count = 0;
        for (Game game : league.games()) {
            double predicted = ratings[index.of(game.team1())] - ratings[index.of(game.team2())] + game.homeSideFor(game.team1()) * home;
            double miss = margin(game) - predicted;
            squares += miss * miss;
            count++;
        }
        int freedom = count - n - (estimateHome ? 1 : 0) + 1;
        double spread = freedom > 0 ? Math.sqrt(squares / freedom) : 0;
        if (spread <= 0) {
            spread = 1;
        }
        Map<Team, Double> values = index.values(ratings);
        return Ranking.of(name(), values, Map.of(), Map.of(), WinModel.normal(spread, home),
                Map.of(Ranking.HOME_ADVANTAGE, home, Ranking.AVERAGE, 0d, SPREAD, spread));
    }

    /** The standard deviation of the misses, in points, used for win chances. */
    public static final String SPREAD = "spread";

    private double margin(Game game) {
        double margin = game.scored() ? game.score1() - game.score2() : Math.signum(game.score1() - game.score2());
        if (marginCap != null) {
            margin = Math.clamp(margin, -marginCap, marginCap);
        }
        return margin;
    }
}
