# Attendance Management System (Java Swing + MySQL)

A desktop application built using Java Swing and MySQL database (via JDBC) to manage student records and track daily attendance.

## Features
- **Student Management:** Add and delete student records (Roll Number, Name, Department).
- **Mark Attendance:** Mark daily status (*Present* / *Absent*) for students.
- **Attendance Report:** View full logs of daily attendance history sorted chronologically.
- **Data Persistence:** Relational MySQL backend with cascading deletes and duplicate entry prevention.

## Tech Stack
- **Language:** Java (JDK 8+)
- **UI Framework:** Java Swing
- **Database:** MySQL
- **Connectivity:** JDBC (`mysql-connector-j`)

## Prerequisites
1. Java JDK 8 or higher
2. MySQL Server running locally on port `3306`
3. MySQL JDBC Driver (`mysql-connector-j.jar`)

## Setup Instructions

1. **Database Setup:**
   Run the `schema.sql` script in your MySQL client to set up the database and tables:
   ```bash
   mysql -u root -p < schema.sql