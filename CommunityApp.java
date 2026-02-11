// Core data models for the college community app

import java.util.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// Enum for user roles
enum UserRole {
    STUDENT, TEACHER, ADMIN
}

// Enum for department types
enum DepartmentType {
    CSE, ECE, EI, MECHANICAL, CIVIL, CHEMICAL, OTHER
}

// Enum for chat space types
enum ChatSpaceType {
    DEPARTMENT, BATCH, CLASS
}

// User class
class User {
    String rollNumber;
    String name;
    String email;
    UserRole role;
    DepartmentType department;
    String year; // e.g., "I", "II", "III", "IV"
    String section; // e.g., "A", "B", "C", "D", "E", "F"
    String batch; // e.g., "2021-2025"
    String className; // e.g., "CSE-A"
    int contributionScore;
    boolean hasCertification;
    LocalDateTime lastActive;

    public User(String rollNumber, String name, String email, UserRole role, DepartmentType department, String year, String section, String batch, String className) {
        this.rollNumber = rollNumber;
        this.name = name;
        this.email = email;
        this.role = role;
        this.department = department;
        this.year = year;
        this.section = section;
        this.batch = batch;
        this.className = className;
        this.contributionScore = 0;
        this.hasCertification = false;
        this.lastActive = LocalDateTime.now();
    }

    // Legacy constructor for backward compatibility
    public User(String rollNumber, String name, String email, UserRole role, DepartmentType department) {
        this(rollNumber, name, email, role, department, "I", "A", "2021-2025", department.name() + "-A");
    }

    // Constructor for backward compatibility with batch and className
    public User(String rollNumber, String name, String email, UserRole role, DepartmentType department, String batch, String className) {
        this(rollNumber, name, email, role, department, "I", "A", batch, className);
    }
}

// Question class
class Question {
    String id;
    String content;
    User askedBy;
    DepartmentType department;
    Date postedAt;
    List<Answer> answers;
    List<String> tags;
    boolean isReported;
    String imagePath;  // Optional image attachment
    Set<String> usersWhoLiked; // Track users who have liked any answer in this question (one like per question per user)

    public Question(String id, String content, User askedBy, DepartmentType department, List<String> tags) {
        this(id, content, askedBy, department, tags, null);
    }

    public Question(String id, String content, User askedBy, DepartmentType department, List<String> tags, String imagePath) {
        this.id = id;
        this.content = content;
        this.askedBy = askedBy;
        this.department = department;
        this.postedAt = new Date();
        this.answers = new ArrayList<>();
        this.tags = tags;
        this.isReported = false;
        this.imagePath = imagePath;
        this.usersWhoLiked = new HashSet<>();
    }
}

// Answer class
class Answer {
    String id;
    String content;
    User answeredBy;
    Date answeredAt;
    int likes;
    List<String> likedBy; // List of user rollNumbers who liked this

    public Answer(String id, String content, User answeredBy) {
        this.id = id;
        this.content = content;
        this.answeredBy = answeredBy;
        this.answeredAt = new Date();
        this.likes = 0;
        this.likedBy = new ArrayList<>();
    }
}

// Complaint class
class Complaint {
    String id;
    User reportedUser;
    User reportedBy;
    String reason;
    Date reportedAt;
    boolean resolved;

    public Complaint(String id, User reportedUser, User reportedBy, String reason) {
        this.id = id;
        this.reportedUser = reportedUser;
        this.reportedBy = reportedBy;
        this.reason = reason;
        this.reportedAt = new Date();
        this.resolved = false;
    }
}

// Enum for circular scope
enum CircularScope {
    DEPARTMENT, INSTITUTION
}

// Circular class
class Circular {
    String id;
    String title;
    String content;
    User postedBy;
    CircularScope scope;
    DepartmentType department; // null if scope is INSTITUTION
    Date postedAt;
    String imagePath; // Optional image attachment

    public Circular(String id, String title, String content, User postedBy, CircularScope scope, DepartmentType department, String imagePath) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.postedBy = postedBy;
        this.scope = scope;
        this.department = department;
        this.postedAt = new Date();
        this.imagePath = imagePath;
    }
}

// Generic chat space
class ChatSpace {
    String id;
    String name;
    ChatSpaceType type;
    List<Question> questions;
    List<User> members;

    public ChatSpace(String id, String name, ChatSpaceType type) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.questions = new ArrayList<>();
        this.members = new ArrayList<>();
    }
}

// Department chat space
class DepartmentChatSpace extends ChatSpace {
    DepartmentType department;

    public DepartmentChatSpace(DepartmentType department) {
        super(department.name(), department.name() + " Department", ChatSpaceType.DEPARTMENT);
        this.department = department;
    }
}

// Batch chat space
class BatchChatSpace extends ChatSpace {
    String batch;
    DepartmentType department;

    public BatchChatSpace(String batch, DepartmentType department) {
        super(batch + "-" + department.name(), batch + " " + department.name() + " Batch", ChatSpaceType.BATCH);
        this.batch = batch;
        this.department = department;
    }
}

// Class chat space
class ClassChatSpace extends ChatSpace {
    String className;

    public ClassChatSpace(String className) {
        super(className, className + " Class", ChatSpaceType.CLASS);
        this.className = className;
    }
}

// Certification class
class Certification {
    String id;
    User recipient;
    LocalDateTime issuedAt;
    int rank; // 1-10
    String certificateText;

    public Certification(String id, User recipient, int rank) {
        this.id = id;
        this.recipient = recipient;
        this.rank = rank;
        this.issuedAt = LocalDateTime.now();
        this.certificateText = generateCertificateText();
    }

    private String generateCertificateText() {
        return String.format(
            "CERTIFICATE OF EXCELLENCE\n\n" +
            "This is to certify that\n\n" +
            "%s\n" +
            "Roll Number: %s\n" +
            "Department: %s\n\n" +
            "has been recognized as a TOP %d CONTRIBUTOR\n" +
            "in the College Community Platform\n\n" +
            "for demonstrating exceptional problem-solving skills\n" +
            "and a helpful mindset in assisting fellow students.\n\n" +
            "Contribution Score: %d\n" +
            "Issued on: %s\n\n" +
            "This certificate validates the recipient's collaborative\n" +
            "spirit and technical expertise.",
            recipient.name, recipient.rollNumber, recipient.department.name(),
            rank, recipient.contributionScore,
            issuedAt.format(DateTimeFormatter.ofPattern("dd-MM-yyyy"))
        );
    }
}

// College class
class College {
    String name;
    Map<DepartmentType, DepartmentChatSpace> departmentSpaces;
    Map<String, BatchChatSpace> batchSpaces;
    Map<String, ClassChatSpace> classSpaces;
    List<User> users;
    List<Complaint> complaints;
    List<Certification> certifications;
    List<Circular> circulars;
    boolean isApproved; // Whether college is approved to use the service

    public College(String name) {
        this.name = name;
        this.departmentSpaces = new HashMap<>();
        this.batchSpaces = new HashMap<>();
        this.classSpaces = new HashMap<>();
        for (DepartmentType dept : DepartmentType.values()) {
            this.departmentSpaces.put(dept, new DepartmentChatSpace(dept));
        }
        this.users = new ArrayList<>();
        this.complaints = new ArrayList<>();
        this.certifications = new ArrayList<>();
        this.circulars = new ArrayList<>();
        this.isApproved = false;
    }

    // Method to create batch space if it doesn't exist
    public void ensureBatchSpace(String batch, DepartmentType department) {
        String key = batch + "-" + department.name();
        if (!batchSpaces.containsKey(key)) {
            batchSpaces.put(key, new BatchChatSpace(batch, department));
        }
    }

    // Method to create class space if it doesn't exist
    public void ensureClassSpace(String className) {
        if (!classSpaces.containsKey(className)) {
            classSpaces.put(className, new ClassChatSpace(className));
        }
    }

    // Method to generate certifications for top contributors
    public void generateCertifications() {
        List<User> topContributors = users.stream()
            .filter(u -> u.role == UserRole.STUDENT)
            .sorted((a, b) -> b.contributionScore - a.contributionScore)
            .limit(10)
            .collect(ArrayList::new, ArrayList::add, ArrayList::addAll);

        for (int i = 0; i < topContributors.size(); i++) {
            User user = topContributors.get(i);
            if (!user.hasCertification && user.contributionScore > 0) {
                String certId = UUID.randomUUID().toString();
                Certification cert = new Certification(certId, user, i + 1);
                certifications.add(cert);
                user.hasCertification = true;
            }
        }
    }
}

// Main app class (skeleton)
public class CommunityApp {
    private static College college;
    private static Scanner scanner = new Scanner(System.in);
    private static User currentUser = null;

    public static void main(String[] args) {
        // Load existing data or create new college
        college = DataManager.loadCollege("Demo College");
        
        // Add shutdown hook to save data
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("\nSaving data...");
            DataManager.saveCollege(college);
            System.out.println("Data saved successfully!");
        }));
        while (true) {
            System.out.println("\n--- College Community App ---");
            System.out.println("1. Register");
            System.out.println("2. Login");
            System.out.println("3. Exit");
            System.out.print("Choose an option: ");
            String choice = scanner.nextLine();
            switch (choice) {
                case "1":
                    registerUser();
                    break;
                case "2":
                    loginUser();
                    break;
                case "3":
                    System.out.println("Exiting. Goodbye!");
                    return;
                default:
                    System.out.println("Invalid choice. Try again.");
            }
        }
    }

    // Registration logic
    private static void registerUser() {
        System.out.println("\n--- Register ---");
        System.out.print("Enter your name: ");
        String name = scanner.nextLine();
        System.out.print("Enter your email: ");
        String email = scanner.nextLine();
        System.out.println("Select your role: 1. Student 2. Teacher");
        String roleInput = scanner.nextLine();
        UserRole role;
        switch (roleInput) {
            case "1": role = UserRole.STUDENT; break;
            case "2": role = UserRole.TEACHER; break;
            default: System.out.println("Invalid role. Registration cancelled."); return;
        }
        
        String roll = "";
        if (role == UserRole.STUDENT) {
            System.out.print("Enter your roll number: ");
            roll = scanner.nextLine();
        } else {
            roll = "T-" + UUID.randomUUID().toString().substring(0, 8); // Auto-generate ID for teachers
        }
        System.out.println("Select your department: 1. CSE 2. ECE 3. EI 4. MECHANICAL 5. CIVIL 6. CHEMICAL 7. OTHER");
        String deptInput = scanner.nextLine();
        DepartmentType dept;
        switch (deptInput) {
            case "1": dept = DepartmentType.CSE; break;
            case "2": dept = DepartmentType.ECE; break;
            case "3": dept = DepartmentType.EI; break;
            case "4": dept = DepartmentType.MECHANICAL; break;
            case "5": dept = DepartmentType.CIVIL; break;
            case "6": dept = DepartmentType.CHEMICAL; break;
            case "7": dept = DepartmentType.OTHER; break;
            default: System.out.println("Invalid department. Registration cancelled."); return;
        }
        
        String batch = "2021-2025"; // Default batch
        String className = dept.name() + "-A"; // Default class
        
        if (role == UserRole.STUDENT) {
            System.out.print("Enter your batch (e.g., 2021-2025): ");
            batch = scanner.nextLine();
            System.out.print("Enter your class (e.g., CSE-A): ");
            className = scanner.nextLine();
        }
        
        // Check for duplicate roll/email
        for (User u : college.users) {
            if (u.rollNumber.equals(roll) || u.email.equals(email)) {
                System.out.println("User with this roll number or email already exists.");
                return;
            }
        }
        
        User user = new User(roll, name, email, role, dept, batch, className);
        college.users.add(user);
        
        // Create batch and class spaces if they don't exist
        college.ensureBatchSpace(batch, dept);
        college.ensureClassSpace(className);
        
        // Save data immediately after registration
        DataManager.saveCollege(college);
        
        System.out.println("Registration successful! You can now login.");
    }

    // Login logic
    private static void loginUser() {
        System.out.println("\n--- Login ---");
        System.out.println("Select your role:");
        System.out.println("1. Student");
        System.out.println("2. Teacher");
        System.out.print("Choose an option: ");
        String roleChoice = scanner.nextLine();
        
        if (roleChoice.equals("1")) {
            // Student login - requires email and roll number
            System.out.print("Enter your email: ");
            String email = scanner.nextLine();
            System.out.print("Enter your roll number: ");
            String roll = scanner.nextLine();
            
            for (User u : college.users) {
                if (u.email.equals(email) && u.rollNumber.equals(roll) && u.role == UserRole.STUDENT) {
                    currentUser = u;
                    System.out.println("Login successful! Welcome, " + u.name + ".");
                    userMenu();
                    return;
                }
            }
            System.out.println("Login failed. Check your email and roll number.");
        } else if (roleChoice.equals("2")) {
            // Teacher login - requires email only
            System.out.print("Enter your email: ");
            String email = scanner.nextLine();
            
            for (User u : college.users) {
                if (u.email.equals(email) && u.role == UserRole.TEACHER) {
                    currentUser = u;
                    System.out.println("Login successful! Welcome, " + currentUser.name + ".");
                    userMenu();
                    return;
                }
            }
            System.out.println("Login failed. Check your email.");
        } else {
            System.out.println("Invalid choice. Please try again.");
        }
    }

    // User main menu after login
    private static void userMenu() {
        while (true) {
            System.out.println("\n--- Main Menu ---");
            System.out.println("Welcome, " + currentUser.name + " (" + currentUser.department.name() + ")");
            System.out.println("Contribution Score: " + currentUser.contributionScore);
            if (currentUser.hasCertification) {
                System.out.println("🏆 You have a certification!");
            }
            System.out.println();
            
            if (currentUser.role == UserRole.STUDENT) {
                System.out.println("1. Ask a Question");
                System.out.println("2. Answer Questions");
                System.out.println("3. Report Complaints");
                System.out.println("4. View Top Contributors");
            } else if (currentUser.role == UserRole.TEACHER) {
                System.out.println("1. View Complaints");
                System.out.println("2. View Top Contributors");
                System.out.println("3. View All Registered Users (Admin)");
            }
            System.out.println("0. Logout");
            System.out.print("Choose an option: ");
            String choice = scanner.nextLine();
            
            if (currentUser.role == UserRole.STUDENT) {
                switch (choice) {
                    case "1": askQuestion(); break;
                    case "2": answerQuestions(); break;
                    case "3": handleComplaints(); break;
                    case "4": showTopContributors(); break;
                    case "0": currentUser = null; System.out.println("Logged out."); return;
                    default: System.out.println("Invalid choice. Try again.");
                }
            } else if (currentUser.role == UserRole.TEACHER) {
                switch (choice) {
                    case "1": handleComplaints(); break;
                    case "2": showTopContributors(); break;
                    case "3": viewAllRegisteredUsers(); break;
                    case "0": currentUser = null; System.out.println("Logged out."); return;
                    default: System.out.println("Invalid choice. Try again.");
                }
            }
        }
    }
    

    // Ask a question in a space
    private static void askQuestion() {
        System.out.println("\n--- Ask a Question ---");
        
        // First, ask which department to post the question to
        System.out.println("Choose Department:");
        for (DepartmentType dept : DepartmentType.values()) {
            System.out.println((dept.ordinal() + 1) + ". " + dept.name());
        }
        System.out.print("Select department: ");
        String deptInput = scanner.nextLine();
        int idx;
        try {
            idx = Integer.parseInt(deptInput) - 1;
            if (idx < 0 || idx >= DepartmentType.values().length) throw new Exception();
        } catch (Exception e) {
            System.out.println("Invalid department selection.");
            return;
        }
        DepartmentType dept = DepartmentType.values()[idx];
        
        // Now ask for the question content
        System.out.print("\nEnter your question: ");
        String content = scanner.nextLine();
        System.out.print("Enter comma-separated tags (optional): ");
        String tagsLine = scanner.nextLine();
        List<String> tags = tagsLine.isEmpty() ? new ArrayList<>() : Arrays.asList(tagsLine.split(","));
        
        String qid = UUID.randomUUID().toString();
        Question q = new Question(qid, content, currentUser, dept, tags);
        college.departmentSpaces.get(dept).questions.add(q);
        
        // Save data immediately after posting question
        DataManager.saveCollege(college);
        
        System.out.println("\nQuestion posted successfully in " + dept.name() + " department!");
    }
    

    // Answer questions in a department
    private static void answerQuestions() {
        System.out.println("\n--- Answer Questions ---");
        for (DepartmentType dept : DepartmentType.values()) {
            System.out.println(dept.ordinal() + 1 + ". " + dept.name());
        }
        System.out.print("Select department to view questions: ");
        String deptInput = scanner.nextLine();
        int idx;
        try {
            idx = Integer.parseInt(deptInput) - 1;
            if (idx < 0 || idx >= DepartmentType.values().length) throw new Exception();
        } catch (Exception e) {
            System.out.println("Invalid department selection.");
            return;
        }
        DepartmentType dept = DepartmentType.values()[idx];
        DepartmentChatSpace space = college.departmentSpaces.get(dept);
        if (space.questions.isEmpty()) {
            System.out.println("No questions in this department yet.");
            return;
        }
        for (int i = 0; i < space.questions.size(); i++) {
            Question q = space.questions.get(i);
            System.out.println((i + 1) + ". " + q.content + " (by " + q.askedBy.name + ")");
        }
        System.out.print("Select question to answer: ");
        String qInput = scanner.nextLine();
        int qIdx;
        try {
            qIdx = Integer.parseInt(qInput) - 1;
            if (qIdx < 0 || qIdx >= space.questions.size()) throw new Exception();
        } catch (Exception e) {
            System.out.println("Invalid question selection.");
            return;
        }
        Question q = space.questions.get(qIdx);
        System.out.print("Enter your answer: ");
        String answerContent = scanner.nextLine();
        String aid = UUID.randomUUID().toString();
        Answer ans = new Answer(aid, answerContent, currentUser);
        q.answers.add(ans);
        currentUser.contributionScore++;
        
        // Save data immediately after posting answer
        DataManager.saveCollege(college);
        
        System.out.println("Answer posted successfully!");
    }

    // Handle complaints (view/report)
    private static void handleComplaints() {
        if (currentUser.role == UserRole.TEACHER) {
            // Teachers can only view complaints
            System.out.println("\n--- View Complaints ---");
            if (college.complaints.isEmpty()) {
                System.out.println("No complaints.");
                return;
            }
            for (int i = 0; i < college.complaints.size(); i++) {
                Complaint c = college.complaints.get(i);
                System.out.println((i + 1) + ". Against: " + c.reportedUser.name + " (" + c.reportedUser.rollNumber + ") by " + c.reportedBy.name + " | Reason: " + c.reason + " | Resolved: " + c.resolved);
            }
            System.out.print("Enter complaint number to mark as resolved (or 0 to skip): ");
            String cInput = scanner.nextLine();
            int cIdx;
            try {
                cIdx = Integer.parseInt(cInput) - 1;
                if (cIdx == -1) return;
                if (cIdx < 0 || cIdx >= college.complaints.size()) throw new Exception();
            } catch (Exception e) {
                System.out.println("Invalid complaint selection.");
                return;
            }
            college.complaints.get(cIdx).resolved = true;
            
            // Save data immediately after marking complaint as resolved
            DataManager.saveCollege(college);
            
            System.out.println("Complaint marked as resolved.");
        } else {
            // Students can only report complaints
            System.out.println("\n--- Report a User ---");
            System.out.print("Enter roll number of user to report: ");
            String roll = scanner.nextLine();
            User reported = null;
            for (User u : college.users) {
                if (u.rollNumber.equals(roll)) {
                    reported = u;
                    break;
                }
            }
            if (reported == null) {
                System.out.println("User not found.");
                return;
            }
            System.out.print("Enter reason for complaint: ");
            String reason = scanner.nextLine();
            String cid = UUID.randomUUID().toString();
            Complaint comp = new Complaint(cid, reported, currentUser, reason);
            college.complaints.add(comp);
            
            // Save data immediately after submitting complaint
            DataManager.saveCollege(college);
            
            System.out.println("Complaint submitted.");
        }
    }

    // Show top contributors (Students only)
    private static void showTopContributors() {
        System.out.println("\n--- Top Contributors ---");
        
        // Filter to only include students
        List<User> students = new ArrayList<>();
        for (User u : college.users) {
            if (u.role == UserRole.STUDENT) {
                students.add(u);
            }
        }
        
        students.sort((a, b) -> b.contributionScore - a.contributionScore);
        int limit = Math.min(10, students.size());
        
        if (students.isEmpty()) {
            System.out.println("No student contributors yet.");
            return;
        }
        
        for (int i = 0; i < limit; i++) {
            User u = students.get(i);
            String certStatus = u.hasCertification ? " 🏆" : "";
            System.out.println((i + 1) + ". " + u.name + " (" + u.rollNumber + ") - Score: " + u.contributionScore + certStatus);
        }
    }
    
    
    // View all registered users (Admin only - filtered by department)
    private static void viewAllRegisteredUsers() {
        System.out.println("\n--- Registered Users in " + currentUser.department.name() + " Department ---");
        
        // Filter users by current user's department
        List<User> deptUsers = new ArrayList<>();
        for (User user : college.users) {
            if (user.department == currentUser.department) {
                deptUsers.add(user);
            }
        }
        
        System.out.println("Total Users in Department: " + deptUsers.size());
        System.out.println();
        
        // Group by role
        Map<UserRole, List<User>> usersByRole = new HashMap<>();
        for (UserRole role : UserRole.values()) {
            usersByRole.put(role, new ArrayList<>());
        }
        
        for (User user : deptUsers) {
            usersByRole.get(user.role).add(user);
        }
        
        // Display users by role
        for (UserRole role : UserRole.values()) {
            List<User> usersInRole = usersByRole.get(role);
            if (!usersInRole.isEmpty()) {
                System.out.println("=== " + role.name() + "S (" + usersInRole.size() + ") ===");
                for (User user : usersInRole) {
                    System.out.printf("%-15s | %-25s | %-20s | %-12s | %-10s | %-10s | Score: %-3d%s%n",
                        user.rollNumber,
                        user.name,
                        user.email,
                        user.department.name(),
                        user.batch,
                        user.className,
                        user.contributionScore,
                        user.hasCertification ? " 🏆" : ""
                    );
                }
                System.out.println();
            }
        }
        
        // Summary statistics for this department only
        System.out.println("=== SUMMARY ===");
        System.out.println("Students: " + usersByRole.get(UserRole.STUDENT).size());
        System.out.println("Teachers: " + usersByRole.get(UserRole.TEACHER).size());
        
        long certifiedUsers = deptUsers.stream().filter(u -> u.hasCertification).count();
        System.out.println("Certified Users: " + certifiedUsers);
    }
}
