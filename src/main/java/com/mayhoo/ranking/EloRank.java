package com.mayhoo.ranking;

import com.mayhoo.model.Game;
import com.mayhoo.model.League;
import com.mayhoo.model.Team;
import lombok.Builder;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Arpad Elo's ratings, taking games in date order.
 * <p>
 * Each game moves both ratings by k × (result - expected), where expected = 1 / (1 + 10^(-(gap + home edge) / 400)).
 * An upset moves ratings a lot and an expected win barely at all. With {@code marginOfVictory}, a game with a score
 * moves ratings more for a bigger margin, using FiveThirtyEight's multiplier ln(|margin| + 1) × 2.2 / (winner's edge ×
 * 0.001 + 2.2), which also damps the favorite's gains. Games with no date are taken last, in the order added.
 *
 * @link <a href="https://en.wikipedia.org/wiki/Elo_rating_system">Elo rating system</a>
 * @link <a href="https://fivethirtyeight.com/methodology/how-our-nfl-predictions-work/">How FiveThirtyEight's NFL
 * predictions work</a>
 */
@Builder
public final class EloRank implements SequentialRankingAlgorithm {
    private static final double SCALE = Math.log(10) / 400;

    /** How far one game moves a rating; 20 by default. */
    @Builder.Default
    private final double k = 20;
    /** The home edge in rating points; 0 by default. */
    @Builder.Default
    private final double homeAdvantage = 0;
    /** Scale each change by the margin, for games with a score; off by default. */
    @Builder.Default
    private final boolean marginOfVictory = false;
    @Builder.Default
    private final double startRating = 1500;

    @Override
    public String name() {
        return "Elo";
    }

    @Override
    public Ranking rank(League league) {
        List<Step> history = history(league);
        return history.getLast().ranking();
    }

    @Override
    public List<Step> history(League league) {
        Map<Team, Double> rating = new HashMap<>();
        league.teams().forEach(t -> rating.put(t, startRating));
        List<Game> games = GameOrder.sorted(league.games());
        List<Step> history = new ArrayList<>();
        for (int g = 0; g < games.size(); g++) {
            Game game = games.get(g);
            double r1 = rating.get(game.team1());
            double r2 = rating.get(game.team2());
            double gap = r1 - r2 + game.homeSideFor(game.team1()) * homeAdvantage;
            double expected = 1 / (1 + Math.pow(10, -gap / 400));
            double result = game.resultFor(game.team1());
            double change = k * multiplier(game, gap) * (result - expected);
            rating.put(game.team1(), r1 + change);
            rating.put(game.team2(), r2 - change);
            boolean lastOfStep = g == games.size() - 1 || game.date() == null
                    || !Objects.equals(game.date(), games.get(g + 1).date());
            if (lastOfStep) {
                history.add(new Step(g + 1, ranking(rating)));
            }
        }
        if (history.isEmpty()) {
            history.add(new Step(0, ranking(rating)));
        }
        return history;
    }

    private double multiplier(Game game, double gap) {
        if (!marginOfVictory || !game.scored() || game.isTie()) {
            return 1;
        }
        double winnerEdge = game.score1() > game.score2() ? gap : -gap;
        return Math.log(Math.abs(game.score1() - game.score2()) + 1) * 2.2 / (winnerEdge * 0.001 + 2.2);
    }

    private Ranking ranking(Map<Team, Double> rating) {
        return Ranking.of(name(), new HashMap<>(rating), Map.of(), Map.of(),
                WinModel.logistic(WinModel.Kind.NATIVE, SCALE, homeAdvantage * SCALE),
                Map.of(Ranking.HOME_ADVANTAGE, homeAdvantage, Ranking.AVERAGE, startRating));
    }
}
