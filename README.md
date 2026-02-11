# College Community Platform

A comprehensive Java application designed to facilitate inter-departmental collaboration and knowledge sharing in colleges. Students can ask questions across departments, get help with projects like Arduino connections from ECE/EI students, coding help from CSE students, and more.

## Features

### 🎯 Core Functionality
- **Multi-Department Support**: CSE, ECE, EI, Mechanical, Civil, Chemical, and Other departments
- **Three Types of Chat Spaces**:
  - Department Spaces (Inter-department questions)
  - Batch Spaces (Within your academic batch)
  - Class Spaces (Within your specific class)
- **Role-Based Access**: Students, Teachers, and HODs with different privileges
- **Question & Answer System**: Post questions, provide answers, and build knowledge base

### 🏆 Reward System
- **Contribution Scoring**: Earn points for helping others
- **Top 10 Certification**: Automatic certificate generation for top contributors
- **Portfolio Enhancement**: Certificates validate problem-solving skills and collaborative spirit

### 🛡️ Moderation & Safety
- **Complaint System**: Report inappropriate behavior
- **Admin Controls**: Teachers and HODs can manage complaints and generate certificates
- **Roll Number Tracking**: Easy identification and accountability

### 💾 Data Persistence
- **File-Based Storage**: All data automatically saved and loaded
- **Backup System**: Graceful shutdown with data preservation

## Project Structure

```
Interdept/
├── CommunityApp.java          # Console-based application
├── CommunityAppGUI.java       # JavaFX GUI application
├── DataManager.java           # Data persistence system
├── JavaFXStarter.java         # Basic JavaFX test
└── README.md                  # This file
```

## Getting Started

### Prerequisites
- Java 8 or higher
- JavaFX (for GUI version) - included in Java 8, separate module for Java 11+

### Running the Console Application

1. **Compile the application**:
   ```bash
   javac CommunityApp.java DataManager.java
   ```

2. **Run the console version**:
   ```bash
   java CommunityApp
   ```

3. **First-time setup**:
   - Register as a teacher/HOD to get admin privileges
   - Register students with their department, batch, and class information
   - Start asking and answering questions!

### Running the GUI Application

1. **For Java 8** (JavaFX included):
   ```bash
   javac CommunityAppGUI.java DataManager.java CommunityApp.java
   java CommunityAppGUI
   ```

2. **For Java 11+** (JavaFX separate):
   ```bash
   # Download JavaFX SDK from https://openjfx.io/
   javac --module-path /path/to/javafx/lib --add-modules javafx.controls,javafx.fxml *.java
   java --module-path /path/to/javafx/lib --add-modules javafx.controls,javafx.fxml CommunityAppGUI
   ```

## Usage Guide

### For Students

1. **Registration**:
   - Provide name, email, roll number
   - Select your department
   - Enter batch (e.g., "2021-2025") and class (e.g., "CSE-A")

2. **Asking Questions**:
   - Choose appropriate space (Department/Batch/Class)
   - For Arduino help: Post in ECE/EI department space
   - For coding help: Post in CSE department space
   - Add relevant tags for better categorization

3. **Answering Questions**:
   - Browse questions in your expertise area
   - Provide helpful answers to earn contribution points
   - Build your reputation in the community

4. **Earning Certificates**:
   - Be active in helping others
   - Top 10 contributors get automatic certification
   - Use certificates in your portfolio/resume

### For Teachers/HODs

1. **Admin Functions**:
   - Generate certificates for top contributors
   - View and resolve complaints
   - Monitor platform usage

2. **Student Management**:
   - Help students with registration issues
   - Moderate inappropriate content
   - Encourage positive participation

## Data Storage

The application automatically creates a `college_data/` directory with the following files:
- `users.txt` - User profiles and scores
- `questions.txt` - All questions and answers
- `complaints.txt` - Reported issues
- `certifications.txt` - Generated certificates

## Example Use Cases

### 🔧 Arduino Project Help
**Scenario**: Physics student needs help with Arduino connections
- **Action**: Post question in ECE department space
- **Tags**: "arduino", "connections", "sensors"
- **Result**: ECE/EI students provide circuit diagrams and code

### 💻 Coding Assistance
**Scenario**: Mechanical student needs help with programming assignment
- **Action**: Post question in CSE department space  
- **Tags**: "programming", "java", "assignment"
- **Result**: CSE students provide code examples and explanations

### 📚 Batch Discussions
**Scenario**: Discuss upcoming exams with batchmates
- **Action**: Post in batch space
- **Result**: Collaborative study planning and resource sharing

## Certificate Sample

```
CERTIFICATE OF EXCELLENCE

This is to certify that

[Student Name]
Roll Number: [Roll Number]
Department: [Department]

has been recognized as a TOP [Rank] CONTRIBUTOR
in the College Community Platform

for demonstrating exceptional problem-solving skills
and a helpful mindset in assisting fellow students.

Contribution Score: [Score]
Issued on: [Date]

This certificate validates the recipient's collaborative
spirit and technical expertise.
```

## Future Enhancements

- 🌐 Web-based interface
- 📱 Mobile application
- 🔍 Advanced search and filtering
- 📊 Analytics dashboard
- 🔔 Real-time notifications
- 📎 File attachment support
- 🎨 Rich text formatting
- 🌍 Multi-language support

## Contributing

This project was created as a college community platform. To contribute:

1. Fork the repository
2. Create feature branches
3. Submit pull requests
4. Follow Java coding conventions

## Support

For technical issues or feature requests:
- Create an issue in the repository
- Contact the development team
- Check the documentation

## License

This project is created for educational purposes and college community building.

---

**Built with ❤️ for college communities to foster collaboration and learning across departments.**
