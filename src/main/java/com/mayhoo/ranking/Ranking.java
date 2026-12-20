package com.mayhoo.ranking;

import com.mayhoo.model.Game;
import com.mayhoo.model.Team;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;

/**
 * The result of a {@link RankingAlgorithm}: every team's rating, best first, and a way to turn ratings into win
 * chances. Immutable.
 *
 * @param method    the name of the method that made it
 * @param ratings   one per team, best first
 * @param winModel  turns two ratings into a win chance
 * @param details   league-wide numbers the method gives, such as {@link #HOME_ADVANTAGE}
 */
public record Ranking(String method, List<Rating> ratings, WinModel winModel, Map<String, Double> details) {
    /** The home edge the method used or estimated, in the units of its ratings. */
    public static final String HOME_ADVANTAGE = "homeAdvantage";
    /** The value of an average team, for {@link #probabilityVsAverage(Team)}. */
    public static final String AVERAGE = "average";

    public Ranking {
        ratings = List.copyOf(ratings);
        details = Map.copyOf(details);
    }

    /** Builds a ranking from each team's value: sorts best first and gives equal values the same rank. */
    static Ranking of(String method, Map<Team, Double> values, Map<Team, Double> deviations,
                      Map<Team, Map<String, Double>> teamDetails, WinModel winModel, Map<String, Double> details) {
        List<Team> teams = new ArrayList<>(values.keySet());
        teams.sort(Comparator.comparing((Team t) -> values.get(t)).reversed().thenComparing(Team::name).thenComparing(Team::id));
        List<Rating> ratings = new ArrayList<>();
        int rank = 0;
        Double previous = null;
        for (int i = 0; i < teams.size(); i++) {
            Team team = teams.get(i);
            double value = values.get(team);
            if (previous == null || value != previous) {
                rank = i + 1;
            }
            previous = value;
            Double deviation = deviations.get(team);
            ratings.add(new Rating(team, rank, value,
                    deviation == null ? OptionalDouble.empty() : OptionalDouble.of(deviation),
                    teamDetails.getOrDefault(team, Map.of())));
        }
        return new Ranking(method, ratings, winModel, details);
    }

    /** The team's rating. */
    public Rating of(Team team) {
        return find(team).orElseThrow(() -> new IllegalArgumentException(team + " isn't in this ranking"));
    }

    public Optional<Rating> find(Team team) {
        return ratings.stream().filter(r -> r.team().equals(team)).findFirst();
    }

    /** The values by team, for looking many up. */
    public Map<Team, Rating> byTeam() {
        Map<Team, Rating> map = new HashMap<>();
        ratings.forEach(r -> map.put(r.team(), r));
        return map;
    }

    /** The chance that {@code team} beats {@code opponent} at a neutral site; a tie counts half. */
    public double probability(Team team, Team opponent) {
        return winModel.probability(of(team), of(opponent), 0);
    }

    /** The chance that the game's first team wins, using its home team; a tie counts half. */
    public double probability(Game game) {
        return winModel.probability(of(game.team1()), of(game.team2()), game.homeSideFor(game.team1()));
    }

    /** The chance that {@code team} beats an average team at a neutral site. */
    public double probabilityVsAverage(Team team) {
        double average = details.containsKey(AVERAGE) ? details.get(AVERAGE)
                : ratings.stream().mapToDouble(Rating::value).average().orElse(0);
        return winModel.probability(of(team), new Rating(new Team("average"), 0, average), 0);
    }
}
