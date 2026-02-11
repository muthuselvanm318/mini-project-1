package com.communityapp.view;

import com.communityapp.controller.CommunityAppController;
import com.communityapp.model.Question;
import com.communityapp.model.User;
import java.util.List;

import javax.swing.*;
import java.awt.*;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.concurrent.atomic.AtomicReference;

public class CommunityAppSwingGUI extends JFrame {

    private CommunityAppController controller;
    private JPanel centerPanel;
    private JPanel topContributorsPanel;

    public CommunityAppSwingGUI() {
        this.controller = new CommunityAppController();
        setTitle("Community Q&A Platform");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        Container contentPane = getContentPane();
        contentPane.setLayout(new BorderLayout());

        // Top panel for question submission
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBorder(BorderFactory.createTitledBorder("Ask a Question"));

        JTextArea questionTextArea = new JTextArea(3, 20);
        JScrollPane questionScrollPane = new JScrollPane(questionTextArea);
        topPanel.add(questionScrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton attachButton = new JButton("Attach Photo");
        JButton submitButton = new JButton("Submit");
        buttonPanel.add(attachButton);
        buttonPanel.add(submitButton);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        contentPane.add(topPanel, BorderLayout.NORTH);

        AtomicReference<String> imagePath = new AtomicReference<>();
        attachButton.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            int result = fileChooser.showOpenDialog(this);
            if (result == JFileChooser.APPROVE_OPTION) {
                imagePath.set(fileChooser.getSelectedFile().getAbsolutePath());
            }
        });

        submitButton.addActionListener(e -> {
            String questionText = questionTextArea.getText();
            if (!questionText.trim().isEmpty()) {
                controller.addQuestion(questionText, imagePath.get());
                questionTextArea.setText("");
                imagePath.set(null);
                refreshAll();
            }
        });

        // Center panel for displaying questions
        centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBorder(BorderFactory.createTitledBorder("Questions"));
        JScrollPane scrollPane = new JScrollPane(centerPanel);
        contentPane.add(scrollPane, BorderLayout.CENTER);

        // Right panel for top contributors
        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.setBorder(BorderFactory.createTitledBorder("Top Contributors"));
        rightPanel.setPreferredSize(new Dimension(200, 0));
        contentPane.add(rightPanel, BorderLayout.EAST);
        this.topContributorsPanel = rightPanel;

        refreshAll();
    }

    private void refreshAll() {
        refreshQuestions();
        refreshTopContributors();
    }

    private void refreshQuestions() {
        centerPanel.removeAll();
        for (Question question : controller.getQuestions()) {
            QuestionPanel questionPanel = new QuestionPanel(controller, question, this::refreshAll);
            centerPanel.add(questionPanel);
        }
        centerPanel.revalidate();
        centerPanel.repaint();
    }

    private void refreshTopContributors() {
        topContributorsPanel.removeAll();
        List<User> topUsers = controller.getTopContributors(3);
        for (int i = 0; i < topUsers.size(); i++) {
            com.communityapp.model.User user = topUsers.get(i);
            JLabel userLabel = new JLabel((i + 1) + ". " + user.getUsername() + " - " + user.getContributionScore() + " points");
            topContributorsPanel.add(userLabel);

            if (user.equals(controller.getCurrentUser())) {
                JButton certificateButton = new JButton("Generate Certificate");
                certificateButton.addActionListener(e -> generateCertificate(user));
                topContributorsPanel.add(certificateButton);
            }
        }
        topContributorsPanel.revalidate();
        topContributorsPanel.repaint();
    }

    private void generateCertificate(com.communityapp.model.User user) {
        try {
            String template = new String(Files.readAllBytes(Paths.get("resources/certificate_template.txt")));
            String certificateContent = template.replace("[USERNAME]", user.getUsername());

            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Save Certificate");
            int userSelection = fileChooser.showSaveDialog(this);

            if (userSelection == JFileChooser.APPROVE_OPTION) {
                File fileToSave = fileChooser.getSelectedFile();
                try (FileWriter writer = new FileWriter(fileToSave)) {
                    writer.write(certificateContent);
                }
                JOptionPane.showMessageDialog(this, "Certificate saved successfully!");
            }
        } catch (IOException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error generating certificate.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            CommunityAppSwingGUI app = new CommunityAppSwingGUI();
            app.setVisible(true);
        });
    }
}
