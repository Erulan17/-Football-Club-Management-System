package com.footballclub.dto;

/**
 * One row of the league table calculated from finished matches.
 * 3 points for a win, 1 for a draw, 0 for a loss.
 */
public class StandingRow {

    private final Long teamId;
    private final String teamName;
    private final String shortName;
    private final String color;
    private int played;
    private int won;
    private int drawn;
    private int lost;
    private int goalsFor;
    private int goalsAgainst;

    public StandingRow(Long teamId, String teamName, String shortName, String color) {
        this.teamId = teamId;
        this.teamName = teamName;
        this.shortName = shortName;
        this.color = color;
    }

    /** Adds one finished match from this team's point of view. */
    public void addResult(int scored, int conceded) {
        played++;
        goalsFor += scored;
        goalsAgainst += conceded;
        if (scored > conceded) {
            won++;
        } else if (scored == conceded) {
            drawn++;
        } else {
            lost++;
        }
    }

    public int getPoints() {
        return won * 3 + drawn;
    }

    public int getGoalDifference() {
        return goalsFor - goalsAgainst;
    }

    public Long getTeamId() {
        return teamId;
    }

    public String getTeamName() {
        return teamName;
    }

    public String getShortName() {
        return shortName;
    }

    public String getColor() {
        return color;
    }

    public int getPlayed() {
        return played;
    }

    public int getWon() {
        return won;
    }

    public int getDrawn() {
        return drawn;
    }

    public int getLost() {
        return lost;
    }

    public int getGoalsFor() {
        return goalsFor;
    }

    public int getGoalsAgainst() {
        return goalsAgainst;
    }
}
