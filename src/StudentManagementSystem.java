import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class StudentManagementSystem extends JFrame {

    JTextField nameField, marksField;
    JTable table;
    DefaultTableModel model;
    Connection con;

    public StudentManagementSystem() {
        connectDB();
        setTitle("Student Management System");
        setSize(700, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(Color.BLACK);
        setLayout(null);

        // Title
        JLabel title = new JLabel("Student Management System");
        title.setBounds(150, 10, 400, 40);
        title.setForeground(Color.CYAN);
        title.setFont(new Font("Arial", Font.BOLD, 22));
        add(title);

        // Name
        JLabel nameLabel = new JLabel("Name:");
        nameLabel.setBounds(30, 70, 80, 30);
        nameLabel.setForeground(Color.WHITE);
        add(nameLabel);

        nameField = new JTextField();
        nameField.setBounds(110, 70, 200, 30);
        add(nameField);

        // Marks
        JLabel marksLabel = new JLabel("Marks:");
        marksLabel.setBounds(330, 70, 80, 30);
        marksLabel.setForeground(Color.WHITE);
        add(marksLabel);

        marksField = new JTextField();
        marksField.setBounds(410, 70, 100, 30);
        add(marksField);

        // Buttons
        JButton addBtn = new JButton("Add");
        addBtn.setBounds(30, 120, 100, 35);
        addBtn.setBackground(Color.GREEN);
        addBtn.setForeground(Color.BLACK);
        add(addBtn);

        JButton updateBtn = new JButton("Update");
        updateBtn.setBounds(140, 120, 100, 35);
        updateBtn.setBackground(Color.ORANGE);
        updateBtn.setForeground(Color.BLACK);
        add(updateBtn);

        JButton deleteBtn = new JButton("Delete");
        deleteBtn.setBounds(250, 120, 100, 35);
        deleteBtn.setBackground(Color.RED);
        deleteBtn.setForeground(Color.WHITE);
        add(deleteBtn);

        JButton searchBtn = new JButton("Search");
        searchBtn.setBounds(360, 120, 100, 35);
        searchBtn.setBackground(Color.CYAN);
        searchBtn.setForeground(Color.BLACK);
        add(searchBtn);

        JButton clearBtn = new JButton("Clear");
        clearBtn.setBounds(470, 120, 100, 35);
        clearBtn.setBackground(Color.GRAY);
        clearBtn.setForeground(Color.WHITE);
        add(clearBtn);

        // Table
        model = new DefaultTableModel();
        model.addColumn("ID");
        model.addColumn("Name");
        model.addColumn("Marks");
        model.addColumn("Grade");

        table = new JTable(model);
        table.setBackground(Color.DARK_GRAY);
        table.setForeground(Color.WHITE);
        table.setGridColor(Color.CYAN);
        table.getTableHeader().setBackground(Color.CYAN);
        table.getTableHeader().setForeground(Color.BLACK);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBounds(30, 180, 630, 250);
        add(scrollPane);

        // Load data
        loadData();

        // Button Actions
        addBtn.addActionListener(e -> addStudent());
        updateBtn.addActionListener(e -> updateStudent());
        deleteBtn.addActionListener(e -> deleteStudent());
        searchBtn.addActionListener(e -> searchStudent());
        clearBtn.addActionListener(e -> clearFields());

        // Table click
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                nameField.setText(model.getValueAt(row, 1).toString());
                marksField.setText(model.getValueAt(row, 2).toString());
            }
        });

        setVisible(true);
    }

    void connectDB() {
        try {
            con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/studentdb", "root", "Root996");
            JOptionPane.showMessageDialog(this, "Database Connected!");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Connection Failed: " + e.getMessage());
        }
    }

    String getGrade(int marks) {
        if (marks >= 90) return "A+";
        else if (marks >= 80) return "A";
        else if (marks >= 70) return "B";
        else if (marks >= 60) return "C";
        else if (marks >= 50) return "D";
        else return "F";
    }

    void loadData() {
        model.setRowCount(0);
        try {
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM students");
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getInt("marks"),
                    rs.getString("grade")
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    void addStudent() {
        try {
            String name = nameField.getText();
            int marks = Integer.parseInt(marksField.getText());
            String grade = getGrade(marks);
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO students (name, marks, grade) VALUES (?, ?, ?)");
            ps.setString(1, name);
            ps.setInt(2, marks);
            ps.setString(3, grade);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Student Added!");
            loadData();
            clearFields();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    void updateStudent() {
        try {
            int row = table.getSelectedRow();
            int id = Integer.parseInt(model.getValueAt(row, 0).toString());
            String name = nameField.getText();
            int marks = Integer.parseInt(marksField.getText());
            String grade = getGrade(marks);
            PreparedStatement ps = con.prepareStatement(
                "UPDATE students SET name=?, marks=?, grade=? WHERE id=?");
            ps.setString(1, name);
            ps.setInt(2, marks);
            ps.setString(3, grade);
            ps.setInt(4, id);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Student Updated!");
            loadData();
            clearFields();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    void deleteStudent() {
        try {
            int row = table.getSelectedRow();
            int id = Integer.parseInt(model.getValueAt(row, 0).toString());
            PreparedStatement ps = con.prepareStatement(
                "DELETE FROM students WHERE id=?");
            ps.setInt(1, id);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Student Deleted!");
            loadData();
            clearFields();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    void searchStudent() {
        try {
            String name = nameField.getText();
            PreparedStatement ps = con.prepareStatement(
                "SELECT * FROM students WHERE name LIKE ?");
            ps.setString(1, "%" + name + "%");
            ResultSet rs = ps.executeQuery();
            model.setRowCount(0);
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getInt("marks"),
                    rs.getString("grade")
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    void clearFields() {
        nameField.setText("");
        marksField.setText("");
        loadData();
    }

    public static void main(String[] args) {
        new StudentManagementSystem();
    }
}