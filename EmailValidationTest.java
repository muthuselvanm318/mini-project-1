import java.util.regex.Pattern;
import java.util.regex.Matcher;

/**
 * Test class to demonstrate email validation functionality
 */
public class EmailValidationTest {
    
    // Email validation pattern
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );
    
    /**
     * Validates email format
     * @param email The email address to validate
     * @return true if email is valid, false otherwise
     */
    private static boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        Matcher matcher = EMAIL_PATTERN.matcher(email.trim());
        return matcher.matches();
    }
    
    public static void main(String[] args) {
        System.out.println("Email Validation Test Results:");
        System.out.println("================================");
        
        // Valid emails
        testEmail("user@example.com", true);
        testEmail("john.doe@university.edu", true);
        testEmail("student123@college.ac.in", true);
        testEmail("teacher_name@school.org", true);
        testEmail("admin+test@domain.co.uk", true);
        
        // Invalid emails
        testEmail("", false);
        testEmail("invalid", false);
        testEmail("@example.com", false);
        testEmail("user@", false);
        testEmail("user@domain", false);
        testEmail("user @example.com", false);
        testEmail("user@exam ple.com", false);
        testEmail("user@@example.com", false);
        testEmail("user@.com", false);
        
        System.out.println("\nAll tests completed!");
    }
    
    private static void testEmail(String email, boolean expectedValid) {
        boolean result = isValidEmail(email);
        String status = (result == expectedValid) ? "✓ PASS" : "✗ FAIL";
        String displayEmail = email.isEmpty() ? "(empty string)" : email;
        System.out.printf("%s - Email: %-30s Expected: %-8s Got: %-8s%n", 
            status, displayEmail, expectedValid, result);
    }
}
