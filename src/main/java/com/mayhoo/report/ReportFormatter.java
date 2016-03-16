package com.mayhoo.report;

import com.mayhoo.model.League;
import com.mayhoo.model.Team;
import com.mayhoo.ranking.RankingAlgorithm;

import java.util.List;

public class ReportFormatter
{
    private League league;
    String rankingAlgorithmName;
    String lineFormat = "%12$5d %2$-23s %3$-9s %4$2.2f  %5$#.3f  %6$#.3f %7$3d %8$3d %9$2d %10$2d %11$1d\n";
    String headerLine = " RANK TEAM                             LOGIT  PCT.   RRE   PF  PA   W  L T";

    public void setHeaderLine(String headerLine)
    {
        this.headerLine = headerLine;
    }

    public void setLineFormat(String lineFormat)
    {
        this.lineFormat = lineFormat;
    }

    public void setRankingAlgorithm(RankingAlgorithm rankingAlgorithm) {
        rankingAlgorithmName = rankingAlgorithm.getName();
    }

    public ReportFormatter(League league)
    {
        this.league = league;
    }

    public String format()
    {
        StringBuilder buf = new StringBuilder();
        String title = league.getTitle();
        int numGames = league.getGames().size();
        int numTeams = league.getTeams().size();

        if ( title != null )
        {
            buf.append("                 ").append(title).append("\n");
        }
        buf.append(String.format("    BASED ON %4d GAMES BETWEEN %3d TEAMS, AND NO OTHER INFORMATION\n", numGames, numTeams));
        buf.append("\n");
        if ( rankingAlgorithmName != null )
        {
            buf.append("      ").append(rankingAlgorithmName).append("\n");
        }
        buf.append("\n");
        buf.append(headerLine).append("\n");
        buf.append("\n");

        List<Team> teams = league.getTeams();
        teams.sort(Team.byLogit);
        int rank = 0;

        for (Team team : teams)
        {
            rank++;
            String teamLine = String.format(lineFormat, team
                    .getId(), team.getName(), team.getDivision(), team.getLogit(), team.getAverageMarginPercent(), team.getRoundRobinEquivalent(), team
                    .getPointsFor(), team.getPointsAgainst(), team.getWins(), team.getLoses(), team.getTies(), rank);
            buf.append(teamLine);
        }

        return buf.toString();
    }
}