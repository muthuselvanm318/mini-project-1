import java.util.*;

/**
 * Sample data setup for testing the College Community Platform
 * Run this once to populate the system with test users and questions
 */
public class setup_sample_data {
    public static void main(String[] args) {
        College college = new College("Demo College");
        
        // Create sample users
        User student1 = new User("CS001", "Alice Johnson", "alice@college.edu", UserRole.STUDENT, DepartmentType.CSE, "2021-2025", "CSE-A");
        User student2 = new User("EC001", "Bob Smith", "bob@college.edu", UserRole.STUDENT, DepartmentType.ECE, "2021-2025", "ECE-A");
        User student3 = new User("EI001", "Carol Davis", "carol@college.edu", UserRole.STUDENT, DepartmentType.EI, "2021-2025", "EI-A");
        User student4 = new User("PH001", "David Wilson", "david@college.edu", UserRole.STUDENT, DepartmentType.OTHER, "2022-2026", "PHY-B");
        User teacher1 = new User("T001", "Dr. Sarah Brown", "sarah@college.edu", UserRole.TEACHER, DepartmentType.CSE, "Faculty", "CSE-Faculty");
        
        // Add some contribution scores
        student1.contributionScore = 15;
        student2.contributionScore = 12;
        student3.contributionScore = 8;
        student4.contributionScore = 5;
        
        college.users.add(student1);
        college.users.add(student2);
        college.users.add(student3);
        college.users.add(student4);
        college.users.add(teacher1);
        
        // Create sample questions
        Question q1 = new Question("q1", "How do I connect an ultrasonic sensor to Arduino Uno? I need help with the wiring diagram.", 
                                  student4, DepartmentType.ECE, Arrays.asList("arduino", "sensors", "wiring"));
        
        Question q2 = new Question("q2", "Can someone help me with Java inheritance concepts? I'm confused about method overriding.", 
                                  student2, DepartmentType.CSE, Arrays.asList("java", "oop", "inheritance"));
        
        Question q3 = new Question("q3", "What's the best way to implement PID control for a motor control system?", 
                                  student1, DepartmentType.EI, Arrays.asList("control", "pid", "motors"));
        
        // Add answers
        Answer a1 = new Answer("a1", "Connect VCC to 5V, GND to GND, Trig to pin 9, Echo to pin 10. Here's a simple code example: digitalWrite(trigPin, HIGH); delayMicroseconds(10); digitalWrite(trigPin, LOW);", student2);
        Answer a2 = new Answer("a2", "Method overriding allows a subclass to provide a specific implementation of a method. Use @Override annotation and ensure same method signature.", student1);
        
        q1.answers.add(a1);
        q2.answers.add(a2);
        
        // Update contribution scores for answers
        student2.contributionScore++;
        student1.contributionScore++;
        
        // Add questions to appropriate spaces
        college.departmentSpaces.get(DepartmentType.ECE).questions.add(q1);
        college.departmentSpaces.get(DepartmentType.CSE).questions.add(q2);
        college.departmentSpaces.get(DepartmentType.EI).questions.add(q3);
        
        // Generate certifications
        college.generateCertifications();
        
        // Save the sample data
        DataManager.saveCollege(college);
        
        System.out.println("Sample data created successfully!");
        System.out.println("Created users:");
        for (User u : college.users) {
            System.out.println("- " + u.name + " (" + u.rollNumber + ") - " + u.role + " - " + u.department);
        }
        System.out.println("\nCreated " + (q1.answers.size() + q2.answers.size() + q3.answers.size()) + " questions with answers");
        System.out.println("Generated " + college.certifications.size() + " certificates");
        System.out.println("\nYou can now run the application and login with any of the above users!");
        System.out.println("Example login: Email: alice@college.edu, Roll: CS001");
    }
}
