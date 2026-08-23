package database;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

public class AttendanceManagement extends JFrame {

    // ==============================
    // DATABASE
    // ==============================

    private Connection con;

    private static final String DB_URL = "jdbc:mysql://localhost:3306/attendance_db";
    private static final String DB_USER = "root";
    
    // REPLACE WITH YOUR MYSQL PASSWORD
    private static final String DB_PASSWORD = "YOUR_PASSWORD"; 

    // ==============================
    // COMPONENTS
    // ==============================

    private JTextField rollField;
    private JTextField nameField;
    private JTextField deptField;

    private JTable studentTable;
    private DefaultTableModel studentModel;

    private JTable attendanceStudentTable;
    private DefaultTableModel attendanceStudentModel;

    private JTable attendanceTable;
    private DefaultTableModel attendanceModel;

    // ==============================
    // CONSTRUCTOR
    // ==============================

    public AttendanceManagement() {
        connectDatabase();

        setTitle("Attendance Management System");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        createTabs();

        loadStudents();
        loadAttendanceStudents();
        loadAttendance();
    }

    // ==============================
    // CREATE TABS
    // ==============================

    private void createTabs() {
        JTabbedPane tabs = new JTabbedPane();

        tabs.addTab("Students", createStudentPanel());
        tabs.addTab("Mark Attendance", createAttendancePanel());
        tabs.addTab("Attendance Report", createReportPanel());

        add(tabs);
    }

    // ==============================
    // DATABASE CONNECTION
    // ==============================

    private void connectDatabase() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            System.out.println("Database Connected Successfully!");

        } catch (ClassNotFoundException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "MySQL JDBC Driver not found.\nAdd mysql-connector-j.jar to your classpath.",
                    "Driver Error",
                    JOptionPane.ERROR_MESSAGE
            );
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Database Connection Failed:\n" + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // ==============================
    // STUDENT PANEL
    // ==============================

    private JPanel createStudentPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        JPanel form = new JPanel(new GridLayout(4, 2, 10, 10));

        rollField = new JTextField();
        nameField = new JTextField();
        deptField = new JTextField();

        JButton addButton = new JButton("Add Student");
        JButton deleteButton = new JButton("Delete Student");

        form.add(new JLabel("Roll Number:"));
        form.add(rollField);

        form.add(new JLabel("Student Name:"));
        form.add(nameField);

        form.add(new JLabel("Department:"));
        form.add(deptField);

        form.add(addButton);
        form.add(deleteButton);

        panel.add(form, BorderLayout.NORTH);

        studentModel = new DefaultTableModel(
                new String[]{"ID", "Roll No", "Name", "Department"}, 0
        );

        studentTable = new JTable(studentModel);
        panel.add(new JScrollPane(studentTable), BorderLayout.CENTER);

        addButton.addActionListener(e -> addStudent());
        deleteButton.addActionListener(e -> deleteStudent());

        return panel;
    }

    // ==============================
    // ADD STUDENT
    // ==============================

    private void addStudent() {
        if (!isDatabaseConnected()) return;

        String roll = rollField.getText().trim();
        String name = nameField.getText().trim();
        String department = deptField.getText().trim();

        if (roll.isEmpty() || name.isEmpty() || department.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter all student details.");
            return;
        }

        String sql = "INSERT INTO students (roll_no, name, department) VALUES (?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, roll);
            ps.setString(2, name);
            ps.setString(3, department);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Student Added Successfully!");

            rollField.setText("");
            nameField.setText("");
            deptField.setText("");

            loadStudents();
            loadAttendanceStudents();

        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                JOptionPane.showMessageDialog(this, "Roll number already exists.");
            } else {
                JOptionPane.showMessageDialog(this, "Error adding student:\n" + e.getMessage());
            }
        }
    }

    // ==============================
    // LOAD STUDENTS
    // ==============================

    private void loadStudents() {
        if (!isDatabaseConnectedSilently() || studentModel == null) return;

        studentModel.setRowCount(0);
        String sql = "SELECT id, roll_no, name, department FROM students ORDER BY id";

        try (Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                studentModel.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("roll_no"),
                        rs.getString("name"),
                        rs.getString("department")
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading students:\n" + e.getMessage());
        }
    }

    // ==============================
    // DELETE STUDENT
    // ==============================

    private void deleteStudent() {
        if (!isDatabaseConnected()) return;

        int row = studentTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a student first.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this student?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) return;

        int id = (int) studentModel.getValueAt(row, 0);
        String sql = "DELETE FROM students WHERE id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Student Deleted Successfully!");

            loadStudents();
            loadAttendanceStudents();
            loadAttendance();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error deleting student:\n" + e.getMessage());
        }
    }

    // ==============================
    // ATTENDANCE PANEL
    // ==============================

    private JPanel createAttendancePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        JLabel title = new JLabel("Select a student and mark attendance", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 18));
        panel.add(title, BorderLayout.NORTH);

        attendanceStudentModel = new DefaultTableModel(
                new String[]{"ID", "Roll No", "Name", "Department"}, 0
        );

        attendanceStudentTable = new JTable(attendanceStudentModel);
        panel.add(new JScrollPane(attendanceStudentTable), BorderLayout.CENTER);

        JPanel buttons = new JPanel();
        JButton presentButton = new JButton("Present");
        JButton absentButton = new JButton("Absent");

        buttons.add(presentButton);
        buttons.add(absentButton);

        panel.add(buttons, BorderLayout.SOUTH);

        presentButton.addActionListener(e -> markAttendance("Present"));
        absentButton.addActionListener(e -> markAttendance("Absent"));

        return panel;
    }

    // ==============================
    // LOAD STUDENTS FOR ATTENDANCE
    // ==============================

    private void loadAttendanceStudents() {
        if (!isDatabaseConnectedSilently() || attendanceStudentModel == null) return;

        attendanceStudentModel.setRowCount(0);
        String sql = "SELECT id, roll_no, name, department FROM students ORDER BY id";

        try (Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                attendanceStudentModel.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("roll_no"),
                        rs.getString("name"),
                        rs.getString("department")
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading students:\n" + e.getMessage());
        }
    }

    // ==============================
    // MARK ATTENDANCE
    // ==============================

    private void markAttendance(String status) {
        if (!isDatabaseConnected()) return;

        int row = attendanceStudentTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a student first.");
            return;
        }

        int studentId = (int) attendanceStudentModel.getValueAt(row, 0);

        String sql = "INSERT INTO attendance (student_id, attendance_date, status) "
                   + "VALUES (?, CURDATE(), ?) "
                   + "ON DUPLICATE KEY UPDATE status = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setString(2, status);
            ps.setString(3, status);

            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Attendance marked as " + status);
            loadAttendance();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error marking attendance:\n" + e.getMessage());
        }
    }

    // ==============================
    // REPORT PANEL
    // ==============================

    private JPanel createReportPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JButton refreshButton = new JButton("Refresh");
        panel.add(refreshButton, BorderLayout.NORTH);

        attendanceModel = new DefaultTableModel(
                new String[]{"Attendance ID", "Roll No", "Student Name", "Date", "Status"}, 0
        );

        attendanceTable = new JTable(attendanceModel);
        panel.add(new JScrollPane(attendanceTable), BorderLayout.CENTER);

        refreshButton.addActionListener(e -> loadAttendance());

        return panel;
    }

    // ==============================
    // LOAD ATTENDANCE REPORT
    // ==============================

    private void loadAttendance() {
        if (!isDatabaseConnectedSilently() || attendanceModel == null) return;

        attendanceModel.setRowCount(0);

        String sql = "SELECT a.id, s.roll_no, s.name, a.attendance_date, a.status "
                   + "FROM attendance a "
                   + "JOIN students s ON a.student_id = s.id "
                   + "ORDER BY a.attendance_date DESC, s.roll_no";

        try (Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                attendanceModel.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("roll_no"),
                        rs.getString("name"),
                        rs.getDate("attendance_date"),
                        rs.getString("status")
                });
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading attendance:\n" + e.getMessage());
        }
    }

    // ==============================
    // DATABASE CHECK
    // ==============================

    private boolean isDatabaseConnected() {
        try {
            if (con == null || con.isClosed()) {
                JOptionPane.showMessageDialog(this, "Database is not connected.");
                return false;
            }
            return true;
        } catch (SQLException e) {
            return false;
        }
    }

    private boolean isDatabaseConnectedSilently() {
        try {
            return con != null && !con.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }

    // ==============================
    // CLOSE DATABASE
    // ==============================

    private void closeDatabase() {
        try {
            if (con != null && !con.isClosed()) {
                con.close();
            }
        } catch (SQLException e) {
            System.out.println("Error closing database: " + e.getMessage());
        }
    }

    // ==============================
    // MAIN
    // ==============================

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            AttendanceManagement app = new AttendanceManagement();
            app.setVisible(true);

            Runtime.getRuntime().addShutdownHook(new Thread(app::closeDatabase));
        });
    }
}