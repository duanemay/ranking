package com.mayhoo.model;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Data
@NoArgsConstructor
public class League {
    String title;
    Map<Integer, Team> teams = new HashMap<>();
    List<Game> games = new ArrayList<>();

    public static LeagueBuilder builder() {
        return new LeagueBuilder();
    }

    public List<Team> getTeams() {
        return new ArrayList<>(teams.values());
    }

    public Team getTeam(int id) {
        return teams.get(id);
    }

    public void addTeam(Team team) {
        int id = team.getId();
        if (id == 0) {
            id = teams.size() + 1;
            team.setId(id);
        }
        teams.put(id, team);
    }

    public List<Game> getGames(Team team) {
        return games.stream().filter(g -> g.isTeamInvolved(team)).collect(Collectors.toList());
    }

    public List<Game> getGames(Team teamA, Team teamB) {
        return games.stream().filter(g -> g.isBetweenTeams(teamA, teamB)).collect(Collectors.toList());
    }

    public void addGame(Game game) {
        games.add(game);
        Team team1 = game.getTeam1();
        int score1 = game.getScore1();
        Team team2 = game.getTeam2();
        int score2 = game.getScore2();

        team1.addPointsFor(score1);
        team1.addPointsAgainst(score2);
        team2.addPointsFor(score2);
        team2.addPointsAgainst(score1);

        if (score1 > score2) {
            team1.addWin();
            team2.addLose();
        } else if (score1 < score2) {
            team2.addWin();
            team1.addLose();
        } else {
            team1.addTie();
            team2.addTie();
        }
    }

    public static class LeagueBuilder {
        private String title;
        private ArrayList<Team> teams;
        private ArrayList<Game> games;

        LeagueBuilder() {
        }

        public LeagueBuilder title(String title) {
            this.title = title;
            return this;
        }

        public LeagueBuilder team(Team team) {
            if (this.teams == null) this.teams = new ArrayList<>();
            this.teams.add(team);
            return this;
        }

        public LeagueBuilder teams(List<? extends Team> teams) {
            if (this.teams == null) this.teams = new ArrayList<>();
            this.teams.addAll(teams);
            return this;
        }

        public LeagueBuilder clearTeams() {
            if (this.teams != null)
                this.teams.clear();
            return this;
        }

        public LeagueBuilder game(Game game) {
            if (this.games == null) this.games = new ArrayList<Game>();
            this.games.add(game);
            return this;
        }

        public LeagueBuilder games(Collection<? extends Game> games) {
            if (this.games == null) this.games = new ArrayList<Game>();
            this.games.addAll(games);
            return this;
        }

        public LeagueBuilder clearGames() {
            if (this.games != null)
                this.games.clear();
            return this;
        }

        public League build() {
            List<Team> teams;
            switch (this.teams == null ? 0 : this.teams.size()) {
                case 0:
                    teams = java.util.Collections.emptyList();
                    break;
                case 1:
                    teams = java.util.Collections.singletonList(this.teams.get(0));
                    break;
                default:
                    teams = List.copyOf(this.teams);
            }
            List<Game> games;
            switch (this.games == null ? 0 : this.games.size()) {
                case 0:
                    games = java.util.Collections.emptyList();
                    break;
                case 1:
                    games = java.util.Collections.singletonList(this.games.get(0));
                    break;
                default:
                    games = List.copyOf(this.games);
            }

            League league = new League();
            league.setTitle(title);
            Optional.ofNullable(teams).ifPresent(t -> t.forEach(league::addTeam));
            Optional.ofNullable(games).ifPresent(g -> g.forEach(league::addGame));

            return league;
        }

        public String toString() {
            return "League.LeagueBuilder(title=" + this.title + ", teams=" + this.teams + ", games=" + this.games + ")";
        }
    }
}

