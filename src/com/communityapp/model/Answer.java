package com.communityapp.model;

import java.util.ArrayList;
import java.util.List;

public class Answer {
    private String text;
    private User author;
    private int likes;
    private List<Answer> replies;

    public Answer(String text, User author) {
        this.text = text;
        this.author = author;
        this.likes = 0;
        this.replies = new ArrayList<>();
    }

    public String getText() {
        return text;
    }

    public User getAuthor() {
        return author;
    }

    public int getLikes() {
        return likes;
    }

    public void addLike() {
        this.likes++;
    }

    public List<Answer> getReplies() {
        return replies;
    }

    public void addReply(Answer reply) {
        this.replies.add(reply);
    }
}
