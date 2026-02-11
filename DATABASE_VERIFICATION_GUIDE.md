# Database Verification Guide
## Step-by-Step Guide to Check if Data is Stored in MySQL Database

---

## Method 1: Using MySQL Workbench (Easiest - Recommended)

### Step 1: Open MySQL Workbench
1. Launch **MySQL Workbench**
2. Click on your local MySQL connection
3. Enter password: `141206`

### Step 2: Select Database
```sql
USE college_community_db;
```

### Step 3: Check All Tables Exist
```sql
SHOW TABLES;
```

**Expected Output:** You should see 9 tables:
```
+----------------------------------+
| Tables_in_college_community_db   |
+----------------------------------+
| answer_likes                     |
| answers                          |
| certifications                   |
| circulars                        |
| complaints                       |
| question_likes                   |
| question_tags                    |
| questions                        |
| users                            |
+----------------------------------+
```

### Step 4: Verify Users Data
```sql
SELECT * FROM users;
```

**What to Check:**
- ✅ All registered users appear
- ✅ Roll numbers are correct
- ✅ Names, emails, departments are correct
- ✅ Contribution scores are accurate

**Example Output:**
```
+-------------+----------+-------------------+---------+------------+------+---------+-------------+------------+--------------------+-------------------+
| roll_number | name     | email             | role    | department | year | section | batch       | class_name | contribution_score | has_certification |
+-------------+----------+-------------------+---------+------------+------+---------+-------------+------------+--------------------+-------------------+
| 21CS001     | John Doe | john@example.com  | STUDENT | CSE        | II   | A       | 2021-2025   | CSE-A      | 15                 | 1                 |
| T-abc123    | Dr Smith | smith@example.com | TEACHER | CSE        | II   | A       | N/A         | N/A        | 0                  | 0                 |
| A-xyz789    | Admin    | admin@example.com | ADMIN   | OTHER      | N/A  | N/A     | N/A         | N/A        | 0                  | 0                 |
+-------------+----------+-------------------+---------+------------+------+---------+-------------+------------+--------------------+-------------------+
```

### Step 5: Verify Questions Data
```sql
SELECT q.id, q.content, u.name as asked_by, q.department, q.posted_at, q.image_path
FROM questions q
JOIN users u ON q.asked_by = u.roll_number
ORDER BY q.posted_at DESC;
```

**What to Check:**
- ✅ All posted questions appear
- ✅ Question content is correct
- ✅ Asked by user is correct
- ✅ Department is correct
- ✅ Image paths are stored (if images were attached)

### Step 6: Verify Answers Data
```sql
SELECT a.id, a.content, u.name as answered_by, a.likes, a.answered_at
FROM answers a
JOIN users u ON a.answered_by = u.roll_number
ORDER BY a.answered_at DESC;
```

**What to Check:**
- ✅ All answers appear
- ✅ Answer content is correct
- ✅ Answered by user is correct
- ✅ Like counts are accurate

### Step 7: Verify Question Tags
```sql
SELECT qt.question_id, qt.tag, q.content
FROM question_tags qt
JOIN questions q ON qt.question_id = q.id;
```

**What to Check:**
- ✅ Tags are associated with correct questions

### Step 8: Verify Likes Data
```sql
-- Check answer likes
SELECT al.answer_id, u.name as liked_by, a.content
FROM answer_likes al
JOIN users u ON al.user_roll_number = u.roll_number
JOIN answers a ON al.answer_id = a.id;
```

**What to Check:**
- ✅ Users who liked answers are recorded
- ✅ One user can only like one answer per question

### Step 9: Verify Complaints Data
```sql
SELECT c.id, 
       u1.name as reported_user, 
       u2.name as reported_by, 
       c.reason, 
       c.resolved, 
       c.reported_at
FROM complaints c
JOIN users u1 ON c.reported_user = u1.roll_number
JOIN users u2 ON c.reported_by = u2.roll_number
ORDER BY c.reported_at DESC;
```

**What to Check:**
- ✅ All complaints are recorded
- ✅ Reported user and reporter are correct
- ✅ Resolved status is accurate

### Step 10: Verify Circulars Data
```sql
SELECT c.id, c.title, c.scope, c.department, u.name as posted_by, c.posted_at, c.image_path
FROM circulars c
JOIN users u ON c.posted_by = u.roll_number
ORDER BY c.posted_at DESC;
```

**What to Check:**
- ✅ All circulars posted by admin appear
- ✅ Scope (DEPARTMENT/INSTITUTION) is correct
- ✅ Department is correct for department circulars
- ✅ Image paths are stored

### Step 11: Verify Certifications Data
```sql
SELECT cert.id, u.name as recipient, cert.rank, cert.issued_at
FROM certifications cert
JOIN users u ON cert.recipient_roll_number = u.roll_number
ORDER BY cert.issued_at DESC;
```

**What to Check:**
- ✅ Certificates for top 3 students appear
- ✅ Rank (1, 2, or 3) is correct

---

## Method 2: Using MySQL Command Line

### Step 1: Open Command Prompt
```bash
cd C:\Program Files\MySQL\MySQL Server 8.0\bin
```

### Step 2: Login to MySQL
```bash
mysql -u root -p
```
Enter password: `141206`

### Step 3: Run Verification Commands
```sql
USE college_community_db;

-- Check all tables
SHOW TABLES;

-- Count records in each table
SELECT 'users' as table_name, COUNT(*) as record_count FROM users
UNION ALL
SELECT 'questions', COUNT(*) FROM questions
UNION ALL
SELECT 'answers', COUNT(*) FROM answers
UNION ALL
SELECT 'complaints', COUNT(*) FROM complaints
UNION ALL
SELECT 'circulars', COUNT(*) FROM circulars
UNION ALL
SELECT 'certifications', COUNT(*) FROM certifications;
```

---

## Method 3: Test Data Persistence in Your App

### Test 1: Register a User
1. Run your app
2. Register a new user (Student/Teacher/Admin)
3. Close the app
4. Check database:
   ```sql
   SELECT * FROM users ORDER BY created_at DESC LIMIT 1;
   ```
5. ✅ New user should appear

### Test 2: Post a Question
1. Login as a student
2. Post a question with tags
3. Close the app
4. Check database:
   ```sql
   SELECT * FROM questions ORDER BY posted_at DESC LIMIT 1;
   SELECT * FROM question_tags WHERE question_id = 'your_question_id';
   ```
5. ✅ Question and tags should appear

### Test 3: Answer a Question
1. Login as another student
2. Answer a question
3. Close the app
4. Check database:
   ```sql
   SELECT * FROM answers ORDER BY answered_at DESC LIMIT 1;
   ```
5. ✅ Answer should appear

### Test 4: Like an Answer
1. Login as a student
2. Like an answer
3. Close the app
4. Check database:
   ```sql
   SELECT * FROM answer_likes ORDER BY answer_id DESC LIMIT 1;
   SELECT * FROM question_likes ORDER BY question_id DESC LIMIT 1;
   ```
5. ✅ Like should be recorded

### Test 5: Post a Circular
1. Login as admin
2. Post a circular (with or without image)
3. Close the app
4. Check database:
   ```sql
   SELECT * FROM circulars ORDER BY posted_at DESC LIMIT 1;
   ```
5. ✅ Circular should appear

### Test 6: File a Complaint
1. Login as a student
2. Report another user
3. Close the app
4. Check database:
   ```sql
   SELECT * FROM complaints ORDER BY reported_at DESC LIMIT 1;
   ```
5. ✅ Complaint should appear

---

## Quick Verification Queries

### Count All Records
```sql
USE college_community_db;

SELECT 
    (SELECT COUNT(*) FROM users) as total_users,
    (SELECT COUNT(*) FROM questions) as total_questions,
    (SELECT COUNT(*) FROM answers) as total_answers,
    (SELECT COUNT(*) FROM complaints) as total_complaints,
    (SELECT COUNT(*) FROM circulars) as total_circulars,
    (SELECT COUNT(*) FROM certifications) as total_certifications;
```

### View Latest Activity
```sql
-- Latest registered user
SELECT name, email, role, created_at FROM users ORDER BY created_at DESC LIMIT 1;

-- Latest question
SELECT content, posted_at FROM questions ORDER BY posted_at DESC LIMIT 1;

-- Latest answer
SELECT content, answered_at FROM answers ORDER BY answered_at DESC LIMIT 1;

-- Latest circular
SELECT title, scope, posted_at FROM circulars ORDER BY posted_at DESC LIMIT 1;
```

### Check Data Integrity
```sql
-- Check for orphaned answers (answers without questions)
SELECT COUNT(*) as orphaned_answers
FROM answers a
LEFT JOIN questions q ON a.question_id = q.id
WHERE q.id IS NULL;

-- Check for orphaned question tags
SELECT COUNT(*) as orphaned_tags
FROM question_tags qt
LEFT JOIN questions q ON qt.question_id = q.id
WHERE q.id IS NULL;

-- Should return 0 for both (foreign keys prevent orphans)
```

---

## Common Issues and Solutions

### Issue 1: No Data Appears
**Possible Causes:**
- App is still using old `DataManager` instead of `DatabaseManager`
- Database connection failed
- Wrong database selected

**Solution:**
1. Check console output for "Database connected successfully!"
2. Verify `DatabaseManager.saveCollege()` is being called
3. Check MySQL is running

### Issue 2: Old Data from Files Still Showing
**Possible Causes:**
- App loading from `college_data/` folder instead of database

**Solution:**
1. Rename or delete `college_data/` folder temporarily
2. Restart app
3. Should load from database only

### Issue 3: Data Not Persisting
**Possible Causes:**
- `DatabaseManager.saveCollege()` not called after changes
- Database connection closed prematurely

**Solution:**
1. Check shutdown hook is working
2. Verify save is called after each operation
3. Check MySQL logs for errors

---

## Verification Checklist

Use this checklist to verify everything is working:

- [ ] MySQL Server is running
- [ ] Database `college_community_db` exists
- [ ] All 9 tables exist
- [ ] App shows "Database connected successfully!" on startup
- [ ] Register a user → Check `users` table → User appears ✅
- [ ] Post a question → Check `questions` table → Question appears ✅
- [ ] Add tags → Check `question_tags` table → Tags appear ✅
- [ ] Answer a question → Check `answers` table → Answer appears ✅
- [ ] Like an answer → Check `answer_likes` table → Like appears ✅
- [ ] Post a circular → Check `circulars` table → Circular appears ✅
- [ ] File a complaint → Check `complaints` table → Complaint appears ✅
- [ ] Close and reopen app → All data still there ✅

---

## Export Data for Backup

### Export Entire Database
```bash
mysqldump -u root -p college_community_db > backup_$(date +%Y%m%d).sql
```

### Export Specific Table
```bash
mysqldump -u root -p college_community_db users > users_backup.sql
```

### Import Backup
```bash
mysql -u root -p college_community_db < backup_20241031.sql
```

---

## Summary

**To quickly verify data is stored:**

1. Open MySQL Workbench
2. Run: `USE college_community_db;`
3. Run: `SELECT * FROM users;`
4. Run: `SELECT * FROM questions;`
5. Run: `SELECT * FROM circulars;`

If you see data in these tables, **your database is working perfectly!** ✅

---

**Need Help?**
- Check MySQL error logs
- Verify connection credentials in `DatabaseManager.java`
- Ensure MySQL service is running
- Check console output for error messages
