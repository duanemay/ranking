package com.mayhoo.ranking;

import com.mayhoo.model.League;
import com.mayhoo.model.Team;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Numbers a league's teams 0..n-1 for the matrix methods. */
final class TeamIndex {
    final List<Team> teams;
    private final Map<Team, Integer> index = new HashMap<>();

    TeamIndex(League league) {
        teams = league.teams();
        for (int i = 0; i < teams.size(); i++) {
            index.put(teams.get(i), i);
        }
    }

    int of(Team team) {
        return index.get(team);
    }

    int size() {
        return teams.size();
    }

    Map<Team, Double> values(double[] values) {
        Map<Team, Double> map = new LinkedHashMap<>();
        for (int i = 0; i < teams.size(); i++) {
            map.put(teams.get(i), values[i]);
        }
        return map;
    }
}
