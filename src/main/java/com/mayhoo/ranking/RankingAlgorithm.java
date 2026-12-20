package com.mayhoo.ranking;

import com.mayhoo.model.League;

/** A way to rank the teams of a league. Implementations are immutable and safe to reuse. */
public interface RankingAlgorithm {
    /** A short display name, such as "Colley". */
    String name();

    /** Ranks every team in the league; nothing in the league changes. */
    Ranking rank(League league);
}
