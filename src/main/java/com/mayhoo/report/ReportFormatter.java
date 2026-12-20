package com.mayhoo.report;

import com.mayhoo.model.League;
import com.mayhoo.model.TeamRecord;
import com.mayhoo.ranking.Rating;
import com.mayhoo.ranking.Ranking;
import lombok.Builder;

/**
 * Prints a ranking as a text table, best first.
 * <p>
 * The line format is a {@link String#format} pattern that can use these arguments by position: 1 team id, 2 team
 * name, 3 team group (or ""), 4 rating, 5 win percent (ties half), 6 the ± (or 0), 7 points for, 8 points against,
 * 9 wins, 10 losses, 11 ties, 12 rank.
 */
@Builder
public final class ReportFormatter {
    @Builder.Default
    private final String headerLine = " RANK TEAM                       RATING  PCT.       ±   PF  PA   W  L T";
    @Builder.Default
    private final String lineFormat = "%12$5d %2$-23s %4$11.3f  %5$#.3f %6$7.1f %7$4d %8$3d %9$3d %10$2d %11$1d%n";

    public String format(League league, Ranking ranking) {
        StringBuilder buf = new StringBuilder();
        if (league.title() != null) {
            buf.append("                 ").append(league.title()).append('\n');
        }
        buf.append(String.format("    BASED ON %4d GAMES BETWEEN %3d TEAMS, AND NO OTHER INFORMATION%n",
                league.games().size(), league.teams().size()));
        buf.append('\n');
        buf.append("      ").append(ranking.method()).append('\n');
        buf.append('\n');
        buf.append(headerLine).append('\n');
        buf.append('\n');
        for (Rating rating : ranking.ratings()) {
            TeamRecord record = league.record(rating.team());
            String group = rating.team().group() == null ? "" : rating.team().group();
            buf.append(String.format(lineFormat, rating.team().id(), rating.team().name(), group, rating.value(),
                    record.winPercent(), rating.deviation().orElse(0), record.pointsFor(), record.pointsAgainst(),
                    record.wins(), record.losses(), record.ties(), rating.rank()));
        }
        return buf.toString();
    }
}
