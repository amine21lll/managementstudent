# Student Management System v3.1
**EST Sidi Bennour — Java Swing Desktop Application**

## Quick Start

### Windows
```
compile_and_run.bat
```
### Linux / macOS
```
./compile_and_run.sh
```
**Prerequisites:** JDK 11+ — https://adoptium.net

---

## Default Login
| Username | Password | Role  |
|----------|----------|-------|
| admin    | admin123 | Admin |

---

## User Role System

### Admin Role (full access)
- View, add, edit, delete students
- Generate PDF reports
- Import / export CSV
- View statistics with charts
- **Create and manage user accounts**

### Student Role (read-only)
- View dashboard and statistics
- Browse student records (no edit/delete)
- Cannot add students
- Cannot manage user accounts

---

## Creating New Users
1. Login as admin
2. Sidebar → **Manage Users** → **+ Create New User**
3. Fill username, password, confirm, role
4. Click **Create User**

The new user can immediately log in.

---

## Data Files
All data is stored in your home directory:

| File | Contents |
|------|----------|
| `~/.sms_data/students.json` | All student records |
| `~/.sms_data/users_data.csv` | User accounts |

### users_data.csv format
```
# SMS User Accounts — format: username,password,role
admin,admin123,admin
student1,123456,student
```

---

## Architecture (24 Java files, zero external libraries)

### New in v3.1
- `User.java` — User model (username, password, role)
- `UserManager.java` — CSV-backed user CRUD + authentication
- `RegisterUserPanel.java` — Create user form with validation
- `ManageUsersPanel.java` — View/edit/delete user accounts

### Modified in v3.1
- `LoginForm.java` — Uses UserManager instead of hard-coded credentials
- `Dashboard.java` — Role-aware navigation (admin vs student)
- `ViewStudentsPanel.java` — read-only mode for student role
- `HomeDashboard.java` — Role-aware quick action buttons
