package com.mayhoo.model;

import lombok.Builder;
import lombok.Data;
import lombok.ToString;

import java.util.Comparator;

@Data
@Builder
@ToString(of = {"id", "name", "division"})
public class Team {
    public static Comparator<? super Team> byLogit = (t1, t2) -> (t1.getLogit() > t2.getLogit()) ? -1 :
            ((t1.getLogit() < t2.getLogit()) ? 1 : 0);
    public static Comparator<? super Team> byId = (t1, t2) -> t1.getId() - t2.getId();
    private int id;
    private String name = "";
    private String division = "";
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