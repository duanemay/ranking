package com.mayhoo.model;

import lombok.experimental.SuperBuilder;

import java.util.Map;

@SuppressWarnings("unused")
public class UnsafeLeague extends League {
    public Map<Integer, Team> getTeamMap() {
        return teams;
    }
}