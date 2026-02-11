import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.regex.Matcher;

public class CommunityAppGUI extends JFrame {

    private static College college;
    private static User currentUser = null;
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private JPanel contentPanel; 
    private CardLayout contentCardLayout;
    
 
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );
    
   
    private boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        Matcher matcher = EMAIL_PATTERN.matcher(email.trim());
        return matcher.matches();
    }

    public CommunityAppGUI() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            
        }
        setTitle("College Community App");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Load college data
        college = DatabaseManager.loadCollege("Demo College");

        // Shutdown hook to save data
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("\nSaving data...");
            DatabaseManager.saveCollege(college);
            System.out.println("Data saved successfully!");
        }));

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        // Create panels
        JPanel loginPanel = createLoginPanel();
        JPanel registerPanel = createRegisterPanel();

        // Add panels to the main panel
        mainPanel.add(loginPanel, "login");
        mainPanel.add(registerPanel, "register");
        // The main menu panel will be created and added after login

        add(mainPanel, BorderLayout.CENTER);

        // Show login panel first
        cardLayout.show(mainPanel, "login");
    }

    private JPanel createLoginPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        // Title
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        JLabel titleLabel = new JLabel("Welcome to the Community App");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        panel.add(titleLabel, gbc);

        // Role selection
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.LINE_END;
        panel.add(new JLabel("Role:"), gbc);

        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.LINE_START;
        JComboBox<UserRole> roleComboBox = new JComboBox<>(UserRole.values());
        panel.add(roleComboBox, gbc);

        // Email
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.anchor = GridBagConstraints.LINE_END;
        panel.add(new JLabel("Email:"), gbc);

        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.LINE_START;
        JTextField emailField = new JTextField(20);
        panel.add(emailField, gbc);

        // Roll Number (for students)
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.anchor = GridBagConstraints.LINE_END;
        JLabel rollNumberLabel = new JLabel("Roll Number:");
        panel.add(rollNumberLabel, gbc);

        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.LINE_START;
        JTextField rollNumberField = new JTextField(20);
        panel.add(rollNumberField, gbc);

        // Show/hide roll number based on role
        roleComboBox.addActionListener(_ -> {
            UserRole selectedRole = (UserRole) roleComboBox.getSelectedItem();
            rollNumberLabel.setVisible(selectedRole == UserRole.STUDENT);
            rollNumberField.setVisible(selectedRole == UserRole.STUDENT);
        });

        // Login Button
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        JButton loginButton = new JButton("Login");
        panel.add(loginButton, gbc);

        // Register Button
        gbc.gridy = 5;
        JButton registerButton = new JButton("Don't have an account? Register");
        registerButton.setBorderPainted(false);
        registerButton.setContentAreaFilled(false);
        registerButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        panel.add(registerButton, gbc);

        // Register button action
        registerButton.addActionListener(_ -> cardLayout.show(mainPanel, "register"));

        // Login action
        loginButton.addActionListener(_ -> {
            UserRole role = (UserRole) roleComboBox.getSelectedItem();
            String email = emailField.getText();
            String rollNumber = rollNumberField.getText();

            boolean loggedIn = false;
            for (User u : college.users) {
                if (role == UserRole.STUDENT) {
                    if (u.role == role && u.email.equals(email) && u.rollNumber.equals(rollNumber)) {
                        currentUser = u;
                        loggedIn = true;
                        break;
                    }
                } else { // Teacher
                    if (u.role == role && u.email.equals(email)) {
                        currentUser = u;
                        loggedIn = true;
                        break;
                    }
                }
            }

            if (loggedIn) {
                JOptionPane.showMessageDialog(this, "Login successful! Welcome, " + currentUser.name + ".");
                // Create and show the main menu for the logged-in user
                createMainMenuPanel(); // This will now create and add the toolbar
                cardLayout.show(mainPanel, "mainMenu");
            } else {
                JOptionPane.showMessageDialog(this, "Login failed. Please check your credentials.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        return panel;
    }

    private JPanel createRegisterPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        // Title
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        JLabel titleLabel = new JLabel("Register");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        panel.add(titleLabel, gbc);

        // Name
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.LINE_END;
        panel.add(new JLabel("Name:"), gbc);
        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.LINE_START;
        JTextField nameField = new JTextField(20);
        panel.add(nameField, gbc);

        // Email
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.anchor = GridBagConstraints.LINE_END;
        panel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.LINE_START;
        JTextField emailField = new JTextField(20);
        panel.add(emailField, gbc);

        // Role
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.anchor = GridBagConstraints.LINE_END;
        panel.add(new JLabel("Role:"), gbc);
        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.LINE_START;
        JComboBox<UserRole> roleComboBox = new JComboBox<>(UserRole.values());
        panel.add(roleComboBox, gbc);

        // Roll Number
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.anchor = GridBagConstraints.LINE_END;
        JLabel rollNumberLabel = new JLabel("Roll Number:");
        panel.add(rollNumberLabel, gbc);
        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.LINE_START;
        JTextField rollNumberField = new JTextField(20);
        panel.add(rollNumberField, gbc);

        // Department
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.anchor = GridBagConstraints.LINE_END;
        JLabel deptLabel = new JLabel("Department:");
        panel.add(deptLabel, gbc);
        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.LINE_START;
        JComboBox<DepartmentType> deptComboBox = new JComboBox<>(DepartmentType.values());
        panel.add(deptComboBox, gbc);

        // Year
        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.anchor = GridBagConstraints.LINE_END;
        JLabel yearLabel = new JLabel("Year:");
        panel.add(yearLabel, gbc);
        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.LINE_START;
        String[] years = {"I", "II", "III", "IV"};
        JComboBox<String> yearComboBox = new JComboBox<>(years);
        panel.add(yearComboBox, gbc);

        // Section
        gbc.gridx = 0;
        gbc.gridy = 7;
        gbc.anchor = GridBagConstraints.LINE_END;
        JLabel sectionLabel = new JLabel("Section:");
        panel.add(sectionLabel, gbc);
        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.LINE_START;
        String[] sections = {"A", "B", "C", "D", "E", "F"};
        JComboBox<String> sectionComboBox = new JComboBox<>(sections);
        panel.add(sectionComboBox, gbc);

        // Batch
        gbc.gridx = 0;
        gbc.gridy = 8;
        gbc.anchor = GridBagConstraints.LINE_END;
        JLabel batchLabel = new JLabel("Batch (e.g., 2021-2025):");
        panel.add(batchLabel, gbc);
        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.LINE_START;
        JTextField batchField = new JTextField(20);
        panel.add(batchField, gbc);

        // Class Name
        gbc.gridx = 0;
        gbc.gridy = 9;
        gbc.anchor = GridBagConstraints.LINE_END;
        JLabel classNameLabel = new JLabel("Class Name (e.g., CSE-A):");
        panel.add(classNameLabel, gbc);
        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.LINE_START;
        JTextField classNameField = new JTextField(20);
        panel.add(classNameField, gbc);

        // Show/hide fields based on role
        roleComboBox.addActionListener(_ -> {
            UserRole selectedRole = (UserRole) roleComboBox.getSelectedItem();
            boolean isStudent = selectedRole == UserRole.STUDENT;
            boolean isAdmin = selectedRole == UserRole.ADMIN;
            
            // Student-only fields
            rollNumberLabel.setVisible(isStudent);
            rollNumberField.setVisible(isStudent);
            batchLabel.setVisible(isStudent);
            batchField.setVisible(isStudent);
            classNameLabel.setVisible(isStudent);
            classNameField.setVisible(isStudent);
            
            // Admin doesn't need department, year, or section
            deptLabel.setVisible(!isAdmin);
            deptComboBox.setVisible(!isAdmin);
            yearLabel.setVisible(!isAdmin);
            yearComboBox.setVisible(!isAdmin);
            sectionLabel.setVisible(!isAdmin);
            sectionComboBox.setVisible(!isAdmin);
        });

        // Register Button
        gbc.gridx = 0;
        gbc.gridy = 10;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        JButton registerButton = new JButton("Register");
        panel.add(registerButton, gbc);

        // Back to Login Button
        gbc.gridy = 11;
        JButton backButton = new JButton("Already have an account? Login");
        backButton.setBorderPainted(false);
        backButton.setContentAreaFilled(false);
        backButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        panel.add(backButton, gbc);

        // Register action
        registerButton.addActionListener(_ -> {
            String name = nameField.getText();
            String email = emailField.getText();
            UserRole role = (UserRole) roleComboBox.getSelectedItem();
            
            // Handle different roles
            String rollNumber;
            String year;
            String section;
            String batch;
            String className;
            DepartmentType dept;
            
            if (role == UserRole.ADMIN) {
                rollNumber = "A-" + java.util.UUID.randomUUID().toString().substring(0, 8);
                year = "N/A";
                section = "N/A";
                batch = "N/A";
                className = "N/A";
                dept = DepartmentType.OTHER; // Default department for admin
            } else if (role == UserRole.STUDENT) {
                rollNumber = rollNumberField.getText();
                year = (String) yearComboBox.getSelectedItem();
                section = (String) sectionComboBox.getSelectedItem();
                batch = batchField.getText();
                className = classNameField.getText();
                dept = (DepartmentType) deptComboBox.getSelectedItem();
            } else { // TEACHER
                rollNumber = "T-" + java.util.UUID.randomUUID().toString().substring(0, 8);
                year = (String) yearComboBox.getSelectedItem();
                section = (String) sectionComboBox.getSelectedItem();
                batch = "N/A";
                className = "N/A";
                dept = (DepartmentType) deptComboBox.getSelectedItem();
            }

            // Basic validation
            if (name.isEmpty() || email.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all required fields.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Email validation
            if (!isValidEmail(email)) {
                JOptionPane.showMessageDialog(this, 
                    "Invalid email format. Please enter a valid email address (e.g., user@example.com).", 
                    "Invalid Email", 
                    JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (role == UserRole.STUDENT && (rollNumber.isEmpty() || batch.isEmpty() || className.isEmpty())) {
                JOptionPane.showMessageDialog(this, "Please fill in all required fields.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Check for duplicates
            for (User u : college.users) {
                if (u.rollNumber.equals(rollNumber) || u.email.equals(email)) {
                    JOptionPane.showMessageDialog(this, "User with this roll number or email already exists.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }

            User user = new User(rollNumber, name, email, role, dept, year, section, batch, className);
            college.users.add(user);
            if (role == UserRole.STUDENT) {
                college.ensureBatchSpace(batch, dept);
                college.ensureClassSpace(className);
            }
            DatabaseManager.saveCollege(college);

            JOptionPane.showMessageDialog(this, "Registration successful! You can now login.");
            cardLayout.show(mainPanel, "login");
        });

        // Back button action
        backButton.addActionListener(_ -> cardLayout.show(mainPanel, "login"));

        return panel;
    }
            private void createMainMenuPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        if (currentUser != null) {
            JLabel welcomeLabel = new JLabel("Welcome, " + currentUser.name + " (" + currentUser.department.name() + ")");
            welcomeLabel.setFont(new Font("Arial", Font.BOLD, 16));
            headerPanel.add(welcomeLabel, BorderLayout.WEST);

            JLabel scoreLabel = new JLabel("Score: " + currentUser.contributionScore + (currentUser.hasCertification ? " 🏆" : ""));
            headerPanel.add(scoreLabel, BorderLayout.EAST);
        }
        panel.add(headerPanel, BorderLayout.NORTH);

        // Main content area (for different views)
        contentCardLayout = new CardLayout();
        contentPanel = new JPanel(contentCardLayout);
        JPanel welcomePanel = new JPanel(new GridBagLayout());
        welcomePanel.add(new JLabel("Select an option from the toolbar.")); // Updated text
        contentPanel.add(welcomePanel, "welcome");
        contentPanel.add(createTopContributorsPanel(), "topContributors");
        contentPanel.add(createAskQuestionPanel(), "askQuestion");
        contentPanel.add(createAnswerQuestionsPanel(), "answerQuestions");
        contentPanel.add(createReportComplaintPanel(), "reportComplaint");
        contentPanel.add(createViewComplaintsPanel(), "viewComplaints");
        contentPanel.add(createViewAllUsersPanel(), "viewAllUsers");
        contentPanel.add(createMyProfilePanel(), "myProfile");

        // The contentPanel is now the main component returned by this method
        mainPanel.add(contentPanel, "mainMenu");
        contentCardLayout.show(contentPanel, "welcome");

        // Tool Bar
        JToolBar toolBar = new JToolBar();
        toolBar.setFloatable(false);

        if (currentUser != null) {
            if (currentUser.role == UserRole.STUDENT) {
                JButton askQuestionButton = new JButton("Ask a Question");
                askQuestionButton.addActionListener(_ -> contentCardLayout.show(contentPanel, "askQuestion"));
                toolBar.add(askQuestionButton);

                JButton answerQuestionsButton = new JButton("Answer Questions");
                answerQuestionsButton.addActionListener(_ -> contentCardLayout.show(contentPanel, "answerQuestions"));
                toolBar.add(answerQuestionsButton);

                JButton reportComplaintButton = new JButton("Report Complaints");
                reportComplaintButton.addActionListener(_ -> contentCardLayout.show(contentPanel, "reportComplaint"));
                toolBar.add(reportComplaintButton);

                JButton viewTopContributorsButton = new JButton("View Top Contributors");
                viewTopContributorsButton.addActionListener(_ -> {
                    if (contentPanel.getComponentCount() > 1) {
                        contentPanel.remove(1);
                    }
                    contentPanel.add(createTopContributorsPanel(), "topContributors", 1);
                    contentCardLayout.show(contentPanel, "topContributors");
                });
                toolBar.add(viewTopContributorsButton);

                JButton myProfileButton = new JButton("My Profile");
                myProfileButton.addActionListener(_ -> {
                    // Refresh profile panel with latest data
                    for (int i = 0; i < contentPanel.getComponentCount(); i++) {
                        Component comp = contentPanel.getComponent(i);
                        if (comp instanceof JPanel) {
                            // Find and remove the myProfile panel (index 7)
                            if (i == 7) {
                                contentPanel.remove(i);
                                contentPanel.add(createMyProfilePanel(), "myProfile", i);
                                break;
                            }
                        }
                    }
                    contentCardLayout.show(contentPanel, "myProfile");
                });
                toolBar.add(myProfileButton);

                JButton circularsButton = new JButton("Circulars");
                circularsButton.addActionListener(_ -> {
                    if (contentPanel.getComponentCount() > 7) {
                        contentPanel.remove(7);
                    }
                    contentPanel.add(createCircularsPanel(), "circulars", 7);
                    contentCardLayout.show(contentPanel, "circulars");
                });
                toolBar.add(circularsButton);

            } else if (currentUser.role == UserRole.TEACHER) {
                JButton viewComplaintsButton = new JButton("View Complaints");
                viewComplaintsButton.addActionListener(_ -> {
                    if (contentPanel.getComponentCount() > 5) {
                        contentPanel.remove(5);
                    }
                    contentPanel.add(createViewComplaintsPanel(), "viewComplaints", 5);
                    contentCardLayout.show(contentPanel, "viewComplaints");
                });
                toolBar.add(viewComplaintsButton);

                JButton viewTopContributorsButton = new JButton("View Top Contributors");
                viewTopContributorsButton.addActionListener(_ -> contentCardLayout.show(contentPanel, "topContributors"));
                toolBar.add(viewTopContributorsButton);

                JButton viewClassStudentsButton = new JButton("Class Students");
                viewClassStudentsButton.addActionListener(_ -> {
                    if (contentPanel.getComponentCount() > 6) {
                        contentPanel.remove(6);
                    }
                    contentPanel.add(createClassStudentsPanel(), "viewAllUsers", 6);
                    contentCardLayout.show(contentPanel, "viewAllUsers");
                });
                toolBar.add(viewClassStudentsButton);

                JButton circularsButton = new JButton("Circulars");
                circularsButton.addActionListener(_ -> {
                    if (contentPanel.getComponentCount() > 7) {
                        contentPanel.remove(7);
                    }
                    contentPanel.add(createCircularsPanel(), "circulars", 7);
                    contentCardLayout.show(contentPanel, "circulars");
                });
                toolBar.add(circularsButton);

                JButton myProfileButton = new JButton("My Profile");
                myProfileButton.addActionListener(_ -> {
                    // Refresh profile panel with latest data
                    for (int i = 0; i < contentPanel.getComponentCount(); i++) {
                        Component comp = contentPanel.getComponent(i);
                        if (comp instanceof JPanel) {
                            // Find and remove the myProfile panel (index 7)
                            if (i == 7) {
                                contentPanel.remove(i);
                                contentPanel.add(createMyProfilePanel(), "myProfile", i);
                                break;
                            }
                        }
                    }
                    contentCardLayout.show(contentPanel, "myProfile");
                });
                toolBar.add(myProfileButton);

            } else if (currentUser.role == UserRole.ADMIN) {
                JButton postCircularButton = new JButton("Post Circular");
                postCircularButton.addActionListener(_ -> {
                    if (contentPanel.getComponentCount() > 8) {
                        contentPanel.remove(8);
                    }
                    contentPanel.add(createPostCircularPanel(), "postCircular", 8);
                    contentCardLayout.show(contentPanel, "postCircular");
                });
                toolBar.add(postCircularButton);

                JButton myProfileButton = new JButton("My Profile");
                myProfileButton.addActionListener(_ -> {
                    // Refresh profile panel with latest data
                    for (int i = 0; i < contentPanel.getComponentCount(); i++) {
                        Component comp = contentPanel.getComponent(i);
                        if (comp instanceof JPanel) {
                            // Find and remove the myProfile panel (index 7)
                            if (i == 7) {
                                contentPanel.remove(i);
                                contentPanel.add(createMyProfilePanel(), "myProfile", i);
                                break;
                            }
                        }
                    }
                    contentCardLayout.show(contentPanel, "myProfile");
                });
                toolBar.add(myProfileButton);
            }
        }

        toolBar.add(Box.createHorizontalGlue());

        JButton logoutButton = new JButton("Logout");
        logoutButton.addActionListener(_ -> {
            if (mainPanel.getComponentCount() > 2) {
                mainPanel.remove(2);
            }
            remove(toolBar); // Remove toolbar on logout
            currentUser = null;
            cardLayout.show(mainPanel, "login");
        });
        toolBar.add(logoutButton);

        // Add the toolbar to the frame's NORTH position
        add(toolBar, BorderLayout.NORTH);
        revalidate();
        repaint();

    }

    private JPanel createAskQuestionPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Ask a Question"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.LINE_START;

        // Department selection
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("Department:"), gbc);
        gbc.gridx = 1;
        JComboBox<DepartmentType> deptComboBox = new JComboBox<>(DepartmentType.values());
        panel.add(deptComboBox, gbc);

        // Question content
        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(new JLabel("Question:"), gbc);
        gbc.gridx = 1;
        JTextArea questionArea = new JTextArea(5, 30);
        questionArea.setLineWrap(true);
        questionArea.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(questionArea);
        panel.add(scrollPane, gbc);

        // Tags
        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(new JLabel("Tags (comma-separated):"), gbc);
        gbc.gridx = 1;
        JTextField tagsField = new JTextField(30);
        panel.add(tagsField, gbc);

        // Image Upload (Optional)
        gbc.gridx = 0;
        gbc.gridy = 3;
        panel.add(new JLabel("Image (Optional):"), gbc);
        gbc.gridx = 1;
        JPanel imagePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton chooseImageButton = new JButton("Choose Image");
        JLabel imageFileLabel = new JLabel("No image selected");
        imagePanel.add(chooseImageButton);
        imagePanel.add(imageFileLabel);
        panel.add(imagePanel, gbc);

        final String[] selectedImagePath = {null};
        chooseImageButton.addActionListener(_ -> {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                "Image files", "jpg", "jpeg", "png", "gif", "bmp"));
            int result = fileChooser.showOpenDialog(panel);
            if (result == JFileChooser.APPROVE_OPTION) {
                selectedImagePath[0] = fileChooser.getSelectedFile().getAbsolutePath();
                imageFileLabel.setText(fileChooser.getSelectedFile().getName());
            }
        });

        // Submit button
        gbc.gridx = 1;
        gbc.gridy = 4;
        gbc.anchor = GridBagConstraints.CENTER;
        JButton submitButton = new JButton("Submit");
        panel.add(submitButton, gbc);

        // Submit action
        submitButton.addActionListener(_ -> {
            DepartmentType dept = (DepartmentType) deptComboBox.getSelectedItem();
            String content = questionArea.getText();
            String tagsLine = tagsField.getText();

            if (content.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Question cannot be empty.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            List<String> tags = tagsLine.isEmpty() ? new ArrayList<>() : java.util.Arrays.asList(tagsLine.split(","));
            String qid = java.util.UUID.randomUUID().toString();
            Question q = new Question(qid, content, currentUser, dept, tags, selectedImagePath[0]);
            college.departmentSpaces.get(dept).questions.add(q);
            DatabaseManager.saveCollege(college);

            JOptionPane.showMessageDialog(this, "Question posted successfully!");
            questionArea.setText("");
            tagsField.setText("");
            imageFileLabel.setText("No image selected");
            selectedImagePath[0] = null;
            contentCardLayout.show(contentPanel, "welcome");
        });

        return panel;
    }

    private JPanel createAnswerQuestionsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("Answer Questions"));

        // Top panel with department selection, search, and refresh
        JPanel topPanel = new JPanel(new BorderLayout(5, 5));
        
        // Department and refresh row
        JPanel deptPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        deptPanel.add(new JLabel("Select Department:"));
        JComboBox<DepartmentType> deptComboBox = new JComboBox<>(DepartmentType.values());
        deptPanel.add(deptComboBox);
        JButton refreshButton = new JButton("Refresh");
        deptPanel.add(refreshButton);
        topPanel.add(deptPanel, BorderLayout.NORTH);
        
        // Search row
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Search Questions:"));
        JTextField searchField = new JTextField(30);
        searchPanel.add(searchField);
        JButton searchButton = new JButton("Search");
        searchPanel.add(searchButton);
        JButton clearSearchButton = new JButton("Clear");
        searchPanel.add(clearSearchButton);
        topPanel.add(searchPanel, BorderLayout.SOUTH);
        
        panel.add(topPanel, BorderLayout.NORTH);

        // Main content split pane
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        splitPane.setResizeWeight(0.4);
        panel.add(splitPane, BorderLayout.CENTER);

        // Questions list
        DefaultListModel<Question> listModel = new DefaultListModel<>();
        JList<Question> questionList = new JList<>(listModel);
        questionList.setCellRenderer(new QuestionListCellRenderer());
        JScrollPane questionScrollPane = new JScrollPane(questionList);
        splitPane.setTopComponent(questionScrollPane);

        // Answers display area
        JPanel answersPanel = new JPanel();
        answersPanel.setLayout(new BoxLayout(answersPanel, BoxLayout.Y_AXIS));
        JScrollPane answersScrollPane = new JScrollPane(answersPanel);
        answersScrollPane.setBorder(BorderFactory.createTitledBorder("Answers"));
        splitPane.setBottomComponent(answersScrollPane);

        // Function to load questions with optional search filter
        Runnable loadQuestions = () -> {
            DepartmentType selectedDept = (DepartmentType) deptComboBox.getSelectedItem();
            String searchText = searchField.getText().trim().toLowerCase();
            listModel.clear();
            if (selectedDept != null) {
                DepartmentChatSpace space = college.departmentSpaces.get(selectedDept);
                if (space != null) {
                    // Sort questions to show unanswered ones first
                    List<Question> sortedQuestions = new ArrayList<>(space.questions);
                    sortedQuestions.sort((q1, q2) -> Integer.compare(q1.answers.size(), q2.answers.size()));
                    
                    for (Question q : sortedQuestions) {
                        // Apply search filter if search text is provided
                        if (searchText.isEmpty()) {
                            listModel.addElement(q);
                        } else {
                            // Search in question content and tags
                            boolean matches = q.content.toLowerCase().contains(searchText);
                            if (!matches) {
                                for (String tag : q.tags) {
                                    if (tag.toLowerCase().contains(searchText)) {
                                        matches = true;
                                        break;
                                    }
                                }
                            }
                            if (matches) {
                                listModel.addElement(q);
                            }
                        }
                    }
                }
            }
            answersPanel.removeAll();
            answersPanel.revalidate();
            answersPanel.repaint();
        };

        // Function to display answers for a selected question (using array for self-reference)
        final Runnable[] displayAnswersHolder = new Runnable[1];
        Runnable displayAnswers = () -> {
            Question selectedQuestion = questionList.getSelectedValue();
            answersPanel.removeAll();
            if (selectedQuestion != null) {
                // Display question image if it exists
                if (selectedQuestion.imagePath != null && !selectedQuestion.imagePath.isEmpty()) {
                    try {
                        java.io.File imageFile = new java.io.File(selectedQuestion.imagePath);
                        if (imageFile.exists()) {
                            ImageIcon imageIcon = new ImageIcon(selectedQuestion.imagePath);
                            // Scale image to fit width (max 400px)
                            int maxWidth = 400;
                            if (imageIcon.getIconWidth() > maxWidth) {
                                Image scaledImage = imageIcon.getImage().getScaledInstance(
                                    maxWidth, 
                                    (imageIcon.getIconHeight() * maxWidth) / imageIcon.getIconWidth(), 
                                    Image.SCALE_SMOOTH
                                );
                                imageIcon = new ImageIcon(scaledImage);
                            }
                            JLabel imageLabel = new JLabel(imageIcon);
                            imageLabel.setBorder(BorderFactory.createCompoundBorder(
                                BorderFactory.createTitledBorder("Question Image"),
                                BorderFactory.createEmptyBorder(5, 5, 5, 5)
                            ));
                            answersPanel.add(imageLabel);
                            answersPanel.add(Box.createVerticalStrut(10));
                        }
                    } catch (Exception e) {
                        // If image can't be loaded, just skip it
                        System.err.println("Could not load image: " + e.getMessage());
                    }
                }

                // Sort answers by likes
                List<Answer> sortedAnswers = new ArrayList<>(selectedQuestion.answers);
                sortedAnswers.sort((a1, a2) -> Integer.compare(a2.likes, a1.likes));

                for (Answer ans : sortedAnswers) {
                    JPanel answerEntryPanel = new JPanel(new BorderLayout(5, 5));
                    answerEntryPanel.setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createMatteBorder(0, 0, 1, 0, Color.GRAY),
                            BorderFactory.createEmptyBorder(5, 5, 5, 5)
                    ));

                    JLabel answerLabel = new JLabel("<html><p>" + ans.content + "</p></html>");
                    JLabel authorLabel = new JLabel("- " + ans.answeredBy.name);
                    authorLabel.setFont(authorLabel.getFont().deriveFont(Font.ITALIC));

                    JPanel infoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
                    infoPanel.add(authorLabel);

                    JButton likeButton = new JButton("Like (" + ans.likes + ")");
                    likeButton.addActionListener(_ -> {
                        // Check if user has already liked any answer in this question
                        if (selectedQuestion.usersWhoLiked.contains(currentUser.rollNumber)) {
                            JOptionPane.showMessageDialog(panel, "You can only like one answer per question. You have already liked an answer for this question.", "Info", JOptionPane.INFORMATION_MESSAGE);
                            return;
                        }
                        if (ans.answeredBy.rollNumber.equals(currentUser.rollNumber)) {
                            JOptionPane.showMessageDialog(panel, "You cannot like your own answer.", "Info", JOptionPane.INFORMATION_MESSAGE);
                            return;
                        }

                        // Add user to question's liked users set
                        selectedQuestion.usersWhoLiked.add(currentUser.rollNumber);
                        ans.likedBy.add(currentUser.rollNumber);
                        ans.likes++;
                        recalculateQuestionScores(selectedQuestion); // Recalculate top 3 scores
                        DatabaseManager.saveCollege(college);
                        
                        // Refresh the entire answers display to update all buttons
                        displayAnswersHolder[0].run();
                        updateScoreLabel(); // Refresh the main score label
                    });

                    // Disable button if user has already liked any answer in this question or it's their own answer
                    if (selectedQuestion.usersWhoLiked.contains(currentUser.rollNumber) || ans.answeredBy.rollNumber.equals(currentUser.rollNumber)) {
                        likeButton.setEnabled(false);
                    }

                    JPanel bottomPanel = new JPanel(new BorderLayout());
                    bottomPanel.add(infoPanel, BorderLayout.CENTER);
                    bottomPanel.add(likeButton, BorderLayout.EAST);

                    answerEntryPanel.add(answerLabel, BorderLayout.CENTER);
                    answerEntryPanel.add(bottomPanel, BorderLayout.SOUTH);
                    answersPanel.add(answerEntryPanel);
                }
            }
            answersPanel.revalidate();
            answersPanel.repaint();
        };
        displayAnswersHolder[0] = displayAnswers;

        // Event listeners
        deptComboBox.addActionListener(_ -> loadQuestions.run());
        refreshButton.addActionListener(_ -> loadQuestions.run());
        searchButton.addActionListener(_ -> loadQuestions.run());
        clearSearchButton.addActionListener(_ -> {
            searchField.setText("");
            loadQuestions.run();
        });
        // Allow search on Enter key
        searchField.addActionListener(_ -> loadQuestions.run());
        questionList.addListSelectionListener(_ -> displayAnswers.run());

        // Answer button
        JButton answerButton = new JButton("Answer Selected Question");
        panel.add(answerButton, BorderLayout.SOUTH);

        answerButton.addActionListener(_ -> {
            Question selectedQuestion = questionList.getSelectedValue();
            if (selectedQuestion == null) {
                JOptionPane.showMessageDialog(this, "Please select a question to answer.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Prevent user from answering their own question
            if (selectedQuestion.askedBy.rollNumber.equals(currentUser.rollNumber)) {
                JOptionPane.showMessageDialog(this, "You cannot answer your own question.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String answerContent = JOptionPane.showInputDialog(this, "Enter your answer:");
            if (answerContent != null && !answerContent.trim().isEmpty()) {
                String aid = java.util.UUID.randomUUID().toString();
                Answer ans = new Answer(aid, answerContent, currentUser);
                selectedQuestion.answers.add(ans);
                recalculateQuestionScores(selectedQuestion); // Recalculate scores with new answer
                DatabaseManager.saveCollege(college);
                JOptionPane.showMessageDialog(this, "Answer posted successfully!");
                displayAnswers.run(); // Refresh the answers view
                updateScoreLabel(); // Refresh the main score label
            }
        });

        // Initial load
        if (deptComboBox.getItemCount() > 0) {
            deptComboBox.setSelectedIndex(0);
        }

        return panel;
    }

    private void updateScoreLabel() {
        // Find the score label in the header and update it
        if (mainPanel.getComponentCount() > 2) {
            JPanel mainMenu = (JPanel) mainPanel.getComponent(2);
            JPanel headerPanel = (JPanel) mainMenu.getComponent(0);
            for (Component comp : headerPanel.getComponents()) {
                if (comp instanceof JLabel && ((JLabel) comp).getText().startsWith("Score:")) {
                    ((JLabel) comp).setText("Score: " + currentUser.contributionScore + (currentUser.hasCertification ? " 🏆" : ""));
                    break;
                }
            }
        }
    }

    /**
     * Recalculates scores for all answers in a question based on top 3 ranking.
     * Only top 3 answers get points: 1st=5, 2nd=3, 3rd=2.
     * This method removes old scores and assigns new ones based on current rankings.
     */
    private void recalculateQuestionScores(Question question) {
        // Reset all user scores to 0
        for (User user : college.users) {
            user.contributionScore = 0;
        }

        // Recalculate scores for ALL questions in ALL departments
        for (DepartmentChatSpace space : college.departmentSpaces.values()) {
            for (Question q : space.questions) {
                // Sort answers by likes (descending)
                List<Answer> sortedAnswers = new ArrayList<>(q.answers);
                sortedAnswers.sort((a1, a2) -> Integer.compare(a2.likes, a1.likes));

                // Award points to top 3
                for (int i = 0; i < Math.min(3, sortedAnswers.size()); i++) {
                    Answer ans = sortedAnswers.get(i);
                    int points = 0;
                    if (i == 0) points = 5;      // 1st place
                    else if (i == 1) points = 3; // 2nd place
                    else if (i == 2) points = 2; // 3rd place
                    
                    ans.answeredBy.contributionScore += points;
                }
            }
        }
    }

    private JPanel createReportComplaintPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Report a User"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.LINE_START;

        // Roll number of user to report
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("Roll Number of User to Report:"), gbc);
        gbc.gridx = 1;
        JTextField rollNumberField = new JTextField(20);
        panel.add(rollNumberField, gbc);

        // Reason for complaint
        gbc.gridx = 0;
        gbc.gridy = 1;
        panel.add(new JLabel("Reason:"), gbc);
        gbc.gridx = 1;
        JTextArea reasonArea = new JTextArea(5, 30);
        reasonArea.setLineWrap(true);
        reasonArea.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(reasonArea);
        panel.add(scrollPane, gbc);

        // Submit button
        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        JButton submitButton = new JButton("Submit Complaint");
        panel.add(submitButton, gbc);

        // Submit action
        submitButton.addActionListener(_ -> {
            String rollNumber = rollNumberField.getText();
            String reason = reasonArea.getText();

            if (rollNumber.trim().isEmpty() || reason.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill in all fields.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            User reportedUser = null;
            for (User u : college.users) {
                if (u.rollNumber.equals(rollNumber)) {
                    reportedUser = u;
                    break;
                }
            }

            if (reportedUser == null) {
                JOptionPane.showMessageDialog(this, "User with the specified roll number not found.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String cid = java.util.UUID.randomUUID().toString();
            Complaint comp = new Complaint(cid, reportedUser, currentUser, reason);
            college.complaints.add(comp);
            DatabaseManager.saveCollege(college);

            JOptionPane.showMessageDialog(this, "Complaint submitted successfully.");
            rollNumberField.setText("");
            reasonArea.setText("");
            contentCardLayout.show(contentPanel, "welcome");
        });

        return panel;
    }

    private JPanel createViewComplaintsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("All Complaints"));

        // Table data
        String[] columnNames = {"Reported User", "Reported By", "Reason", "Resolved"};
        Object[][] data = new Object[college.complaints.size()][4];
        for (int i = 0; i < college.complaints.size(); i++) {
            Complaint c = college.complaints.get(i);
            data[i][0] = c.reportedUser.name + " (" + c.reportedUser.rollNumber + ")";
            data[i][1] = c.reportedBy.name;
            data[i][2] = c.reason;
            data[i][3] = c.resolved ? "Yes" : "No";
        }

        JTable table = new JTable(data, columnNames);
        table.setFillsViewportHeight(true);
        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Resolve button
        JButton resolveButton = new JButton("Mark Selected as Resolved");
        panel.add(resolveButton, BorderLayout.SOUTH);

        resolveButton.addActionListener(_ -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Please select a complaint to resolve.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Complaint selectedComplaint = college.complaints.get(selectedRow);
            if (!selectedComplaint.resolved) {
                selectedComplaint.resolved = true;
                DatabaseManager.saveCollege(college);
                JOptionPane.showMessageDialog(this, "Complaint marked as resolved.");
                // Refresh the view
                if (contentPanel.getComponentCount() > 5) {
                    contentPanel.remove(5);
                }
                contentPanel.add(createViewComplaintsPanel(), "viewComplaints", 5);
                contentCardLayout.show(contentPanel, "viewComplaints");
            } else {
                JOptionPane.showMessageDialog(this, "This complaint is already resolved.", "Info", JOptionPane.INFORMATION_MESSAGE);
            }
        });

        return panel;
    }

    private JPanel createViewAllUsersPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("All Registered Users"));

        // Table data
        String[] columnNames = {"Role", "Name", "Roll Number", "Email", "Department", "Batch", "Class", "Score", "Certified"};
        Object[][] data = new Object[college.users.size()][9];
        for (int i = 0; i < college.users.size(); i++) {
            User u = college.users.get(i);
            data[i][0] = u.role.name();
            data[i][1] = u.name;
            data[i][2] = u.rollNumber;
            data[i][3] = u.email;
            data[i][4] = u.department.name();
            data[i][5] = u.batch;
            data[i][6] = u.className;
            data[i][7] = u.contributionScore;
            data[i][8] = u.hasCertification ? "Yes" : "No";
        }

        JTable table = new JTable(data, columnNames);
        table.setFillsViewportHeight(true);
        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createClassStudentsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Class Students - Year " + currentUser.year + " Section " + currentUser.section));

        // Filter students by teacher's department, year, and section
        List<User> classStudents = new ArrayList<>();
        for (User u : college.users) {
            if (u.role == UserRole.STUDENT && 
                u.department == currentUser.department &&
                u.year.equals(currentUser.year) &&
                u.section.equals(currentUser.section)) {
                classStudents.add(u);
            }
        }

        // Table data
        String[] columnNames = {"Name", "Roll Number", "Email", "Batch", "Class", "Year", "Section", "Score", "Certified"};
        Object[][] data = new Object[classStudents.size()][9];
        for (int i = 0; i < classStudents.size(); i++) {
            User u = classStudents.get(i);
            data[i][0] = u.name;
            data[i][1] = u.rollNumber;
            data[i][2] = u.email;
            data[i][3] = u.batch;
            data[i][4] = u.className;
            data[i][5] = u.year;
            data[i][6] = u.section;
            data[i][7] = u.contributionScore;
            data[i][8] = u.hasCertification ? "Yes" : "No";
        }

        JTable table = new JTable(data, columnNames);
        table.setFillsViewportHeight(true);
        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Add info label at the bottom
        JLabel infoLabel = new JLabel("Showing " + classStudents.size() + " student(s) from " + 
                                       currentUser.department.name() + " - Year " + currentUser.year + 
                                       " Section " + currentUser.section);
        infoLabel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        panel.add(infoLabel, BorderLayout.SOUTH);

        return panel;
    }

    // Custom cell renderer for the question list
    class QuestionListCellRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            if (value instanceof Question) {
                Question q = (Question) value;
                int answerCount = q.answers.size();
                String text = "<html><b>" + q.content + "</b><br><i>Asked by: " + q.askedBy.name + " | Answers: " + answerCount + "</i></html>";
                if (answerCount == 0) {
                    setForeground(Color.RED); // Highlight unanswered questions
                }
                setText(text);
            }
            return this;
        }
    }

    private JPanel createTopContributorsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Top 10 Contributors"));

        // Get top 10 students
        java.util.List<User> students = new java.util.ArrayList<>();
        for (User u : college.users) {
            if (u.role == UserRole.STUDENT) {
                students.add(u);
            }
        }
        students.sort((a, b) -> Integer.compare(b.contributionScore, a.contributionScore));
        int limit = Math.min(10, students.size());

        // Table data
        String[] columnNames = {"Rank", "Name", "Roll Number", "Score", "Certified"};
        Object[][] data = new Object[limit][5];
        for (int i = 0; i < limit; i++) {
            User u = students.get(i);
            data[i][0] = i + 1;
            data[i][1] = u.name;
            data[i][2] = u.rollNumber;
            data[i][3] = u.contributionScore;
            data[i][4] = u.hasCertification ? "🏆 Yes" : "No";
        }

        // Make table non-editable
        JTable table = new JTable(data, columnNames) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table.setFillsViewportHeight(true);
        JScrollPane scrollPane = new JScrollPane(table);

        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createMyProfilePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("My Profile"));

        // User details
        JPanel detailsPanel = new JPanel();
        detailsPanel.setLayout(new BoxLayout(detailsPanel, BoxLayout.Y_AXIS));
        detailsPanel.add(new JLabel("Name: " + currentUser.name));
        detailsPanel.add(new JLabel("Roll Number: " + currentUser.rollNumber));
        detailsPanel.add(new JLabel("Department: " + currentUser.department.name()));
        detailsPanel.add(new JLabel("Year: " + currentUser.year));
        detailsPanel.add(new JLabel("Section: " + currentUser.section));
        detailsPanel.add(new JLabel("Score: " + currentUser.contributionScore));
        panel.add(detailsPanel, BorderLayout.NORTH);

        // Show "My Questions" section only for STUDENT role, not for ADMIN or TEACHER
        if (currentUser.role == UserRole.STUDENT) {
            // List of questions asked by the user
            DefaultListModel<String> listModel = new DefaultListModel<>();
            JList<String> questionsList = new JList<>(listModel);
            JScrollPane scrollPane = new JScrollPane(questionsList);
            scrollPane.setBorder(BorderFactory.createTitledBorder("My Questions"));

            // Find all questions asked by the current user
            for (DepartmentChatSpace space : college.departmentSpaces.values()) {
                for (Question q : space.questions) {
                    if (q.askedBy.rollNumber.equals(currentUser.rollNumber)) {
                        listModel.addElement("<html><b>" + q.content + "</b> (" + q.answers.size() + " answers)</html>");
                    }
                }
            }

            panel.add(scrollPane, BorderLayout.CENTER);
        }

        // Add certificate button if user is in top 3 AND has score >= 10
        List<User> topStudents = new ArrayList<>();
        for (User u : college.users) {
            if (u.role == UserRole.STUDENT && u.contributionScore >= 10) {
                topStudents.add(u);
            }
        }
        topStudents.sort((a, b) -> Integer.compare(b.contributionScore, a.contributionScore));
        
        boolean inTop3WithMinScore = false;
        int userRank = -1;
        for (int i = 0; i < Math.min(3, topStudents.size()); i++) {
            if (topStudents.get(i).rollNumber.equals(currentUser.rollNumber)) {
                inTop3WithMinScore = true;
                userRank = i + 1;
                break;
            }
        }

        if (inTop3WithMinScore && currentUser.contributionScore >= 10) {
            JPanel certButtonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
            
            // Info label showing eligibility
            JLabel eligibilityLabel = new JLabel("🏆 Congratulations! You are Rank #" + userRank + " with " + currentUser.contributionScore + " points!");
            eligibilityLabel.setFont(new Font("Arial", Font.BOLD, 14));
            eligibilityLabel.setForeground(new Color(0, 128, 0));
            certButtonPanel.add(eligibilityLabel);
            
            String buttonText = currentUser.hasCertification ? "View Certificate" : "Generate Certificate";
            JButton certificateButton = new JButton(buttonText);
            JButton downloadButton = new JButton("Download Certificate");
            
            certificateButton.addActionListener(_ -> {
                showCertificate();
                if (!currentUser.hasCertification) {
                    currentUser.hasCertification = true;
                    DatabaseManager.saveCollege(college);
                    updateScoreLabel();
                    certificateButton.setText("View Certificate");
                }
            });
            
            downloadButton.addActionListener(_ -> {
                downloadCertificate();
            });
            
            certButtonPanel.add(certificateButton);
            certButtonPanel.add(downloadButton);
            panel.add(certButtonPanel, BorderLayout.SOUTH);
        } else if (currentUser.role == UserRole.STUDENT) {
            // Show progress message for students who don't qualify yet
            JPanel infoPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
            int pointsNeeded = Math.max(0, 10 - currentUser.contributionScore);
            String message;
            
            if (currentUser.contributionScore < 10) {
                message = "📊 You need " + pointsNeeded + " more points to be eligible for a certificate (minimum 10 points required)";
            } else {
                message = "📊 You have " + currentUser.contributionScore + " points. Keep contributing to reach Top 3!";
            }
            
            JLabel infoLabel = new JLabel(message);
            infoLabel.setFont(new Font("Arial", Font.ITALIC, 12));
            infoLabel.setForeground(Color.BLUE);
            infoPanel.add(infoLabel);
            panel.add(infoPanel, BorderLayout.SOUTH);
        }

        return panel;
    }

    private JPanel createPostCircularPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Post Circular"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.LINE_START;

        // Scope selection
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("Scope:"), gbc);
        gbc.gridx = 1;
        String[] scopes = {"Department", "Institution"};
        JComboBox<String> scopeComboBox = new JComboBox<>(scopes);
        panel.add(scopeComboBox, gbc);

        // Department selection
        gbc.gridx = 0;
        gbc.gridy = 1;
        JLabel deptLabel = new JLabel("Department:");
        panel.add(deptLabel, gbc);
        gbc.gridx = 1;
        JComboBox<DepartmentType> deptComboBox = new JComboBox<>(DepartmentType.values());
        panel.add(deptComboBox, gbc);

        // Show/hide department based on scope
        scopeComboBox.addActionListener(_ -> {
            boolean isDept = scopeComboBox.getSelectedIndex() == 0;
            deptLabel.setVisible(isDept);
            deptComboBox.setVisible(isDept);
        });

        // Title
        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(new JLabel("Title:"), gbc);
        gbc.gridx = 1;
        JTextField titleField = new JTextField(30);
        panel.add(titleField, gbc);

        // Content
        gbc.gridx = 0;
        gbc.gridy = 3;
        panel.add(new JLabel("Content:"), gbc);
        gbc.gridx = 1;
        JTextArea contentArea = new JTextArea(8, 30);
        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(contentArea);
        panel.add(scrollPane, gbc);

        // Image Upload (Optional)
        gbc.gridx = 0;
        gbc.gridy = 4;
        panel.add(new JLabel("Image (Optional):"), gbc);
        gbc.gridx = 1;
        JPanel imagePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton chooseImageButton = new JButton("Choose Image");
        JLabel imageFileLabel = new JLabel("No image selected");
        imagePanel.add(chooseImageButton);
        imagePanel.add(imageFileLabel);
        panel.add(imagePanel, gbc);

        final String[] selectedImagePath = {null};
        chooseImageButton.addActionListener(_ -> {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                "Image files", "jpg", "jpeg", "png", "gif", "bmp"));
            int result = fileChooser.showOpenDialog(panel);
            if (result == JFileChooser.APPROVE_OPTION) {
                selectedImagePath[0] = fileChooser.getSelectedFile().getAbsolutePath();
                imageFileLabel.setText(fileChooser.getSelectedFile().getName());
            }
        });

        // Post button
        gbc.gridx = 1;
        gbc.gridy = 5;
        gbc.anchor = GridBagConstraints.CENTER;
        JButton postButton = new JButton("Post Circular");
        panel.add(postButton, gbc);

        // Post action
        postButton.addActionListener(_ -> {
            String title = titleField.getText();
            String content = contentArea.getText();
            CircularScope scope = scopeComboBox.getSelectedIndex() == 0 ? CircularScope.DEPARTMENT : CircularScope.INSTITUTION;
            DepartmentType dept = scope == CircularScope.DEPARTMENT ? (DepartmentType) deptComboBox.getSelectedItem() : null;

            if (title.trim().isEmpty() || content.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Title and content cannot be empty.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String cid = java.util.UUID.randomUUID().toString();
            Circular circular = new Circular(cid, title, content, currentUser, scope, dept, selectedImagePath[0]);
            college.circulars.add(circular);
            DatabaseManager.saveCollege(college);

            JOptionPane.showMessageDialog(this, "Circular posted successfully!");
            titleField.setText("");
            contentArea.setText("");
            imageFileLabel.setText("No image selected");
            selectedImagePath[0] = null;
            contentCardLayout.show(contentPanel, "welcome");
        });

        return panel;
    }

    private JPanel createCircularsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("Circulars"));

        // Tab panel for Department and Institution circulars
        JTabbedPane tabbedPane = new JTabbedPane();

        // Department Circulars Tab
        JPanel deptPanel = createCircularListPanel(CircularScope.DEPARTMENT);
        tabbedPane.addTab("Department Circulars", deptPanel);

        // Institution Circulars Tab
        JPanel instPanel = createCircularListPanel(CircularScope.INSTITUTION);
        tabbedPane.addTab("Institution Circulars", instPanel);

        panel.add(tabbedPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createCircularListPanel(CircularScope scope) {
        JPanel panel = new JPanel(new BorderLayout(5, 5));

        // Filter circulars based on scope and user's department
        List<Circular> filteredCirculars = new ArrayList<>();
        for (Circular c : college.circulars) {
            if (c.scope == scope) {
                if (scope == CircularScope.INSTITUTION) {
                    // Institution-wide circulars - show to everyone
                    filteredCirculars.add(c);
                } else if (scope == CircularScope.DEPARTMENT) {
                    // Department circulars - only show if department matches
                    if (c.department != null && c.department == currentUser.department) {
                        filteredCirculars.add(c);
                    }
                }
            }
        }

        // Sort by date (newest first)
        filteredCirculars.sort((c1, c2) -> c2.postedAt.compareTo(c1.postedAt));

        // Create list panel
        JPanel listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));

        // Show message if no circulars
        if (filteredCirculars.isEmpty()) {
            JLabel noCircularsLabel = new JLabel(scope == CircularScope.DEPARTMENT ? 
                "No department circulars for " + currentUser.department.name() : 
                "No institution-wide circulars");
            noCircularsLabel.setFont(new Font("Arial", Font.ITALIC, 14));
            noCircularsLabel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
            listPanel.add(noCircularsLabel);
        }

        for (Circular circular : filteredCirculars) {
            JPanel circularPanel = new JPanel(new BorderLayout(10, 10));
            circularPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.GRAY, 1),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
            ));

            // Title and date
            JPanel headerPanel = new JPanel(new BorderLayout());
            JLabel titleLabel = new JLabel("<html><b>" + circular.title + "</b></html>");
            titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
            headerPanel.add(titleLabel, BorderLayout.NORTH);

            String dateStr = new java.text.SimpleDateFormat("MMM dd, yyyy HH:mm").format(circular.postedAt);
            String deptInfo = circular.scope == CircularScope.DEPARTMENT ? " - " + circular.department.name() : " - All Departments";
            JLabel dateLabel = new JLabel(dateStr + deptInfo);
            dateLabel.setFont(new Font("Arial", Font.ITALIC, 12));
            headerPanel.add(dateLabel, BorderLayout.SOUTH);

            circularPanel.add(headerPanel, BorderLayout.NORTH);

            // Content
            JTextArea contentArea = new JTextArea(circular.content);
            contentArea.setEditable(false);
            contentArea.setLineWrap(true);
            contentArea.setWrapStyleWord(true);
            contentArea.setBackground(panel.getBackground());
            circularPanel.add(contentArea, BorderLayout.CENTER);

            // Image (if exists)
            if (circular.imagePath != null && !circular.imagePath.isEmpty()) {
                try {
                    java.io.File imageFile = new java.io.File(circular.imagePath);
                    if (imageFile.exists()) {
                        ImageIcon imageIcon = new ImageIcon(circular.imagePath);
                        // Scale image to fit width (max 400px)
                        int maxWidth = 400;
                        if (imageIcon.getIconWidth() > maxWidth) {
                            Image scaledImage = imageIcon.getImage().getScaledInstance(
                                maxWidth, 
                                (imageIcon.getIconHeight() * maxWidth) / imageIcon.getIconWidth(), 
                                Image.SCALE_SMOOTH
                            );
                            imageIcon = new ImageIcon(scaledImage);
                        }
                        JLabel imageLabel = new JLabel(imageIcon);
                        imageLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
                        circularPanel.add(imageLabel, BorderLayout.SOUTH);
                    }
                } catch (Exception e) {
                    System.err.println("Could not load circular image: " + e.getMessage());
                }
            }

            listPanel.add(circularPanel);
            listPanel.add(Box.createVerticalStrut(10));
        }

        JScrollPane scrollPane = new JScrollPane(listPanel);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private void showCertificate() {
        JPanel certPanel = createCertificatePanel();
        JOptionPane.showMessageDialog(this, certPanel, "Certificate of Appreciation", JOptionPane.PLAIN_MESSAGE);
    }
    
    private void downloadCertificate() {
        try {
            // Create certificate panel
            JPanel certPanel = createCertificatePanel();
            certPanel.setSize(800, 600);
            
            // Create buffered image
            java.awt.image.BufferedImage image = new java.awt.image.BufferedImage(
                800, 600, java.awt.image.BufferedImage.TYPE_INT_RGB);
            Graphics2D g2d = image.createGraphics();
            
            // Enable anti-aliasing for better quality
            g2d.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, 
                                java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setRenderingHint(java.awt.RenderingHints.KEY_TEXT_ANTIALIASING, 
                                java.awt.RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            
            // Paint the panel onto the image
            certPanel.paint(g2d);
            g2d.dispose();
            
            // Save file dialog
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Save Certificate");
            fileChooser.setSelectedFile(new java.io.File("Certificate_" + currentUser.rollNumber + ".png"));
            fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("PNG Image", "png"));
            
            int userSelection = fileChooser.showSaveDialog(this);
            if (userSelection == JFileChooser.APPROVE_OPTION) {
                java.io.File fileToSave = fileChooser.getSelectedFile();
                // Ensure .png extension
                if (!fileToSave.getName().toLowerCase().endsWith(".png")) {
                    fileToSave = new java.io.File(fileToSave.getAbsolutePath() + ".png");
                }
                javax.imageio.ImageIO.write(image, "png", fileToSave);
                JOptionPane.showMessageDialog(this, 
                    "Certificate saved successfully to:\n" + fileToSave.getAbsolutePath(), 
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Error saving certificate: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    
    private JPanel createCertificatePanel() {
        JPanel certPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                
                // Enable anti-aliasing
                g2d.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, 
                                    java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setRenderingHint(java.awt.RenderingHints.KEY_TEXT_ANTIALIASING, 
                                    java.awt.RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                
                int width = getWidth();
                int height = getHeight();
                
                // Background gradient
                GradientPaint gradient = new GradientPaint(0, 0, new Color(255, 250, 240), 
                                                          0, height, new Color(245, 245, 220));
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, width, height);
                
                // Border
                g2d.setColor(new Color(184, 134, 11)); // Dark goldenrod
                g2d.setStroke(new BasicStroke(8));
                g2d.drawRect(20, 20, width - 40, height - 40);
                g2d.setStroke(new BasicStroke(2));
                g2d.drawRect(30, 30, width - 60, height - 60);
                
                // Title
                g2d.setColor(new Color(139, 69, 19)); // Saddle brown
                g2d.setFont(new Font("Serif", Font.BOLD, 42));
                String title = "CERTIFICATE OF APPRECIATION";
                FontMetrics fm = g2d.getFontMetrics();
                int titleWidth = fm.stringWidth(title);
                g2d.drawString(title, (width - titleWidth) / 2, 100);
                
                // Decorative line
                g2d.setColor(new Color(184, 134, 11));
                g2d.setStroke(new BasicStroke(3));
                g2d.drawLine(150, 120, width - 150, 120);
                
                // Body text
                g2d.setColor(Color.BLACK);
                g2d.setFont(new Font("Serif", Font.PLAIN, 20));
                String[] lines = {
                    "This is to certify that",
                    "",
                    currentUser.name,
                    "Roll Number: " + currentUser.rollNumber,
                    "",
                    "has been recognized as a Top Contributor",
                    "in the " + currentUser.department.name() + " Department Community",
                    "",
                    "for demonstrating exceptional problem-solving skills",
                    "and a helpful mindset in assisting fellow students.",
                    "",
                    "Contribution Score: " + currentUser.contributionScore,
                    "",
                    "Date: " + java.time.LocalDate.now().format(
                        java.time.format.DateTimeFormatter.ofPattern("MMMM dd, yyyy"))
                };
                
                int y = 170;
                for (String line : lines) {
                    if (line.equals(currentUser.name)) {
                        // Highlight student name
                        g2d.setFont(new Font("Serif", Font.BOLD, 28));
                        g2d.setColor(new Color(139, 69, 19));
                    } else if (line.isEmpty()) {
                        y += 10;
                        continue;
                    } else {
                        g2d.setFont(new Font("Serif", Font.PLAIN, 18));
                        g2d.setColor(Color.BLACK);
                    }
                    
                    fm = g2d.getFontMetrics();
                    int lineWidth = fm.stringWidth(line);
                    g2d.drawString(line, (width - lineWidth) / 2, y);
                    y += fm.getHeight() + 5;
                }
                
                // Signature line
                g2d.setColor(Color.BLACK);
                g2d.setStroke(new BasicStroke(1));
                g2d.drawLine(width / 2 - 100, height - 80, width / 2 + 100, height - 80);
                g2d.setFont(new Font("Serif", Font.ITALIC, 14));
                String signature = "Authorized Signature";
                fm = g2d.getFontMetrics();
                int sigWidth = fm.stringWidth(signature);
                g2d.drawString(signature, (width - sigWidth) / 2, height - 60);
            }
        };
        
        certPanel.setPreferredSize(new Dimension(800, 600));
        certPanel.setBackground(Color.WHITE);
        return certPanel;
    }

    public static void main(String[] args) {
        // Initialize database connection
        DatabaseManager.initializeConnection();
        
        SwingUtilities.invokeLater(() -> {
            CommunityAppGUI app = new CommunityAppGUI();
            app.setVisible(true);
        });
        
        // Add shutdown hook to close database connection properly
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            DatabaseManager.closeConnection();
        }));
    }
}