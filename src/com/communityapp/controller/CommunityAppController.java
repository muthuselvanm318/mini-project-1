package com.communityapp.controller;

import com.communityapp.model.Answer;
import com.communityapp.model.Question;
import com.communityapp.model.User;

import java.util.ArrayList;
import java.util.List;

public class CommunityAppController {
    private List<User> users;
    private List<Question> questions;
    private User currentUser;

    public CommunityAppController() {
        this.users = new ArrayList<>();
        this.questions = new ArrayList<>();
        // For simplicity, let's create a default user.
        this.currentUser = new User("DefaultUser");
        this.users.add(currentUser);
    }

    public void addQuestion(String questionText, String imagePath) {
        Question newQuestion = new Question(questionText, currentUser, imagePath);
        questions.add(newQuestion);
    }

    public void addAnswer(Question question, String answerText) {
        Answer newAnswer = new Answer(answerText, currentUser);
        question.addAnswer(newAnswer);
    }

    public void addReply(Answer parentAnswer, String replyText) {
        Answer reply = new Answer(replyText, currentUser);
        parentAnswer.addReply(reply);
    }

    public void addLike(Answer answer) {
        answer.addLike();
        updateAllContributionScores();
    }

    public void updateAllContributionScores() {
        for (User user : users) {
            user.resetContributionScore();
        }

        for (Question question : questions) {
            List<Answer> rankedAnswers = question.getRankedAnswers();
            for (int i = 0; i < rankedAnswers.size(); i++) {
                Answer answer = rankedAnswers.get(i);
                User author = answer.getAuthor();
                if (i == 0) {
                    author.addContributionScore(5);
                } else if (i == 1) {
                    author.addContributionScore(3);
                } else if (i == 2) {
                    author.addContributionScore(2);
                }
            }
        }
    }

    public List<Question> getQuestions() {
        return questions;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public List<User> getTopContributors(int limit) {
        users.sort((u1, u2) -> Integer.compare(u2.getContributionScore(), u1.getContributionScore()));
        return users.subList(0, Math.min(limit, users.size()));
    }
}
