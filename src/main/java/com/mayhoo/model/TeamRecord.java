package com.mayhoo.model;

/** A team's record in a league. Points only count games with a score. */
public record TeamRecord(int wins, int losses, int ties, int pointsFor, int pointsAgainst) {
    public int games() {
        return wins + losses + ties;
    }

    /** Wins plus half the ties, over games played; 0 with no games. */
    public double winPercent() {
        return games() == 0 ? 0 : (wins + ties / 2d) / games();
    }
}
