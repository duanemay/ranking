package com.mayhoo.model;

public class Game
{
    private Team team1;
    private Team team2;
    private int score1;
    private int score2;

    public boolean isBetweenTeams(Team teamA, Team teamB)
    {
        return teamA != teamB && isTeamInvolved(teamA) && isTeamInvolved(teamB);
    }

    public boolean isTeamInvolved(Team team)
    {
        return team == team1 || team == team2;
    }

    public boolean isTie()
    {
        return score1 == score2;
    }

    public Team getTeam1()
    {
        return team1;
    }

    public void setTeam1(Team team1)
    {
        this.team1 = team1;
    }

    public Team getTeam2()
    {
        return team2;
    }

    public void setTeam2(Team team2)
    {
        this.team2 = team2;
    }

    public int getScore1()
    {
        return score1;
    }

    public void setScore1(int score1)
    {
        this.score1 = score1;
    }

    public int getScore2()
    {
        return score2;
    }

    public void setScore2(int score2)
    {
        this.score2 = score2;
    }

    @Override
    public String toString()
    {
        return "com.mayhoo.model.Game{" +
               (team1 == null ? "" : team1.getName()) + "=" + score1 +
               " v. " +
               (team2 == null ? "" : team2.getName()) + "=" + score2 +
               '}';
    }
}