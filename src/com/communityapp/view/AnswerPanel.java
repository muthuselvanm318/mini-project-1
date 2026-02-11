package com.communityapp.view;

import com.communityapp.controller.CommunityAppController;
import com.communityapp.model.Answer;

import javax.swing.*;
import java.awt.*;

public class AnswerPanel extends JPanel {
    public AnswerPanel(CommunityAppController controller, Answer answer, Runnable refreshCallback) {
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        JLabel answerLabel = new JLabel("<html><p>" + answer.getText() + "</p></html>");
        add(answerLabel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton likeButton = new JButton("Like (" + answer.getLikes() + ")");
        JButton replyButton = new JButton("Reply");

        likeButton.addActionListener(e -> {
            controller.addLike(answer);
            refreshCallback.run();
        });

        replyButton.addActionListener(e -> {
            String replyText = JOptionPane.showInputDialog(this, "Enter your reply:");
            if (replyText != null && !replyText.trim().isEmpty()) {
                controller.addReply(answer, replyText);
                refreshCallback.run();
            }
        });

        bottomPanel.add(likeButton);
        bottomPanel.add(replyButton);
        add(bottomPanel, BorderLayout.SOUTH);

        JPanel repliesPanel = new JPanel();
        repliesPanel.setLayout(new BoxLayout(repliesPanel, BoxLayout.Y_AXIS));
        repliesPanel.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 0)); // Indent replies

        for (Answer reply : answer.getReplies()) {
            AnswerPanel replyPanel = new AnswerPanel(controller, reply, refreshCallback);
            repliesPanel.add(replyPanel);
        }

        if (answer.getReplies().size() > 0) {
            add(repliesPanel, BorderLayout.EAST);
        }
    }
}
