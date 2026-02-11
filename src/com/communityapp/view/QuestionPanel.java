package com.communityapp.view;

import com.communityapp.controller.CommunityAppController;
import com.communityapp.model.Answer;
import com.communityapp.model.Question;

import javax.swing.*;
import java.awt.*;

public class QuestionPanel extends JPanel {
    public QuestionPanel(CommunityAppController controller, Question question, Runnable refreshCallback) {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEtchedBorder());

        JLabel questionLabel = new JLabel("<html><p>" + question.getText() + "</p></html>");
        add(questionLabel, BorderLayout.NORTH);

        if (question.getImagePath() != null && !question.getImagePath().isEmpty()) {
            // In a real app, you would load and display the image.
            JLabel imageLabel = new JLabel("Image at: " + question.getImagePath());
            add(imageLabel, BorderLayout.CENTER);
        }

        JPanel answersPanel = new JPanel();
        answersPanel.setLayout(new BoxLayout(answersPanel, BoxLayout.Y_AXIS));
        answersPanel.setBorder(BorderFactory.createTitledBorder("Answers"));

        for (Answer answer : question.getRankedAnswers()) {
            AnswerPanel answerPanel = new AnswerPanel(controller, answer, refreshCallback);
            answersPanel.add(answerPanel);
        }

        JScrollPane answersScrollPane = new JScrollPane(answersPanel);

        // Add answer input
        JPanel answerInputPanel = new JPanel(new BorderLayout());
        JTextArea answerTextArea = new JTextArea(2, 20);
        JButton postAnswerButton = new JButton("Post Answer");
        answerInputPanel.add(new JScrollPane(answerTextArea), BorderLayout.CENTER);
        answerInputPanel.add(postAnswerButton, BorderLayout.EAST);

        postAnswerButton.addActionListener(e -> {
            String answerText = answerTextArea.getText();
            if (!answerText.trim().isEmpty()) {
                controller.addAnswer(question, answerText);
                answerTextArea.setText("");
                refreshCallback.run();
            }
        });

        add(answersScrollPane, BorderLayout.CENTER);
        add(answerInputPanel, BorderLayout.SOUTH);

        JButton viewAnswersButton = new JButton("View Answers");
        add(viewAnswersButton, BorderLayout.SOUTH);

        viewAnswersButton.addActionListener(e -> {
            // Toggle visibility of answers
            answersScrollPane.setVisible(!answersScrollPane.isVisible());
        });

        // Initially hide the answers
        answersScrollPane.setVisible(false);
    }
}
