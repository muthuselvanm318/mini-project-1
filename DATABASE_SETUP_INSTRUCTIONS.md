# MySQL Database Setup Instructions for College Community App

## Prerequisites

### 1. Install MySQL Server
- **Download:** [MySQL Community Server](https://dev.mysql.com/downloads/mysql/)
- **Version:** MySQL 8.0 or higher recommended
- **Installation Steps:**
  1. Download the MySQL installer for Windows
  2. Run the installer
  3. Choose "Developer Default" or "Server only" setup type
  4. Set a root password (remember this!)
  5. Complete the installation

### 2. Install MySQL JDBC Driver
You need the MySQL Connector/J (JDBC Driver) to connect Java to MySQL.

#### Option A: Download JAR file manually
1. Download from: [MySQL Connector/J](https://dev.mysql.com/downloads/connector/j/)
2. Select "Platform Independent" version
3. Download the ZIP archive
4. Extract the ZIP file
5. Find `mysql-connector-java-X.X.XX.jar` (or `mysql-connector-j-X.X.XX.jar` for newer versions)

#### Option B: Maven (if using Maven)
Add to your `pom.xml`:
```xml
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <version>8.2.0</version>
</dependency>
```

## Database Setup Steps

### Step 1: Start MySQL Server
1. Open **MySQL Command Line Client** or **MySQL Workbench**
2. Enter your root password when prompted

### Step 2: Create Database and Tables
1. Open the `database_schema.sql` file in MySQL Workbench or command line
2. Execute the entire script

**Using MySQL Command Line:**
```bash
mysql -u root -p < database_schema.sql
```

**Using MySQL Workbench:**
1. Open MySQL Workbench
2. Connect to your local MySQL server
3. File → Open SQL Script → Select `database_schema.sql`
4. Click the lightning bolt icon to execute

### Step 3: Verify Database Creation
```sql
USE college_community_db;
SHOW TABLES;
```

You should see these tables:
- users
- questions
- question_tags
- question_likes
- answers
- answer_likes
- complaints
- certifications
- circulars

## Configure Database Connection

### Step 1: Update DatabaseManager.java
Open `DatabaseManager.java` and update these lines (around line 11-13):

```java
private static final String DB_URL = "jdbc:mysql://localhost:3306/college_community_db";
private static final String DB_USER = "root";  // Change to your MySQL username
private static final String DB_PASSWORD = "your_password_here";  // Change to your MySQL password
```

**Important:** Replace `your_password_here` with your actual MySQL root password!

### Step 2: Add MySQL JDBC Driver to Classpath

#### If using IDE (Eclipse/IntelliJ):

**Eclipse:**
1. Right-click on your project → Properties
2. Java Build Path → Libraries tab
3. Click "Add External JARs"
4. Browse to `mysql-connector-java-X.X.XX.jar`
5. Click OK

**IntelliJ IDEA:**
1. File → Project Structure → Libraries
2. Click "+" → Java
3. Browse to `mysql-connector-java-X.X.XX.jar`
4. Click OK

#### If using Command Line:
```bash
javac -cp ".;mysql-connector-java-8.2.0.jar" *.java
java -cp ".;mysql-connector-java-8.2.0.jar" CommunityAppGUI
```

**Note:** On Linux/Mac, use `:` instead of `;`:
```bash
javac -cp ".:mysql-connector-java-8.2.0.jar" *.java
java -cp ".:mysql-connector-java-8.2.0.jar" CommunityAppGUI
```

## Update Your Application Code

### Replace DataManager with DatabaseManager

In `CommunityAppGUI.java`, replace all occurrences of:
- `DataManager.saveCollege(college)` → `DatabaseManager.saveCollege(college)`
- `DataManager.loadCollege("My College")` → `DatabaseManager.loadCollege("My College")`

### Update Main Method

In `CommunityAppGUI.java`, update the main method:

```java
public static void main(String[] args) {
    // Initialize database connection
    DatabaseManager.initializeConnection();
    
    SwingUtilities.invokeLater(() -> {
        CommunityAppGUI app = new CommunityAppGUI();
        app.setVisible(true);
    });
    
    // Add shutdown hook to close database connection
    Runtime.getRuntime().addShutdownHook(new Thread(() -> {
        DatabaseManager.closeConnection();
    }));
}
```

## Testing the Connection

### Step 1: Create a Test Program
Create a file `TestDatabaseConnection.java`:

```java
public class TestDatabaseConnection {
    public static void main(String[] args) {
        System.out.println("Testing database connection...");
        DatabaseManager.initializeConnection();
        
        // Try to load college data
        College college = DatabaseManager.loadCollege("Test College");
        System.out.println("College loaded: " + college.name);
        System.out.println("Users count: " + college.users.size());
        
        DatabaseManager.closeConnection();
        System.out.println("Test completed successfully!");
    }
}
```

### Step 2: Run the Test
```bash
javac -cp ".;mysql-connector-java-8.2.0.jar" TestDatabaseConnection.java
java -cp ".;mysql-connector-java-8.2.0.jar" TestDatabaseConnection
```

Expected output:
```
Testing database connection...
Database connected successfully!
College loaded: Test College
Users count: 0
Database connection closed
Test completed successfully!
```

## Common Issues and Solutions

### Issue 1: "ClassNotFoundException: com.mysql.cj.jdbc.Driver"
**Solution:** MySQL JDBC driver is not in classpath
- Make sure you added the JAR file to your project's classpath
- Verify the JAR file path is correct

### Issue 2: "Access denied for user 'root'@'localhost'"
**Solution:** Wrong username or password
- Check your MySQL username and password in `DatabaseManager.java`
- Try connecting with MySQL Workbench using the same credentials

### Issue 3: "Unknown database 'college_community_db'"
**Solution:** Database not created
- Run the `database_schema.sql` script
- Verify with: `SHOW DATABASES;` in MySQL

### Issue 4: "Communications link failure"
**Solution:** MySQL server not running
- Start MySQL service:
  - Windows: Services → MySQL → Start
  - Or use MySQL Workbench to start the server

### Issue 5: "Public Key Retrieval is not allowed"
**Solution:** Add parameter to connection URL
```java
private static final String DB_URL = "jdbc:mysql://localhost:3306/college_community_db?allowPublicKeyRetrieval=true&useSSL=false";
```

## Migration from File-Based Storage

If you have existing data in `college_data/` folder:

### Option 1: Manual Migration
1. Run the old application once to see existing users
2. Register them again in the new database version

### Option 2: Keep Both Systems (Hybrid)
You can keep `DataManager.java` and use it alongside `DatabaseManager.java` temporarily.

## Database Backup

### Backup Command:
```bash
mysqldump -u root -p college_community_db > backup.sql
```

### Restore Command:
```bash
mysql -u root -p college_community_db < backup.sql
```

## Performance Tips

1. **Connection Pooling:** For production, consider using a connection pool (HikariCP, Apache DBCP)
2. **Indexes:** The schema includes indexes on frequently queried columns
3. **Batch Operations:** Use batch inserts for multiple records

## Security Best Practices

1. **Never hardcode passwords** in production code
2. Use environment variables or config files:
   ```java
   private static final String DB_PASSWORD = System.getenv("DB_PASSWORD");
   ```
3. **Use prepared statements** (already implemented) to prevent SQL injection
4. **Create a separate database user** instead of using root:
   ```sql
   CREATE USER 'college_app'@'localhost' IDENTIFIED BY 'secure_password';
   GRANT ALL PRIVILEGES ON college_community_db.* TO 'college_app'@'localhost';
   FLUSH PRIVILEGES;
   ```

## Next Steps

1. ✅ Install MySQL Server
2. ✅ Download MySQL JDBC Driver
3. ✅ Run database_schema.sql
4. ✅ Update DatabaseManager.java with your credentials
5. ✅ Add JDBC driver to classpath
6. ✅ Update CommunityAppGUI.java to use DatabaseManager
7. ✅ Test the connection
8. ✅ Run your application!

## Support

If you encounter any issues:
1. Check MySQL error logs: `C:\ProgramData\MySQL\MySQL Server 8.0\Data\` (Windows)
2. Enable detailed logging in DatabaseManager by uncommenting print statements
3. Verify MySQL is running: `mysql -u root -p`

---

**Congratulations!** Your College Community App is now using MySQL database! 🎉
