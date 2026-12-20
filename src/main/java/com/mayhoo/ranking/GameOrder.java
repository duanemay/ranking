package com.mayhoo.ranking;

import com.mayhoo.model.Game;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Puts games in the order the sequential methods take them: by date, then as added; games with no date go last. */
final class GameOrder {
    private GameOrder() {
    }

    static List<Game> sorted(List<Game> games) {
        List<Game> sorted = new ArrayList<>(games);
        sorted.sort(Comparator.comparing(Game::date, Comparator.nullsLast(Comparator.naturalOrder())));
        return sorted;
    }
}
