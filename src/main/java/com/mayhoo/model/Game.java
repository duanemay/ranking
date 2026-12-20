package com.mayhoo.model;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

/**
 * One game between two teams.
 * <p>
 * A game either has a score ({@link #of}) or only a result ({@link #win}, {@link #tie}). Methods that use margins
 * use the score where there is one; see each method for what it does without one.
 *
 * @param team1    the first team
 * @param score1   the first team's score; for a game without a score, 1 for a win, 0 for a loss and 0 for a tie
 * @param team2    the second team
 * @param score2   the second team's score, in the same way
 * @param scored   true when the scores are real, false when only the result is known
 * @param homeTeam the team playing at home, or null for a neutral site or when it isn't known
 * @param date     the day the game was played, or null when it isn't known
 */
public record Game(Team team1, int score1, Team team2, int score2, boolean scored, Team homeTeam, LocalDate date) {
    public Game {
        Objects.requireNonNull(team1, "team1");
        Objects.requireNonNull(team2, "team2");
        if (team1.equals(team2)) {
            throw new IllegalArgumentException("A team can't play itself: " + team1);
        }
        if (homeTeam != null && !homeTeam.equals(team1) && !homeTeam.equals(team2)) {
            throw new IllegalArgumentException("The home team " + homeTeam + " didn't play in this game");
        }
        if (score1 < 0 || score2 < 0) {
            throw new IllegalArgumentException("Scores can't be negative");
        }
    }

    /** A game with a score, at a neutral or unknown site, on an unknown day. */
    public static Game of(Team team1, int score1, Team team2, int score2) {
        return new Game(team1, score1, team2, score2, true, null, null);
    }

    /** A game where only the winner is known. */
    public static Game win(Team winner, Team loser) {
        return new Game(winner, 1, loser, 0, false, null, null);
    }

    /** A tie where no score is known. */
    public static Game tie(Team team1, Team team2) {
        return new Game(team1, 0, team2, 0, false, null, null);
    }

    /** This game with {@code homeTeam} at home; it must be one of the two teams. */
    public Game atHome(Team homeTeam) {
        return new Game(team1, score1, team2, score2, scored, Objects.requireNonNull(homeTeam, "homeTeam"), date);
    }

    /** This game played on {@code date}. */
    public Game on(LocalDate date) {
        return new Game(team1, score1, team2, score2, scored, homeTeam, date);
    }

    public boolean isTie() {
        return score1 == score2;
    }

    public Optional<Team> winner() {
        if (isTie()) {
            return Optional.empty();
        }
        return Optional.of(score1 > score2 ? team1 : team2);
    }

    public boolean involves(Team team) {
        return team1.equals(team) || team2.equals(team);
    }

    public Team opponentOf(Team team) {
        if (team1.equals(team)) {
            return team2;
        }
        if (team2.equals(team)) {
            return team1;
        }
        throw new IllegalArgumentException(team + " didn't play in this game");
    }

    public int scoreFor(Team team) {
        return team1.equals(team) ? score1 : checked(team).score2;
    }

    public int scoreAgainst(Team team) {
        return team1.equals(team) ? score2 : checked(team).score1;
    }

    /** 1 for a win, 0.5 for a tie, 0 for a loss. */
    public double resultFor(Team team) {
        int diff = scoreFor(team) - scoreAgainst(team);
        return diff > 0 ? 1 : diff < 0 ? 0 : 0.5;
    }

    /** +1 when {@code team} is at home, -1 when its opponent is, 0 at a neutral or unknown site. */
    public int homeSideFor(Team team) {
        if (homeTeam == null) {
            return 0;
        }
        return homeTeam.equals(checked(team).team1) == team1.equals(team) ? 1 : -1;
    }

    private Game checked(Team team) {
        if (!involves(team)) {
            throw new IllegalArgumentException(team + " didn't play in this game");
        }
        return this;
    }
}
