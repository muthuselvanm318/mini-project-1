import java.sql.*;
import java.util.*;
import java.util.Date;

/**
 * Database Manager for College Community App
 * Handles all MySQL database operations using JDBC
 */
public class DatabaseManager {
    // Database connection parameters
    private static final String DB_URL = "jdbc:mysql://localhost:3306/college_community_db";
    private static final String DB_USER = "root";  // Change this to your MySQL username
    private static final String DB_PASSWORD = "141206";  // Change this to your MySQL password
    
    // Connection pool
    private static Connection connection = null;
    
    /**
     * Initialize database connection
     */
    public static void initializeConnection() {
        try {
            // Load MySQL JDBC Driver
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            // Establish connection
            connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            System.out.println("Database connected successfully!");
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC Driver not found!");
            System.err.println("Please add mysql-connector-java to your classpath");
            e.printStackTrace();
        } catch (SQLException e) {
            System.err.println("Failed to connect to database!");
            System.err.println("Please check your database credentials and ensure MySQL is running");
            e.printStackTrace();
        }
    }
    
    /**
     * Get database connection
     */
    private static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            initializeConnection();
        }
        return connection;
    }
    
    /**
     * Close database connection
     */
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Database connection closed");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    // ==================== USER OPERATIONS ====================
    
    /**
     * Save a user to database
     */
    public static boolean saveUser(User user) {
        String sql = "INSERT INTO users (roll_number, name, email, role, department, year, section, batch, class_name, contribution_score, has_certification) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) " +
                     "ON DUPLICATE KEY UPDATE name=?, email=?, contribution_score=?, has_certification=?";
        
        try (PreparedStatement pstmt = getConnection().prepareStatement(sql)) {
            pstmt.setString(1, user.rollNumber);
            pstmt.setString(2, user.name);
            pstmt.setString(3, user.email);
            pstmt.setString(4, user.role.name());
            pstmt.setString(5, user.department.name());
            pstmt.setString(6, user.year);
            pstmt.setString(7, user.section);
            pstmt.setString(8, user.batch);
            pstmt.setString(9, user.className);
            pstmt.setInt(10, user.contributionScore);
            pstmt.setBoolean(11, user.hasCertification);
            // For ON DUPLICATE KEY UPDATE
            pstmt.setString(12, user.name);
            pstmt.setString(13, user.email);
            pstmt.setInt(14, user.contributionScore);
            pstmt.setBoolean(15, user.hasCertification);
            
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Error saving user: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Load all users from database
     */
    public static List<User> loadUsers() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users";
        
        try (Statement stmt = getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                User user = new User(
                    rs.getString("roll_number"),
                    rs.getString("name"),
                    rs.getString("email"),
                    UserRole.valueOf(rs.getString("role")),
                    DepartmentType.valueOf(rs.getString("department")),
                    rs.getString("year"),
                    rs.getString("section"),
                    rs.getString("batch"),
                    rs.getString("class_name")
                );
                user.contributionScore = rs.getInt("contribution_score");
                user.hasCertification = rs.getBoolean("has_certification");
                users.add(user);
            }
        } catch (SQLException e) {
            System.err.println("Error loading users: " + e.getMessage());
            e.printStackTrace();
        }
        
        return users;
    }
    
    /**
     * Find user by roll number
     */
    public static User findUserByRollNumber(String rollNumber) {
        String sql = "SELECT * FROM users WHERE roll_number = ?";
        
        try (PreparedStatement pstmt = getConnection().prepareStatement(sql)) {
            pstmt.setString(1, rollNumber);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                User user = new User(
                    rs.getString("roll_number"),
                    rs.getString("name"),
                    rs.getString("email"),
                    UserRole.valueOf(rs.getString("role")),
                    DepartmentType.valueOf(rs.getString("department")),
                    rs.getString("year"),
                    rs.getString("section"),
                    rs.getString("batch"),
                    rs.getString("class_name")
                );
                user.contributionScore = rs.getInt("contribution_score");
                user.hasCertification = rs.getBoolean("has_certification");
                return user;
            }
        } catch (SQLException e) {
            System.err.println("Error finding user: " + e.getMessage());
            e.printStackTrace();
        }
        
        return null;
    }
    
    // ==================== QUESTION OPERATIONS ====================
    
    /**
     * Save a question to database
     */
    public static boolean saveQuestion(Question question) {
        String sql = "INSERT INTO questions (id, content, asked_by, department, posted_at, is_reported, image_path) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?) " +
                     "ON DUPLICATE KEY UPDATE content=?, is_reported=?, image_path=?";
        
        try (PreparedStatement pstmt = getConnection().prepareStatement(sql)) {
            pstmt.setString(1, question.id);
            pstmt.setString(2, question.content);
            pstmt.setString(3, question.askedBy.rollNumber);
            pstmt.setString(4, question.department.name());
            pstmt.setTimestamp(5, new Timestamp(question.postedAt.getTime()));
            pstmt.setBoolean(6, question.isReported);
            pstmt.setString(7, question.imagePath);
            // For ON DUPLICATE KEY UPDATE
            pstmt.setString(8, question.content);
            pstmt.setBoolean(9, question.isReported);
            pstmt.setString(10, question.imagePath);
            
            pstmt.executeUpdate();
            
            // Save tags
            saveQuestionTags(question.id, question.tags);
            
            // Save users who liked
            saveQuestionLikes(question.id, question.usersWhoLiked);
            
            // Save answers
            for (Answer answer : question.answers) {
                saveAnswer(answer, question.id);
            }
            
            return true;
        } catch (SQLException e) {
            System.err.println("Error saving question: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Save question tags
     */
    private static void saveQuestionTags(String questionId, List<String> tags) throws SQLException {
        // Delete existing tags
        String deleteSql = "DELETE FROM question_tags WHERE question_id = ?";
        try (PreparedStatement pstmt = getConnection().prepareStatement(deleteSql)) {
            pstmt.setString(1, questionId);
            pstmt.executeUpdate();
        }
        
        // Insert new tags
        String insertSql = "INSERT INTO question_tags (question_id, tag) VALUES (?, ?)";
        try (PreparedStatement pstmt = getConnection().prepareStatement(insertSql)) {
            for (String tag : tags) {
                pstmt.setString(1, questionId);
                pstmt.setString(2, tag);
                pstmt.executeUpdate();
            }
        }
    }
    
    /**
     * Save question likes
     */
    private static void saveQuestionLikes(String questionId, Set<String> usersWhoLiked) throws SQLException {
        // Delete existing likes
        String deleteSql = "DELETE FROM question_likes WHERE question_id = ?";
        try (PreparedStatement pstmt = getConnection().prepareStatement(deleteSql)) {
            pstmt.setString(1, questionId);
            pstmt.executeUpdate();
        }
        
        // Insert new likes
        String insertSql = "INSERT INTO question_likes (question_id, user_roll_number) VALUES (?, ?)";
        try (PreparedStatement pstmt = getConnection().prepareStatement(insertSql)) {
            for (String userRoll : usersWhoLiked) {
                pstmt.setString(1, questionId);
                pstmt.setString(2, userRoll);
                pstmt.executeUpdate();
            }
        }
    }
    
    /**
     * Load questions for a department
     */
    public static List<Question> loadQuestions(DepartmentType department, List<User> users) {
        List<Question> questions = new ArrayList<>();
        String sql = "SELECT * FROM questions WHERE department = ? ORDER BY posted_at DESC";
        
        try (PreparedStatement pstmt = getConnection().prepareStatement(sql)) {
            pstmt.setString(1, department.name());
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                String questionId = rs.getString("id");
                String askedByRoll = rs.getString("asked_by");
                
                // Find user
                User askedBy = findUserInList(users, askedByRoll);
                if (askedBy == null) continue;
                
                // Load tags
                List<String> tags = loadQuestionTags(questionId);
                
                // Create question
                Question question = new Question(
                    questionId,
                    rs.getString("content"),
                    askedBy,
                    DepartmentType.valueOf(rs.getString("department")),
                    tags,
                    rs.getString("image_path")
                );
                question.postedAt = new Date(rs.getTimestamp("posted_at").getTime());
                question.isReported = rs.getBoolean("is_reported");
                
                // Load users who liked
                question.usersWhoLiked = loadQuestionLikes(questionId);
                
                // Load answers
                question.answers = loadAnswers(questionId, users);
                
                questions.add(question);
            }
        } catch (SQLException e) {
            System.err.println("Error loading questions: " + e.getMessage());
            e.printStackTrace();
        }
        
        return questions;
    }
    
    /**
     * Load question tags
     */
    private static List<String> loadQuestionTags(String questionId) throws SQLException {
        List<String> tags = new ArrayList<>();
        String sql = "SELECT tag FROM question_tags WHERE question_id = ?";
        
        try (PreparedStatement pstmt = getConnection().prepareStatement(sql)) {
            pstmt.setString(1, questionId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                tags.add(rs.getString("tag"));
            }
        }
        
        return tags;
    }
    
    /**
     * Load question likes
     */
    private static Set<String> loadQuestionLikes(String questionId) throws SQLException {
        Set<String> likes = new HashSet<>();
        String sql = "SELECT user_roll_number FROM question_likes WHERE question_id = ?";
        
        try (PreparedStatement pstmt = getConnection().prepareStatement(sql)) {
            pstmt.setString(1, questionId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                likes.add(rs.getString("user_roll_number"));
            }
        }
        
        return likes;
    }
    
    // ==================== ANSWER OPERATIONS ====================
    
    /**
     * Save an answer to database
     */
    private static boolean saveAnswer(Answer answer, String questionId) {
        String sql = "INSERT INTO answers (id, question_id, content, answered_by, answered_at, likes) " +
                     "VALUES (?, ?, ?, ?, ?, ?) " +
                     "ON DUPLICATE KEY UPDATE content=?, likes=?";
        
        try (PreparedStatement pstmt = getConnection().prepareStatement(sql)) {
            pstmt.setString(1, answer.id);
            pstmt.setString(2, questionId);
            pstmt.setString(3, answer.content);
            pstmt.setString(4, answer.answeredBy.rollNumber);
            pstmt.setTimestamp(5, new Timestamp(answer.answeredAt.getTime()));
            pstmt.setInt(6, answer.likes);
            // For ON DUPLICATE KEY UPDATE
            pstmt.setString(7, answer.content);
            pstmt.setInt(8, answer.likes);
            
            pstmt.executeUpdate();
            
            // Save answer likes
            saveAnswerLikes(answer.id, answer.likedBy);
            
            return true;
        } catch (SQLException e) {
            System.err.println("Error saving answer: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Save answer likes
     */
    private static void saveAnswerLikes(String answerId, List<String> likedBy) throws SQLException {
        // Delete existing likes
        String deleteSql = "DELETE FROM answer_likes WHERE answer_id = ?";
        try (PreparedStatement pstmt = getConnection().prepareStatement(deleteSql)) {
            pstmt.setString(1, answerId);
            pstmt.executeUpdate();
        }
        
        // Insert new likes
        String insertSql = "INSERT INTO answer_likes (answer_id, user_roll_number) VALUES (?, ?)";
        try (PreparedStatement pstmt = getConnection().prepareStatement(insertSql)) {
            for (String userRoll : likedBy) {
                pstmt.setString(1, answerId);
                pstmt.setString(2, userRoll);
                pstmt.executeUpdate();
            }
        }
    }
    
    /**
     * Load answers for a question
     */
    private static List<Answer> loadAnswers(String questionId, List<User> users) throws SQLException {
        List<Answer> answers = new ArrayList<>();
        String sql = "SELECT * FROM answers WHERE question_id = ? ORDER BY answered_at ASC";
        
        try (PreparedStatement pstmt = getConnection().prepareStatement(sql)) {
            pstmt.setString(1, questionId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                String answerId = rs.getString("id");
                String answeredByRoll = rs.getString("answered_by");
                
                // Find user
                User answeredBy = findUserInList(users, answeredByRoll);
                if (answeredBy == null) continue;
                
                Answer answer = new Answer(
                    answerId,
                    rs.getString("content"),
                    answeredBy
                );
                answer.answeredAt = new Date(rs.getTimestamp("answered_at").getTime());
                answer.likes = rs.getInt("likes");
                
                // Load liked by users
                answer.likedBy = loadAnswerLikes(answerId);
                
                answers.add(answer);
            }
        }
        
        return answers;
    }
    
    /**
     * Load answer likes
     */
    private static List<String> loadAnswerLikes(String answerId) throws SQLException {
        List<String> likes = new ArrayList<>();
        String sql = "SELECT user_roll_number FROM answer_likes WHERE answer_id = ?";
        
        try (PreparedStatement pstmt = getConnection().prepareStatement(sql)) {
            pstmt.setString(1, answerId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                likes.add(rs.getString("user_roll_number"));
            }
        }
        
        return likes;
    }
    
    // ==================== COMPLAINT OPERATIONS ====================
    
    /**
     * Save a complaint to database
     */
    public static boolean saveComplaint(Complaint complaint) {
        String sql = "INSERT INTO complaints (id, reported_user, reported_by, reason, reported_at, resolved) " +
                     "VALUES (?, ?, ?, ?, ?, ?) " +
                     "ON DUPLICATE KEY UPDATE resolved=?";
        
        try (PreparedStatement pstmt = getConnection().prepareStatement(sql)) {
            pstmt.setString(1, complaint.id);
            pstmt.setString(2, complaint.reportedUser.rollNumber);
            pstmt.setString(3, complaint.reportedBy.rollNumber);
            pstmt.setString(4, complaint.reason);
            pstmt.setTimestamp(5, new Timestamp(complaint.reportedAt.getTime()));
            pstmt.setBoolean(6, complaint.resolved);
            // For ON DUPLICATE KEY UPDATE
            pstmt.setBoolean(7, complaint.resolved);
            
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Error saving complaint: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Load all complaints
     */
    public static List<Complaint> loadComplaints(List<User> users) {
        List<Complaint> complaints = new ArrayList<>();
        String sql = "SELECT * FROM complaints ORDER BY reported_at DESC";
        
        try (Statement stmt = getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                String reportedUserRoll = rs.getString("reported_user");
                String reportedByRoll = rs.getString("reported_by");
                
                User reportedUser = findUserInList(users, reportedUserRoll);
                User reportedBy = findUserInList(users, reportedByRoll);
                
                if (reportedUser == null || reportedBy == null) continue;
                
                Complaint complaint = new Complaint(
                    rs.getString("id"),
                    reportedUser,
                    reportedBy,
                    rs.getString("reason")
                );
                complaint.reportedAt = new Date(rs.getTimestamp("reported_at").getTime());
                complaint.resolved = rs.getBoolean("resolved");
                
                complaints.add(complaint);
            }
        } catch (SQLException e) {
            System.err.println("Error loading complaints: " + e.getMessage());
            e.printStackTrace();
        }
        
        return complaints;
    }
    
    // ==================== CERTIFICATION OPERATIONS ====================
    
    /**
     * Save a certification to database
     */
    public static boolean saveCertification(Certification certification) {
        String sql = "INSERT INTO certifications (id, recipient_roll_number, rank, issued_at, certificate_text) " +
                     "VALUES (?, ?, ?, ?, ?) " +
                     "ON DUPLICATE KEY UPDATE certificate_text=?";
        
        try (PreparedStatement pstmt = getConnection().prepareStatement(sql)) {
            pstmt.setString(1, certification.id);
            pstmt.setString(2, certification.recipient.rollNumber);
            pstmt.setInt(3, certification.rank);
            pstmt.setTimestamp(4, Timestamp.valueOf(certification.issuedAt));
            pstmt.setString(5, certification.certificateText);
            // For ON DUPLICATE KEY UPDATE
            pstmt.setString(6, certification.certificateText);
            
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Error saving certification: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Load all certifications
     */
    public static List<Certification> loadCertifications(List<User> users) {
        List<Certification> certifications = new ArrayList<>();
        String sql = "SELECT * FROM certifications ORDER BY issued_at DESC";
        
        try (Statement stmt = getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                String recipientRoll = rs.getString("recipient_roll_number");
                User recipient = findUserInList(users, recipientRoll);
                
                if (recipient == null) continue;
                
                Certification cert = new Certification(
                    rs.getString("id"),
                    recipient,
                    rs.getInt("rank")
                );
                cert.issuedAt = rs.getTimestamp("issued_at").toLocalDateTime();
                cert.certificateText = rs.getString("certificate_text");
                
                certifications.add(cert);
            }
        } catch (SQLException e) {
            System.err.println("Error loading certifications: " + e.getMessage());
            e.printStackTrace();
        }
        
        return certifications;
    }
    
    // ==================== CIRCULAR OPERATIONS ====================
    
    /**
     * Save a circular to database
     */
    public static boolean saveCircular(Circular circular) {
        String sql = "INSERT INTO circulars (id, title, content, posted_by, scope, department, posted_at, image_path) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?) " +
                     "ON DUPLICATE KEY UPDATE title=?, content=?, image_path=?";
        
        try (PreparedStatement pstmt = getConnection().prepareStatement(sql)) {
            pstmt.setString(1, circular.id);
            pstmt.setString(2, circular.title);
            pstmt.setString(3, circular.content);
            pstmt.setString(4, circular.postedBy.rollNumber);
            pstmt.setString(5, circular.scope.name());
            pstmt.setString(6, circular.department != null ? circular.department.name() : null);
            pstmt.setTimestamp(7, new Timestamp(circular.postedAt.getTime()));
            pstmt.setString(8, circular.imagePath);
            // For ON DUPLICATE KEY UPDATE
            pstmt.setString(9, circular.title);
            pstmt.setString(10, circular.content);
            pstmt.setString(11, circular.imagePath);
            
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Error saving circular: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Load all circulars
     */
    public static List<Circular> loadCirculars(List<User> users) {
        List<Circular> circulars = new ArrayList<>();
        String sql = "SELECT * FROM circulars ORDER BY posted_at DESC";
        
        try (Statement stmt = getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                String postedByRoll = rs.getString("posted_by");
                User postedBy = findUserInList(users, postedByRoll);
                
                if (postedBy == null) continue;
                
                String deptStr = rs.getString("department");
                DepartmentType dept = deptStr != null ? DepartmentType.valueOf(deptStr) : null;
                
                Circular circular = new Circular(
                    rs.getString("id"),
                    rs.getString("title"),
                    rs.getString("content"),
                    postedBy,
                    CircularScope.valueOf(rs.getString("scope")),
                    dept,
                    rs.getString("image_path")
                );
                circular.postedAt = new Date(rs.getTimestamp("posted_at").getTime());
                
                circulars.add(circular);
            }
        } catch (SQLException e) {
            System.err.println("Error loading circulars: " + e.getMessage());
            e.printStackTrace();
        }
        
        return circulars;
    }
    
    // ==================== COLLEGE OPERATIONS ====================
    
    /**
     * Save entire college data
     */
    public static void saveCollege(College college) {
        try {
            // Save all users
            for (User user : college.users) {
                saveUser(user);
            }
            
            // Save all questions from all departments
            for (DepartmentChatSpace space : college.departmentSpaces.values()) {
                for (Question question : space.questions) {
                    saveQuestion(question);
                }
            }
            
            // Save all complaints
            for (Complaint complaint : college.complaints) {
                saveComplaint(complaint);
            }
            
            // Save all certifications
            for (Certification cert : college.certifications) {
                saveCertification(cert);
            }
            
            // Save all circulars
            for (Circular circular : college.circulars) {
                saveCircular(circular);
            }
            
            System.out.println("College data saved successfully!");
        } catch (Exception e) {
            System.err.println("Error saving college data: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Load entire college data
     */
    public static College loadCollege(String collegeName) {
        College college = new College(collegeName);
        
        try {
            // Load users first
            college.users = loadUsers();
            
            // Load questions for each department
            for (DepartmentType dept : DepartmentType.values()) {
                List<Question> questions = loadQuestions(dept, college.users);
                DepartmentChatSpace space = college.departmentSpaces.get(dept);
                if (space != null) {
                    space.questions.addAll(questions);
                }
            }
            
            // Load complaints
            college.complaints = loadComplaints(college.users);
            
            // Load certifications
            college.certifications = loadCertifications(college.users);
            
            // Load circulars
            college.circulars = loadCirculars(college.users);
            
            System.out.println("College data loaded successfully!");
        } catch (Exception e) {
            System.err.println("Error loading college data: " + e.getMessage());
            e.printStackTrace();
        }
        
        return college;
    }
    
    // ==================== HELPER METHODS ====================
    
    /**
     * Find user in list by roll number
     */
    private static User findUserInList(List<User> users, String rollNumber) {
        for (User user : users) {
            if (user.rollNumber.equals(rollNumber)) {
                return user;
            }
        }
        return null;
    }
}
