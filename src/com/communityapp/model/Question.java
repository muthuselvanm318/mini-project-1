package com.communityapp.model;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import java.util.UUID;

public class Question {
    private String id;
    private String text;
    private User author;
    public List<String> tags;
    public boolean isReported;
    private String imagePath;
    private List<Answer> answers;

    public Question(String text, User author, String imagePath) {
        this.id = UUID.randomUUID().toString();
        this.text = text;
        this.author = author;
        this.imagePath = imagePath;
        this.answers = new ArrayList<>();
    }

    public String getId() {
        return id;
    }

    public String getText() {
        return text;
    }

    public User getAuthor() {
        return author;
    }

    public String getImagePath() {
        return imagePath;
    }

    public List<Answer> getAnswers() {
        return answers;
    }

    public List<Answer> getRankedAnswers() {
        return answers.stream()
                .sorted(Comparator.comparingInt(Answer::getLikes).reversed())
                .collect(Collectors.toList());
    }

    public void addAnswer(Answer answer) {
        this.answers.add(answer);
    }
}
