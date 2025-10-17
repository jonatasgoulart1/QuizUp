package com.example.quiz_online.Models;

public class UserScoreModel {
    private String username;
    private int score;
    private int totalQuestions;
    private long timeTaken;

    public UserScoreModel() {}

    public UserScoreModel(String username, int score, int totalQuestions, long timeTaken) {
        this.username = username;
        this.score = score;
        this.totalQuestions = totalQuestions;
        this.timeTaken = timeTaken;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public int getTotalQuestions() {
        return totalQuestions;
    }

    public void setTotalQuestions(int totalQuestions) {
        this.totalQuestions = totalQuestions;
    }

    public long getTimeTaken() {
        return timeTaken;
    }

    public void setTimeTaken(long timeTaken) {
        this.timeTaken = timeTaken;
    }
}
