package com.mayhoo.model;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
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
}