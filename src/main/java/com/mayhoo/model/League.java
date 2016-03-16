package com.mayhoo.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class League
{
    String title;
    Map<Integer, Team> teams = new HashMap<>();
    List<Game> games = new ArrayList<>();

    public String getTitle()
    {
        return title;
    }

    public void setTitle(String title)
    {
        this.title = title;
    }

    public Team getTeam(int id)
    {
        return teams.get(id);
    }

    public List<Team> getTeams()
    {
        return new ArrayList<>(teams.values());
    }

    public void addTeam(Team team)
    {
        int id = team.getId();
        if (id == 0)
        {
            id = teams.size() + 1;
            team.setId(id);
        }
        teams.put(id, team);
    }

    public List<Game> getGames()
    {
        return games;
    }

    public List<Game> getGames(Team team)
    {
        return games.stream().filter(g -> g.isTeamInvolved(team)).collect(Collectors.toList());
    }

    public List<Game> getGames(Team teamA, Team teamB)
    {
        return games.stream().filter(g -> g.isBetweenTeams(teamA, teamB)).collect(Collectors.toList());
    }

    public void addGame(Game game)
    {
        games.add(game);
        Team team1 = game.getTeam1();
        int score1 = game.getScore1();
        Team team2 = game.getTeam2();
        int score2 = game.getScore2();

        team1.addPointsFor(score1);
        team1.addPointsAgainst(score2);
        team2.addPointsFor(score2);
        team2.addPointsAgainst(score1);

        if (score1 > score2)
        {
            team1.addWin();
            team2.addLose();
        } else if (score1 < score2)
        {
            team2.addWin();
            team1.addLose();
        } else
        {
            team1.addTie();
            team2.addTie();
        }
    }
}

