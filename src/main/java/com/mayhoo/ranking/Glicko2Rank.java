package com.mayhoo.ranking;

import com.mayhoo.model.Game;
import com.mayhoo.model.League;
import com.mayhoo.model.Team;
import lombok.Builder;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Mark Glickman's Glicko-2, taking games in rating periods.
 * <p>
 * Games are grouped into periods of {@code periodDays} days from the first dated game; games with no date are each
 * a period of their own, taken last. Within a period every team is updated at once from its results against the
 * opponents' ratings at the start of the period. A team that sits out a period keeps its rating and its ± grows
 * (never past the starting ±). Each team also has a volatility, how erratic its results are; {@code tau} limits how
 * fast that changes.
 *
 * @link <a href="http://www.glicko.net/glicko/glicko2.pdf">Example of the Glicko-2 system, Mark Glickman</a>
 */
@Builder
public final class Glicko2Rank implements SequentialRankingAlgorithm {
    /** {@link Rating#details()} key: the team's volatility. */
    public static final String VOLATILITY = "volatility";

    /** How fast volatility can change; Glickman suggests 0.3 to 1.2. 0.5 by default. */
    @Builder.Default
    private final double tau = 0.5;
    /** Days in a rating period; 7 by default. */
    @Builder.Default
    private final int periodDays = 7;
    /** The home edge in rating points; 0 by default. */
    @Builder.Default
    private final double homeAdvantage = 0;
    @Builder.Default
    private final double startRating = 1500;
    @Builder.Default
    private final double startDeviation = 350;
    @Builder.Default
    private final double startVolatility = 0.06;

    @Override
    public String name() {
        return "Glicko-2";
    }

    @Override
    public Ranking rank(League league) {
        return history(league).getLast().ranking();
    }

    @Override
    public List<Step> history(League league) {
        if (periodDays < 1) {
            throw new IllegalArgumentException("A period must be at least 1 day, not " + periodDays);
        }
        Map<Team, Glicko2Math.State> state = new HashMap<>();
        Glicko2Math.State start = Glicko2Math.State.fromRating(startRating, startDeviation, startVolatility);
        league.teams().forEach(t -> state.put(t, start));
        List<Step> history = new ArrayList<>();
        int seen = 0;
        for (List<Game> period : periods(league.games())) {
            Map<Team, List<Glicko2Math.Result>> results = new HashMap<>();
            for (Game game : period) {
                add(results, state, game, game.team1());
                add(results, state, game, game.team2());
            }
            Map<Team, Glicko2Math.State> next = new HashMap<>();
            for (Team team : league.teams()) {
                Glicko2Math.State updated = Glicko2Math.update(state.get(team), results.getOrDefault(team, List.of()), tau);
                if (updated.phi() > start.phi()) {
                    updated = new Glicko2Math.State(updated.mu(), start.phi(), updated.sigma());
                }
                next.put(team, updated);
            }
            state.putAll(next);
            seen += period.size();
            history.add(new Step(seen, ranking(state)));
        }
        if (history.isEmpty()) {
            history.add(new Step(0, ranking(state)));
        }
        return history;
    }

    private void add(Map<Team, List<Glicko2Math.Result>> results, Map<Team, Glicko2Math.State> state, Game game, Team team) {
        Glicko2Math.State opponent = state.get(game.opponentOf(team));
        // The home edge makes the opponent look weaker to the home team and stronger to the visitor.
        double opponentMu = opponent.mu() - game.homeSideFor(team) * homeAdvantage / Glicko2Math.SCALE;
        results.computeIfAbsent(team, t -> new ArrayList<>())
                .add(new Glicko2Math.Result(opponentMu, opponent.phi(), game.resultFor(team)));
    }

    private List<List<Game>> periods(List<Game> games) {
        List<Game> sorted = GameOrder.sorted(games);
        List<List<Game>> periods = new ArrayList<>();
        LocalDate first = sorted.stream().map(Game::date).filter(d -> d != null).findFirst().orElse(null);
        long current = -1;
        for (Game game : sorted) {
            if (game.date() == null) {
                periods.add(List.of(game));
                continue;
            }
            long period = ChronoUnit.DAYS.between(first, game.date()) / periodDays;
            if (period != current) {
                periods.add(new ArrayList<>());
                current = period;
            }
            periods.getLast().add(game);
        }
        return periods;
    }

    private Ranking ranking(Map<Team, Glicko2Math.State> state) {
        Map<Team, Double> values = new HashMap<>();
        Map<Team, Double> deviations = new HashMap<>();
        Map<Team, Map<String, Double>> details = new HashMap<>();
        state.forEach((team, s) -> {
            values.put(team, s.rating());
            deviations.put(team, s.deviation());
            details.put(team, Map.of(VOLATILITY, s.sigma()));
        });
        return Ranking.of(name(), values, deviations, details, new Glicko2WinModel(homeAdvantage),
                Map.of(Ranking.HOME_ADVANTAGE, homeAdvantage, Ranking.AVERAGE, startRating));
    }

    /** Glickman's chance of a win on the Glicko-2 scale, using both teams' ±. */
    record Glicko2WinModel(double homeAdvantage) implements WinModel {
        @Override
        public Kind kind() {
            return Kind.NATIVE;
        }

        @Override
        public double probability(Rating team, Rating opponent, int homeSide) {
            double phi1 = team.deviation().orElse(0) / Glicko2Math.SCALE;
            double phi2 = opponent.deviation().orElse(0) / Glicko2Math.SCALE;
            double gap = (team.value() - opponent.value() + homeSide * homeAdvantage) / Glicko2Math.SCALE;
            return 1 / (1 + Math.exp(-Glicko2Math.g(Math.sqrt(phi1 * phi1 + phi2 * phi2)) * gap));
        }
    }
}
