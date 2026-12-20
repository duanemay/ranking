package com.mayhoo.ranking;

import com.mayhoo.model.Game;
import com.mayhoo.model.League;
import com.mayhoo.model.Team;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * Bradley-Terry ranking for head-to-head results with no scores: only win, loss or tie.
 * <p>
 * Each team gets a strength, and the chance that A beats B is strength(A) / (strength(A) + strength(B)).
 * The strengths are the ones that best explain every game in the league at once, so beating a strong team
 * counts for more than beating a weak one. A tie counts as half a win for each team.
 * <p>
 * Every team also plays {@link #setPriorGames(double) prior games} against an average team (strength 1),
 * winning half of them. That pull toward average keeps a team with one win from jumping to the top, and
 * gives a team that never wins or never loses a finite strength.
 * <p>
 * {@link Team#getLogit()} is set to ln(strength), so 0 is average.
 *
 * @link <a href="https://en.wikipedia.org/wiki/Bradley%E2%80%93Terry_model">Bradley-Terry model</a>
 */
// Teams are map keys by identity: Team.equals and hashCode change when its record or logit changes.
public class BradleyTerryRank implements RankingAlgorithm {
    private static final double CONVERGED = 1e-10;

    private final League league;
    private int numberIterations = 10_000;
    private double priorGames = 2;
    private Map<Team, Double> strengths = new IdentityHashMap<>();

    public BradleyTerryRank(League league) {
        this.league = league;
    }

    @Override
    public String getName() {
        return "     BRADLEY-TERRY RANKING (TIES COUNT HALF)";
    }

    /** Most passes before giving up on convergence. */
    @Override
    public void setNumberIterations(int numberIterations) {
        this.numberIterations = numberIterations;
    }

    /** Games each team plays against an average team, half of them won. 0 turns the pull toward average off. */
    public void setPriorGames(double priorGames) {
        if (!Double.isFinite(priorGames) || priorGames < 0) {
            throw new IllegalArgumentException("Prior games must be 0 or more, not " + priorGames);
        }
        this.priorGames = priorGames;
    }

    @Override
    public void calc() {
        List<Team> teams = league.getTeams();
        Map<Team, Double> wins = new IdentityHashMap<>();
        Map<Team, Map<Team, Integer>> meetings = new IdentityHashMap<>();
        for (Team team : teams) {
            wins.put(team, priorGames / 2);
            meetings.put(team, new IdentityHashMap<>());
        }
        for (Game game : league.getGames()) {
            Team team1 = game.getTeam1();
            Team team2 = game.getTeam2();
            if (game.isTie()) {
                wins.merge(team1, 0.5, Double::sum);
                wins.merge(team2, 0.5, Double::sum);
            } else {
                wins.merge(game.getScore1() > game.getScore2() ? team1 : team2, 1d, Double::sum);
            }
            meetings.get(team1).merge(team2, 1, Integer::sum);
            meetings.get(team2).merge(team1, 1, Integer::sum);
        }

        Map<Team, Double> current = new IdentityHashMap<>();
        teams.forEach(t -> current.put(t, 1d));

        // Hunter's MM steps: each one moves every strength closer to the best fit.
        for (int iteration = 0; iteration < numberIterations; iteration++) {
            Map<Team, Double> next = new IdentityHashMap<>();
            double biggestChange = 0;
            for (Team team : teams) {
                double strength = current.get(team);
                double denominator = priorGames / (strength + 1);
                for (Map.Entry<Team, Integer> met : meetings.get(team).entrySet()) {
                    denominator += met.getValue() / (strength + current.get(met.getKey()));
                }
                double updated = denominator == 0 ? 1 : wins.get(team) / denominator;
                next.put(team, updated);
                biggestChange = Math.max(biggestChange, Math.abs(Math.log(updated) - Math.log(strength)));
            }
            current.clear();
            current.putAll(next);
            if (biggestChange < CONVERGED) {
                break;
            }
        }

        strengths = current;
        for (Team team : teams) {
            team.setLogit(Math.log(strengths.get(team)));
        }
    }

    /** The team's strength; 1 is average. */
    public double getStrength(Team team) {
        return strengths.getOrDefault(team, 1d);
    }

    /** The chance that {@code team} beats {@code opponent}, from 0 to 1. */
    public double probability(Team team, Team opponent) {
        double strength = getStrength(team);
        double total = strength + getStrength(opponent);
        // Without the prior, two teams that never won both have strength 0: neither is favored.
        return total == 0 ? 0.5 : strength / total;
    }

    /** The chance that the team beats an average team, from 0 to 1. */
    public double probabilityVsAverage(Team team) {
        double strength = getStrength(team);
        return strength / (strength + 1);
    }
}
