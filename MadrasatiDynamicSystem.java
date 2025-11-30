import javax.swing.*; 
import java.awt.*; 
import java.awt.event.*; 
import java.time.LocalDateTime; 
import java.time.format.DateTimeFormatter; 
import java.util.List; 
import java.util.ArrayList; 
import java.util.Arrays; 
import java.util.Collections; 
import java.util.Map; 
import java.util.HashMap; 
import javax.swing.*; 
import java.awt.*; 
import java.awt.event.*; 
import java.time.LocalDateTime; 
import java.time.format.DateTimeFormatter; 
import java.util.*; import java.io.*;

// ---------------------- MAIN CLASS ----------------------
public class MadrasatiDynamicSystem extends JFrame {

    private CardLayout cardLayout = new CardLayout();
    private JPanel mainPanel = new JPanel(cardLayout);

    private LoginPanel loginPanel;
    private RegistrationPanel registrationPanel;
    private StudentDashboardPanel studentDashboard;
    private TeacherDashboardPanel teacherDashboard;

    private final Map<String, User> users = new HashMap<>();
    private final Map<String, Course> courses = new HashMap<>();

    public MadrasatiDynamicSystem() {
        loadData();

        setTitle("Madrasati Dynamic System");
        setSize(1000, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                saveData();
                System.exit(0);
            }
        });

        loginPanel = new LoginPanel();
        registrationPanel = new RegistrationPanel();
        studentDashboard = new StudentDashboardPanel();
        teacherDashboard = new TeacherDashboardPanel();

        mainPanel.add(loginPanel, "Login");
        mainPanel.add(registrationPanel, "Register");
        mainPanel.add(studentDashboard, "StudentDashboard");
        mainPanel.add(teacherDashboard, "TeacherDashboard");

        add(mainPanel);
        cardLayout.show(mainPanel, "Login");
    }

    // ---------------------- SERIALIZABLE CLASSES ----------------------
    private static class User implements Serializable {
        String username;
        String password;
        String role;
        public User(String username, String password, String role) {
            this.username = username;
            this.password = password;
            this.role = role;
        }
    }

    private static class Course implements Serializable {
        String courseName;
        List<String> assignedStudents = new ArrayList<>();
        List<String> assignments = new ArrayList<>();
        Map<String, Submission> submissions = new HashMap<>();
        public Course(String courseName) { this.courseName = courseName; }
    }

    private static class Submission implements Serializable {
        String assignmentName;
        String studentName;
        String grade;
        String timestamp;
        public Submission(String assignmentName, String studentName) {
            this.assignmentName = assignmentName;
            this.studentName = studentName;
            this.timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
            this.grade = null;
        }
    }

    // ---------------------- SAVE & LOAD ----------------------
    private void saveData() {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream("madrasati_data.dat"))) {
            out.writeObject(users);
            out.writeObject(courses);
            System.out.println("Data saved successfully.");
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void loadData() {
        File f = new File("madrasati_data.dat");
        if(!f.exists()) return;
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(f))) {
            Map<String, User> loadedUsers = (Map<String, User>) in.readObject();
            Map<String, Course> loadedCourses = (Map<String, Course>) in.readObject();
            users.putAll(loadedUsers);
            courses.putAll(loadedCourses);
            System.out.println("Data loaded successfully.");
        } catch (Exception e) { e.printStackTrace(); }
    }

    // ---------------------- REGISTRATION PANEL ----------------------
    private class RegistrationPanel extends JPanel {
        private final JTextField usernameField;
        private final JPasswordField passwordField;
        private final JComboBox<String> roleBox;
        private final JLabel statusLabel;

        public RegistrationPanel() {
            setLayout(new GridBagLayout());
            setBackground(new Color(245,245,245));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(10,10,10,10);

            usernameField = new JTextField(15);
            passwordField = new JPasswordField(15);
            roleBox = new JComboBox<>(new String[]{"student","teacher"});
            JButton registerBtn = createButton("Register");
            JButton backBtn = createButton("Back to Login");
            statusLabel = new JLabel(" ");
            statusLabel.setForeground(Color.RED);

            registerBtn.addActionListener(e -> registerUser());
            backBtn.addActionListener(e -> cardLayout.show(mainPanel, "Login"));

            gbc.gridx=0; gbc.gridy=0; add(new JLabel("Username:"), gbc);
            gbc.gridx=1; add(usernameField, gbc);
            gbc.gridx=0; gbc.gridy=1; add(new JLabel("Password:"), gbc);
            gbc.gridx=1; add(passwordField, gbc);
            gbc.gridx=0; gbc.gridy=2; add(new JLabel("Role:"), gbc);
            gbc.gridx=1; add(roleBox, gbc);
            gbc.gridx=0; gbc.gridy=3; gbc.gridwidth=2; add(registerBtn, gbc);
            gbc.gridy=4; add(backBtn, gbc);
            gbc.gridy=5; add(statusLabel, gbc);
        }

        private void registerUser() {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword()).trim();
            String role = (String)roleBox.getSelectedItem();
            if(username.isEmpty() || password.isEmpty()) { statusLabel.setText("Please fill all fields."); return; }
            if(users.containsKey(username)) { statusLabel.setText("Username already exists."); return; }
            users.put(username,new User(username,password,role));
            statusLabel.setForeground(new Color(0,128,0));
            statusLabel.setText("Registration successful! Go back to login.");
            usernameField.setText(""); passwordField.setText("");
        }
    }

    // ---------------------- LOGIN PANEL ----------------------
    private class LoginPanel extends JPanel {
        private final JTextField usernameField;
        private final JPasswordField passwordField;
        private final JLabel statusLabel;

        public LoginPanel() {
            setLayout(new GridBagLayout());
            setBackground(new Color(230, 230, 250));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(10,10,10,10);

            usernameField = new JTextField(15);
            passwordField = new JPasswordField(15);
            JButton loginBtn = createButton("Login");
            JButton registerBtn = createButton("Register");
            statusLabel = new JLabel(" ");
            statusLabel.setForeground(Color.RED);

            loginBtn.addActionListener(e -> loginUser());
            registerBtn.addActionListener(e -> cardLayout.show(mainPanel, "Register"));

            gbc.gridx=0; gbc.gridy=0; add(new JLabel("Username:"), gbc);
            gbc.gridx=1; add(usernameField, gbc);
            gbc.gridx=0; gbc.gridy=1; add(new JLabel("Password:"), gbc);
            gbc.gridx=1; add(passwordField, gbc);
            gbc.gridx=0; gbc.gridy=2; gbc.gridwidth=2; add(loginBtn, gbc);
            gbc.gridy=3; add(registerBtn, gbc);
            gbc.gridy=4; add(statusLabel, gbc);
        }

        private void loginUser() {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword()).trim();
            if(!users.containsKey(username) || !users.get(username).password.equals(password)) {
                statusLabel.setText("Invalid credentials!"); return;
            }
            User u = users.get(username);
            statusLabel.setForeground(new Color(0,128,0));
            statusLabel.setText("Login successful!");
            if(u.role.equals("student")) { studentDashboard.setCurrentUser(u); cardLayout.show(mainPanel,"StudentDashboard"); }
            else { teacherDashboard.setCurrentUser(u); cardLayout.show(mainPanel,"TeacherDashboard"); }
            usernameField.setText(""); passwordField.setText("");
        }
    }

    // ---------------------- STUDENT DASHBOARD ----------------------
    private class StudentDashboardPanel extends JPanel {
        private User currentUser;
        private final DefaultListModel<String> courseListModel;
        private final JList<String> courseList;
        private final DefaultListModel<String> assignmentListModel;
        private final JList<String> assignmentList;
        private final JTextArea logArea;

        public StudentDashboardPanel() {
            setLayout(new BorderLayout());
            setBackground(Color.WHITE);

            courseListModel = new DefaultListModel<>();
            courseList = new JList<>(courseListModel);
            assignmentListModel = new DefaultListModel<>();
            assignmentList = new JList<>(assignmentListModel);
            logArea = new JTextArea();
            logArea.setEditable(false);
            logArea.setBackground(new Color(245,245,245));
            logArea.setFont(new Font("Monospaced",Font.PLAIN,12));

            JButton loadCoursesBtn = createButton("Load My Courses");
            JButton loadAssignmentsBtn = createButton("Load Assignments");
            JButton submitBtn = createButton("Submit Assignment");
            JButton viewSubmissionsBtn = createButton("View My Submissions");
            JButton logoutBtn = createButton("Logout");
            logoutBtn.addActionListener(e -> logout());

            loadCoursesBtn.addActionListener(e -> loadCourses());
            loadAssignmentsBtn.addActionListener(e -> loadAssignments());
            submitBtn.addActionListener(e -> submitAssignment());
            viewSubmissionsBtn.addActionListener(e -> viewMySubmissions());

            JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            topPanel.add(logoutBtn);
            add(topPanel, BorderLayout.NORTH);

            JPanel leftPanel = new JPanel(new BorderLayout());
            leftPanel.setBorder(BorderFactory.createTitledBorder("My Courses"));
            leftPanel.add(new JScrollPane(courseList), BorderLayout.CENTER);
            leftPanel.add(loadCoursesBtn, BorderLayout.SOUTH);

            JPanel centerPanel = new JPanel(new BorderLayout());
            centerPanel.setBorder(BorderFactory.createTitledBorder("Assignments"));
            centerPanel.add(new JScrollPane(assignmentList), BorderLayout.CENTER);
            centerPanel.add(loadAssignmentsBtn, BorderLayout.SOUTH);

            JPanel rightPanel = new JPanel(new BorderLayout());
            rightPanel.setBorder(BorderFactory.createTitledBorder("Log"));
            rightPanel.add(new JScrollPane(logArea), BorderLayout.CENTER);
            JPanel rightBtnPanel = new JPanel(new GridLayout(2,1,5,5));
            rightBtnPanel.add(submitBtn);
            rightBtnPanel.add(viewSubmissionsBtn);
            rightPanel.add(rightBtnPanel, BorderLayout.SOUTH);

            add(leftPanel, BorderLayout.WEST);
            add(centerPanel, BorderLayout.CENTER);
            add(rightPanel, BorderLayout.EAST);
        }

        public void setCurrentUser(User u) {
            this.currentUser = u;
            courseListModel.clear();
            assignmentListModel.clear();
            logArea.setText("");
            log("Welcome, " + u.username + "!");
        }

        private void loadCourses() {
            courseListModel.clear();
            for(Course c : courses.values()) if(c.assignedStudents.contains(currentUser.username)) courseListModel.addElement(c.courseName);
            log("Courses loaded.");
        }

        private void loadAssignments() {
            assignmentListModel.clear();
            String courseName = courseList.getSelectedValue();
            if(courseName==null) { log("Select a course."); return; }
            Course c = courses.get(courseName);
            for(String a : c.assignments) assignmentListModel.addElement(a);
            log("Assignments loaded for " + courseName);
        }

        private void submitAssignment() {
            String courseName = courseList.getSelectedValue();
            String assignmentName = assignmentList.getSelectedValue();
            if(courseName==null || assignmentName==null) { log("Select course and assignment."); return; }

            Course c = courses.get(courseName);
            if(c.submissions.containsKey(currentUser.username) &&
               c.submissions.get(currentUser.username).assignmentName.equals(assignmentName)) {
                log("You already submitted " + assignmentName + " for " + courseName); return;
            }

            Submission s = new Submission(assignmentName,currentUser.username);
            c.submissions.put(currentUser.username,s);
            log("Submitted " + assignmentName + " for " + courseName);
            assignmentListModel.removeElement(assignmentName);
        }

        private void viewMySubmissions() {
            log("My Submissions:");
            for(Course c : courses.values()) {
                if(c.assignedStudents.contains(currentUser.username) && c.submissions.containsKey(currentUser.username)) {
                    Submission s = c.submissions.get(currentUser.username);
                    log(c.courseName + " -> " + s.assignmentName + " | " + s.timestamp +
                        (s.grade!=null? " | Grade: "+s.grade:""));
                }
            }
        }

        private void logout() {
            currentUser = null;
            courseListModel.clear();
            assignmentListModel.clear();
            logArea.setText("");
            cardLayout.show(mainPanel, "Login");
        }

        private void log(String msg) {
            logArea.append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"))+" - "+msg+"\n");
        }
    }

    // ---------------------- TEACHER DASHBOARD ----------------------
    private class TeacherDashboardPanel extends JPanel {
        private User currentUser;
        private final JTextArea logArea;

        public TeacherDashboardPanel() {
            setLayout(new BorderLayout());
            setBackground(Color.WHITE);

            logArea = new JTextArea();
            logArea.setEditable(false);
            logArea.setBackground(new Color(245,245,245));
            logArea.setFont(new Font("Monospaced",Font.PLAIN,12));

            JButton createCourseBtn = createButton("Create Course");
            JButton assignStudentBtn = createButton("Assign Student");
            JButton createAssignmentBtn = createButton("Create Assignment");
            JButton viewSubmissionsBtn = createButton("View Submissions");
            JButton assignGradesBtn = createButton("Assign Grades");
            JButton logoutBtn = createButton("Logout");
            logoutBtn.addActionListener(e -> logout());

            createCourseBtn.addActionListener(e -> createCourse());
            assignStudentBtn.addActionListener(e -> assignStudent());
            createAssignmentBtn.addActionListener(e -> createAssignment());
            viewSubmissionsBtn.addActionListener(e -> viewSubmissions());
            assignGradesBtn.addActionListener(e -> assignGrades());

            JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            topPanel.add(logoutBtn);
            add(topPanel, BorderLayout.NORTH);

            JPanel buttonPanel = new JPanel(new GridLayout(5,1,10,10));
            buttonPanel.add(createCourseBtn);
            buttonPanel.add(assignStudentBtn);
            buttonPanel.add(createAssignmentBtn);
            buttonPanel.add(viewSubmissionsBtn);
            buttonPanel.add(assignGradesBtn);

            add(new JScrollPane(logArea), BorderLayout.CENTER);
            add(buttonPanel, BorderLayout.EAST);
        }

        public void setCurrentUser(User u) {
            this.currentUser = u;
            logArea.setText("");
            log("Welcome, " + u.username + "!");
        }

        private void createCourse() {
            String name = JOptionPane.showInputDialog(this,"Enter new course name:");
            if(name==null || name.trim().isEmpty()) return;
            name = name.trim();
            if(courses.containsKey(name)) { log("Course already exists: "+name); return; }
            courses.put(name,new Course(name));
            log("Course created: "+name);
        }

        private void assignStudent() {
            if(courses.isEmpty()) { log("No courses available."); return; }
            List<String> students = new ArrayList<>();
            for(User u : users.values()) if(u.role.equals("student")) students.add(u.username);
            if(students.isEmpty()) { log("No students registered."); return; }

            String selectedCourse = (String) JOptionPane.showInputDialog(this,
                    "Select course:", "Assign Student", JOptionPane.QUESTION_MESSAGE, null,
                    courses.keySet().toArray(), courses.keySet().toArray()[0]);
            if(selectedCourse == null) return;

            String selectedStudent = (String) JOptionPane.showInputDialog(this,
                    "Select student:", "Assign Student", JOptionPane.QUESTION_MESSAGE, null,
                    students.toArray(), students.get(0));
            if(selectedStudent == null) return;

            Course c = courses.get(selectedCourse);
            if(!c.assignedStudents.contains(selectedStudent)) { c.assignedStudents.add(selectedStudent); log("Assigned student " + selectedStudent + " to " + selectedCourse); }
            else log(selectedStudent + " is already assigned to " + selectedCourse);
        }

        private void createAssignment() {
            if(courses.isEmpty()) { log("No courses available."); return; }

            String selectedCourse = (String) JOptionPane.showInputDialog(this,
                    "Select course:", "Create Assignment", JOptionPane.QUESTION_MESSAGE, null,
                    courses.keySet().toArray(), courses.keySet().toArray()[0]);
            if(selectedCourse == null) return;

            String assignmentName = JOptionPane.showInputDialog(this,"Enter assignment name:");
            if(assignmentName==null || assignmentName.trim().isEmpty()) return;
            assignmentName = assignmentName.trim();

            Course c = courses.get(selectedCourse);
            if(c.assignments.contains(assignmentName)) { log("Assignment already exists in " + selectedCourse); return; }
            c.assignments.add(assignmentName);
            log("Assignment "+assignmentName+" added to "+selectedCourse);
        }

        private void viewSubmissions() {
            log("Submissions:");
            for(Course c : courses.values()) for(Submission s : c.submissions.values())
                log(c.courseName+" -> "+s.studentName+" submitted "+s.assignmentName+
                        (s.grade!=null?" | Grade: "+s.grade:""));
        }

        private void assignGrades() {
            if(courses.isEmpty()) { log("No courses available."); return; }

            String selectedCourse = (String) JOptionPane.showInputDialog(this,
                    "Select course:", "Assign Grades", JOptionPane.QUESTION_MESSAGE, null,
                    courses.keySet().toArray(), courses.keySet().toArray()[0]);
            if(selectedCourse == null) return;

            Course c = courses.get(selectedCourse);
            if(c.submissions.isEmpty()) { log("No submissions for this course."); return; }

            for(String studentName : c.submissions.keySet()) {
                Submission s = c.submissions.get(studentName);
                String grade = JOptionPane.showInputDialog(this,"Enter grade for " + studentName + " (" + s.assignmentName + "):");
                if(grade != null) s.grade = grade;
            }
            log("Grades assigned for " + selectedCourse);
        }

        private void logout() {
            currentUser = null;
            logArea.setText("");
            cardLayout.show(mainPanel, "Login");
        }

        private void log(String msg) {
            logArea.append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"))+" - "+msg+"\n");
        }
    }

    // ---------------------- BUTTON HELPER ----------------------
    private JButton createButton(String text) {
        JButton btn = new JButton(text);
        btn.setFocusPainted(false);
        btn.setBackground(new Color(70,130,180));
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Arial", Font.BOLD, 14));
        btn.setBorder(BorderFactory.createEmptyBorder(5,15,5,15));
        return btn;
    }

    // ---------------------- MAIN ----------------------
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new MadrasatiDynamicSystem().setVisible(true));
    }
}
