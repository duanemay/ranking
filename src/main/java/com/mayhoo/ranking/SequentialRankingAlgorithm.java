package com.mayhoo.ranking;

import com.mayhoo.model.League;

import java.util.List;

/** A ranking that takes games in order, so it can show the ranking as it stood after each step. */
public interface SequentialRankingAlgorithm extends RankingAlgorithm {
    /**
     * The ranking after each step, oldest first: after each date or rating period, or after each game when games
     * have no dates. The last one equals {@link #rank(League)}. A win chance taken from the ranking before a game is
     * a fair prediction of that game.
     */
    List<Step> history(League league);

    /**
     * One step of a history.
     *
     * @param games   how many games, in date order, the ranking has seen
     * @param ranking the ranking after those games
     */
    record Step(int games, Ranking ranking) {
    }
}
