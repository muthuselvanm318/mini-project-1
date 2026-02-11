# Profile Update - Remove "My Questions" Section from Admin and Teacher

## Overview
Modified the profile panel to hide the "My Questions" section for ADMIN and TEACHER users. Only STUDENT users will see this section in their profile.

## Changes Made

### Modified Method: `createMyProfilePanel()`
**Location**: `CommunityAppGUI.java` lines 1257-1275

### Implementation
Added a role-based conditional check to display "My Questions" section only for STUDENT role:

```java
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
```

## Behavior by Role

### ADMIN Profile View
- ✓ Shows user details (Name, Roll Number, Department, Year, Section, Score)
- ✗ **Does NOT show** "My Questions" section
- Profile displays only basic information

### TEACHER Profile View
- ✓ Shows user details (Name, Roll Number, Department, Year, Section, Score)
- ✗ **Does NOT show** "My Questions" section
- Profile displays only basic information

### STUDENT Profile View
- ✓ Shows user details
- ✓ **Shows "My Questions" section** with all questions asked
- ✓ Shows certificate eligibility/progress information

## Rationale
- **Admins**: Their role is to manage circulars and oversee the system, not to ask questions
- **Teachers**: Their role is to answer questions and view complaints, not to ask questions
- **Students**: They are the primary users who ask questions and need to track their questions

Removing the "My Questions" section from admin and teacher profiles provides a cleaner, more relevant interface aligned with their respective roles.

## Testing Recommendations
1. Login as ADMIN and navigate to "My Profile" - verify no "My Questions" section appears
2. Login as TEACHER and navigate to "My Profile" - verify no "My Questions" section appears
3. Login as STUDENT and navigate to "My Profile" - verify "My Questions" section IS visible
