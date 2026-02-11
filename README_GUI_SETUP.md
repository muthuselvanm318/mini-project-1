# College Community Platform - GUI Setup Instructions

## Running the Application in IntelliJ IDEA

### Method 1: Direct Run Configuration
1. Open IntelliJ IDEA
2. Open the project folder `d:\Interdept`
3. Right-click on `CommunityAppSwingGUI.java`
4. Select "Run 'CommunityAppSwingGUI.main()'"

### Method 2: Create Run Configuration
1. Go to Run → Edit Configurations
2. Click the "+" button and select "Application"
3. Set the following:
   - Name: `College Community GUI`
   - Main class: `CommunityAppSwingGUI`
   - Working directory: `d:\Interdept`
   - Use classpath of module: Select your module
4. Click OK and run

### Method 3: Using Batch File
1. Double-click `run_gui_swing.bat` in the project folder
2. This will compile and run the GUI application

## Troubleshooting

### If GUI doesn't appear:
1. Check if you're running in headless mode
2. Verify Java GUI libraries are available
3. Check console output for error messages

### If running in terminal instead of GUI:
1. Make sure you're running `CommunityAppSwingGUI` not `CommunityApp`
2. Check that IntelliJ is not set to run in headless mode
3. Verify your JDK supports Swing (should be included in standard JDK)

## Sample Login Credentials
After running `setup_sample_data.java`, you can login with:
- Email: `alice@college.edu`, Roll: `CS001` (Student)
- Email: `bob@college.edu`, Roll: `EC001` (Student)
- Email: `sarah@college.edu`, Roll: `T001` (Teacher)

## Features
- User registration and login
- Department-based chat spaces
- Question and answer system
- Top contributors leaderboard
- Certificate generation for top contributors
- User profile management
