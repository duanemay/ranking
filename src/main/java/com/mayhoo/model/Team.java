package com.mayhoo.model;

import java.util.Objects;

/**
 * A team, player or anything else that plays games.
 *
 * @param id    what makes the team unique in a league; never null
 * @param name  the name shown in reports; never null
 * @param group an optional conference, division or other group; null when there is none
 */
public record Team(String id, String name, String group) {
    public Team {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(name, "name");
    }

    /** A team with no group. */
    public Team(String id, String name) {
        this(id, name, null);
    }

    /** A team whose name is also its id, with no group. */
    public Team(String name) {
        this(name, name, null);
    }

    /** The same as {@code new Team(name)}. */
    public static Team of(String name) {
        return new Team(name);
    }

    @Override
    public String toString() {
        return name;
    }
}
