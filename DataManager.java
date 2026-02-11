import java.io.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Data persistence manager for the College Community App
 * Handles saving and loading of college data to/from files
 */
public class DataManager {
    private static final String DATA_DIR = "college_data";
    private static final String USERS_FILE = DATA_DIR + "/users.txt";
    private static final String QUESTIONS_FILE = DATA_DIR + "/questions.txt";
    private static final String COMPLAINTS_FILE = DATA_DIR + "/complaints.txt";
    private static final String CERTIFICATIONS_FILE = DATA_DIR + "/certifications.txt";
    private static final String CIRCULARS_FILE = DATA_DIR + "/circulars.txt";
    
    public static void initializeDataDirectory() {
        File dir = new File(DATA_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }
    
    public static void saveCollege(College college) {
        initializeDataDirectory();
        saveUsers(college.users);
        saveQuestions(college);
        saveComplaints(college.complaints);
        saveCertifications(college.certifications);
        saveCirculars(college.circulars);
    }
    
    public static College loadCollege(String collegeName) {
        initializeDataDirectory();
        College college = new College(collegeName);
        
        loadUsers(college);
        loadQuestions(college);
        loadComplaints(college);
        loadCertifications(college);
        loadCirculars(college);
        
        return college;
    }
    
    private static void saveUsers(List<User> users) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(USERS_FILE))) {
            for (User user : users) {
                writer.println(String.join("|", 
                    user.rollNumber,
                    user.name,
                    user.email,
                    user.role.name(),
                    user.department.name(),
                    user.year != null ? user.year : "II",
                    user.section != null ? user.section : "D",
                    user.batch,
                    user.className,
                    String.valueOf(user.contributionScore),
                    String.valueOf(user.hasCertification),
                    user.lastActive.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
                ));
            }
        } catch (IOException e) {
            System.err.println("Error saving users: " + e.getMessage());
        }
    }
    
    private static void loadUsers(College college) {
        File file = new File(USERS_FILE);
        if (!file.exists()) return;
        
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                User user = null;
                
                // Check if this is new format (with year and section) or old format
                if (parts.length >= 11) {
                    // New format with year and section
                    user = new User(
                        parts[0], // rollNumber
                        parts[1], // name
                        parts[2], // email
                        UserRole.valueOf(parts[3]), // role
                        DepartmentType.valueOf(parts[4]), // department
                        parts[5], // year
                        parts[6], // section
                        parts[7], // batch
                        parts[8]  // className
                    );
                    user.contributionScore = Integer.parseInt(parts[9]);
                    user.hasCertification = Boolean.parseBoolean(parts[10]);
                    user.lastActive = LocalDateTime.parse(parts[11]);
                } else if (parts.length >= 9) {
                    // Old format without year and section - default to Year II Section D
                    user = new User(
                        parts[0], // rollNumber
                        parts[1], // name
                        parts[2], // email
                        UserRole.valueOf(parts[3]), // role
                        DepartmentType.valueOf(parts[4]), // department
                        "II",     // year - default
                        "D",      // section - default
                        parts[5], // batch
                        parts[6]  // className
                    );
                    user.contributionScore = Integer.parseInt(parts[7]);
                    user.hasCertification = Boolean.parseBoolean(parts[8]);
                    user.lastActive = LocalDateTime.parse(parts[9]);
                }
                
                if (user != null) {
                    college.users.add(user);
                    college.ensureBatchSpace(user.batch, user.department);
                    college.ensureClassSpace(user.className);
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading users: " + e.getMessage());
        }
    }
    
    private static void saveQuestions(College college) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(QUESTIONS_FILE))) {
            // Save department questions
            for (Map.Entry<DepartmentType, DepartmentChatSpace> entry : college.departmentSpaces.entrySet()) {
                for (Question q : entry.getValue().questions) {
                    writer.println("DEPT|" + entry.getKey().name() + "|" + questionToString(q));
                }
            }
            
            // Save batch questions
            for (Map.Entry<String, BatchChatSpace> entry : college.batchSpaces.entrySet()) {
                for (Question q : entry.getValue().questions) {
                    writer.println("BATCH|" + entry.getKey() + "|" + questionToString(q));
                }
            }
            
            // Save class questions
            for (Map.Entry<String, ClassChatSpace> entry : college.classSpaces.entrySet()) {
                for (Question q : entry.getValue().questions) {
                    writer.println("CLASS|" + entry.getKey() + "|" + questionToString(q));
                }
            }
        } catch (IOException e) {
            System.err.println("Error saving questions: " + e.getMessage());
        }
    }
    
    private static String questionToString(Question q) {
        StringBuilder sb = new StringBuilder();
        sb.append(q.id).append("|");
        sb.append(q.content.replace("|", "&#124;")).append("|");
        sb.append(q.askedBy.rollNumber).append("|");
        sb.append(q.department.name()).append("|");
        sb.append(q.postedAt.getTime()).append("|");
        sb.append(String.join(",", q.tags)).append("|");
        sb.append(q.isReported).append("|");
        
        // Add users who liked (for one-like-per-question restriction)
        sb.append(String.join(",", q.usersWhoLiked)).append("|");
        
        // Add image path (if exists)
        sb.append(q.imagePath != null ? q.imagePath.replace("|", "&#124;") : "");
        
        // Add answers
        for (Answer ans : q.answers) {
            sb.append("|ANS:").append(ans.id).append(":").append(ans.content.replace("|", "&#124;"))
              .append(":").append(ans.answeredBy.rollNumber).append(":").append(ans.answeredAt.getTime());
        }
        
        return sb.toString();
    }
    
    private static void loadQuestions(College college) {
        File file = new File(QUESTIONS_FILE);
        if (!file.exists()) return;
        
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length >= 8) {
                    String spaceType = parts[0];
                    String spaceKey = parts[1];
                    
                    Question q = stringToQuestion(parts, college);
                    if (q != null) {
                        switch (spaceType) {
                            case "DEPT":
                                DepartmentType dept = DepartmentType.valueOf(spaceKey);
                                college.departmentSpaces.get(dept).questions.add(q);
                                break;
                            case "BATCH":
                                if (college.batchSpaces.containsKey(spaceKey)) {
                                    college.batchSpaces.get(spaceKey).questions.add(q);
                                }
                                break;
                            case "CLASS":
                                if (college.classSpaces.containsKey(spaceKey)) {
                                    college.classSpaces.get(spaceKey).questions.add(q);
                                }
                                break;
                        }
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading questions: " + e.getMessage());
        }
    }
    
    private static Question stringToQuestion(String[] parts, College college) {
        try {
            String id = parts[2];
            String content = parts[3].replace("&#124;", "|");
            String askerRoll = parts[4];
            DepartmentType dept = DepartmentType.valueOf(parts[5]);
            long postedTime = Long.parseLong(parts[6]);
            String[] tagArray = parts[7].split(",");
            List<String> tags = tagArray.length == 1 && tagArray[0].isEmpty() ? 
                new ArrayList<>() : Arrays.asList(tagArray);
            boolean isReported = Boolean.parseBoolean(parts[8]);
            
            // Load users who liked (if present, for backward compatibility)
            Set<String> usersWhoLiked = new HashSet<>();
            if (parts.length > 9 && !parts[9].isEmpty() && !parts[9].startsWith("ANS:")) {
                String[] likedUsers = parts[9].split(",");
                for (String user : likedUsers) {
                    if (!user.isEmpty()) {
                        usersWhoLiked.add(user);
                    }
                }
            }
            
            // Load image path (if present, for backward compatibility)
            String imagePath = null;
            if (parts.length > 10 && !parts[10].isEmpty() && !parts[10].startsWith("ANS:")) {
                imagePath = parts[10].replace("&#124;", "|");
            }
            
            // Find the user who asked the question
            User asker = null;
            for (User u : college.users) {
                if (u.rollNumber.equals(askerRoll)) {
                    asker = u;
                    break;
                }
            }
            
            if (asker == null) return null;
            
            Question q = new Question(id, content, asker, dept, tags, imagePath);
            q.postedAt = new Date(postedTime);
            q.isReported = isReported;
            q.usersWhoLiked = usersWhoLiked;
            
            // Load answers - start from index 11 if both usersWhoLiked and imagePath present, else check
            int startIndex = 11;
            if (parts.length > 9 && parts[9].startsWith("ANS:")) startIndex = 9;
            else if (parts.length > 10 && parts[10].startsWith("ANS:")) startIndex = 10;
            for (int i = startIndex; i < parts.length; i++) {
                if (parts[i].startsWith("ANS:")) {
                    String[] answerParts = parts[i].substring(4).split(":");
                    if (answerParts.length >= 4) {
                        String ansId = answerParts[0];
                        String ansContent = answerParts[1].replace("&#124;", "|");
                        String answererRoll = answerParts[2];
                        long ansTime = Long.parseLong(answerParts[3]);
                        
                        User answerer = null;
                        for (User u : college.users) {
                            if (u.rollNumber.equals(answererRoll)) {
                                answerer = u;
                                break;
                            }
                        }
                        
                        if (answerer != null) {
                            Answer ans = new Answer(ansId, ansContent, answerer);
                            ans.answeredAt = new Date(ansTime);
                            q.answers.add(ans);
                        }
                    }
                }
            }
            
            return q;
        } catch (Exception e) {
            System.err.println("Error parsing question: " + e.getMessage());
            return null;
        }
    }
    
    private static void saveComplaints(List<Complaint> complaints) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(COMPLAINTS_FILE))) {
            for (Complaint c : complaints) {
                writer.println(String.join("|",
                    c.id,
                    c.reportedUser.rollNumber,
                    c.reportedBy.rollNumber,
                    c.reason.replace("|", "&#124;"),
                    String.valueOf(c.reportedAt.getTime()),
                    String.valueOf(c.resolved)
                ));
            }
        } catch (IOException e) {
            System.err.println("Error saving complaints: " + e.getMessage());
        }
    }
    
    private static void loadComplaints(College college) {
        File file = new File(COMPLAINTS_FILE);
        if (!file.exists()) return;
        
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length >= 6) {
                    String id = parts[0];
                    String reportedRoll = parts[1];
                    String reporterRoll = parts[2];
                    String reason = parts[3].replace("&#124;", "|");
                    long reportTime = Long.parseLong(parts[4]);
                    boolean resolved = Boolean.parseBoolean(parts[5]);
                    
                    User reportedUser = null, reporter = null;
                    for (User u : college.users) {
                        if (u.rollNumber.equals(reportedRoll)) reportedUser = u;
                        if (u.rollNumber.equals(reporterRoll)) reporter = u;
                    }
                    
                    if (reportedUser != null && reporter != null) {
                        Complaint c = new Complaint(id, reportedUser, reporter, reason);
                        c.reportedAt = new Date(reportTime);
                        c.resolved = resolved;
                        college.complaints.add(c);
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading complaints: " + e.getMessage());
        }
    }
    
    private static void saveCertifications(List<Certification> certifications) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(CERTIFICATIONS_FILE))) {
            for (Certification cert : certifications) {
                writer.println(String.join("|",
                    cert.id,
                    cert.recipient.rollNumber,
                    cert.issuedAt.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                    String.valueOf(cert.rank),
                    cert.certificateText.replace("|", "&#124;")
                ));
            }
        } catch (IOException e) {
            System.err.println("Error saving certifications: " + e.getMessage());
        }
    }
    
    private static void loadCertifications(College college) {
        File file = new File(CERTIFICATIONS_FILE);
        if (!file.exists()) return;
        
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length >= 5) {
                    String id = parts[0];
                    String recipientRoll = parts[1];
                    LocalDateTime issuedAt = LocalDateTime.parse(parts[2]);
                    int rank = Integer.parseInt(parts[3]);
                    String certText = parts[4].replace("&#124;", "|");
                    
                    User recipient = null;
                    for (User u : college.users) {
                        if (u.rollNumber.equals(recipientRoll)) {
                            recipient = u;
                            break;
                        }
                    }
                    
                    if (recipient != null) {
                        Certification cert = new Certification(id, recipient, rank);
                        cert.issuedAt = issuedAt;
                        cert.certificateText = certText;
                        college.certifications.add(cert);
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading certifications: " + e.getMessage());
        }
    }
    
    private static void saveCirculars(List<Circular> circulars) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(CIRCULARS_FILE))) {
            for (Circular c : circulars) {
                writer.println(String.join("|",
                    c.id,
                    c.title.replace("|", "&#124;"),
                    c.content.replace("|", "&#124;"),
                    c.postedBy.rollNumber,
                    c.scope.name(),
                    c.department != null ? c.department.name() : "NULL",
                    String.valueOf(c.postedAt.getTime()),
                    c.imagePath != null ? c.imagePath.replace("|", "&#124;") : ""
                ));
            }
        } catch (IOException e) {
            System.err.println("Error saving circulars: " + e.getMessage());
        }
    }
    
    private static void loadCirculars(College college) {
        File file = new File(CIRCULARS_FILE);
        if (!file.exists()) return;
        
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length >= 7) {
                    String id = parts[0];
                    String title = parts[1].replace("&#124;", "|");
                    String content = parts[2].replace("&#124;", "|");
                    String posterRoll = parts[3];
                    CircularScope scope = CircularScope.valueOf(parts[4]);
                    DepartmentType dept = parts[5].equals("NULL") ? null : DepartmentType.valueOf(parts[5]);
                    long postedTime = Long.parseLong(parts[6]);
                    String imagePath = parts.length > 7 && !parts[7].isEmpty() ? parts[7].replace("&#124;", "|") : null;
                    
                    User poster = null;
                    for (User u : college.users) {
                        if (u.rollNumber.equals(posterRoll)) {
                            poster = u;
                            break;
                        }
                    }
                    
                    if (poster != null) {
                        Circular circular = new Circular(id, title, content, poster, scope, dept, imagePath);
                        circular.postedAt = new Date(postedTime);
                        college.circulars.add(circular);
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading circulars: " + e.getMessage());
        }
    }
}
