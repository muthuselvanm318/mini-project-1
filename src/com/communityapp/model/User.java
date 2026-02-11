package com.communityapp.model;

import java.util.HashMap;
import java.util.Map;

public class User {
    private String username;
    private int contributionScore;
    private Map<String, Integer> pointsPerQuestion = new HashMap<>();

    public User(String username) {
        this.username = username;
        this.contributionScore = 0;
    }

    public String getUsername() {
        return username;
    }

    public int getContributionScore() {
        return contributionScore;
    }

    public void addContributionScore(int points) {
        this.contributionScore += points;
    }

    public void setContributionScore(int score) {
        this.contributionScore = score;
    }

    public void updatePointsForQuestion(String questionId, int points) {
        int oldPoints = pointsPerQuestion.getOrDefault(questionId, 0);
        addContributionScore(points - oldPoints);
        pointsPerQuestion.put(questionId, points);
    }

    public void resetContributionScore() {
        this.contributionScore = 0;
        this.pointsPerQuestion.clear();
    }
}
