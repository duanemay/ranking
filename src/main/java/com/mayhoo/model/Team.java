package com.mayhoo.model;

import java.util.Comparator;

public class Team
{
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

    public int getId()
    {
        return id;
    }

    public void setId(int id)
    {
        this.id = id;
    }

    public String getName()
    {
        return name;
    }

    public void setName(String name)
    {
        this.name = name;
    }

    public String getDivision()
    {
        return division;
    }

    public void setDivision(String division)
    {
        this.division = division;
    }

    public double getLogit()
    {
        return logit;
    }

    public void setLogit(double logit)
    {
        this.logit = logit;
    }

    public double getAverageMarginPercent()
    {
        return averageMarginPercent;
    }

    public void setAverageMarginPercent(double averageMarginPercent)
    {
        this.averageMarginPercent = averageMarginPercent;
    }

    public double getRoundRobinEquivalent()
    {
        return roundRobinEquivalent;
    }

    public void setRoundRobinEquivalent(double roundRobinEquivalent)
    {
        this.roundRobinEquivalent = roundRobinEquivalent;
    }

    public int getWins()
    {
        return wins;
    }

    public void addWin()
    {
        wins++;
    }

    public int getLoses()
    {
        return loses;
    }

    public void addLose()
    {
        loses++;
    }

    public int getTies()
    {
        return ties;
    }

    public void addTie()
    {
        ties++;
    }

    public int getPointsFor()
    {
        return pointsFor;
    }

    public int getPointsAgainst()
    {
        return pointsAgainst;
    }

    public void addPointsFor(int score)
    {
        pointsFor += score;
    }

    public void addPointsAgainst(int score)
    {
        pointsAgainst += score;
    }

    @Override
    public String toString()
    {
        return "com.mayhoo.model.Team{" +
               "id=" + id +
               ", name='" + name + '\'' +
               ", division='" + division + '\'' +
               '}';
    }
}