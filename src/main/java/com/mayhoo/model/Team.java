package com.mayhoo.model;

import lombok.Builder;
import lombok.Data;
import lombok.ToString;

import java.util.Comparator;

@Data
@Builder
@ToString(of = {"id", "name"})
public class Team {
    public static final Comparator<? super Team> byLogit = Comparator.comparingDouble(Team::getLogit).reversed();
    public static final Comparator<? super Team> byId = Comparator.comparingInt(Team::getId);
    private int id;
    @Builder.Default
    private String name = "";
    private double logit;
    private double averageMarginPercent;
    private double roundRobinEquivalent;
    private int wins;
    private int loses;
    private int ties;
    private int pointsFor;
    private int pointsAgainst;

    public void addWin() {
        wins++;
    }

    public void addLose() {
        loses++;
    }

    public void addTie() {
        ties++;
    }

    public void addPointsFor(int score) {
        pointsFor += score;
    }

    public void addPointsAgainst(int score) {
        pointsAgainst += score;
    }
}