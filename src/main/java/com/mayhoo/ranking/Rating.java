package com.mayhoo.ranking;

import com.mayhoo.model.Team;

import java.util.Map;
import java.util.OptionalDouble;

/**
 * One team's place in a ranking.
 *
 * @param team      the team
 * @param rank      1 for the best; teams with exactly equal values share a rank (1, 2, 2, 4)
 * @param value     the rating; higher is better, and what it means depends on the method
 * @param deviation the ± on the value, for methods that measure it
 * @param details   other numbers the method gives, named by constants on the method's class
 */
public record Rating(Team team, int rank, double value, OptionalDouble deviation, Map<String, Double> details) {
    public Rating {
        details = Map.copyOf(details);
    }

    public Rating(Team team, int rank, double value) {
        this(team, rank, value, OptionalDouble.empty(), Map.of());
    }
}
