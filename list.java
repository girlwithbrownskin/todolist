import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.ArrayList;

public class ToDoListApp extends JFrame {

    private JPanel taskPanel;
    private JButton addTaskButton, saveButton, loadButton, changeBgButton;
    private ArrayList<Task> tasks = new ArrayList<>();
    private Color[] colors = {new Color(255, 179, 186), new Color(255, 255, 153), new Color(186, 255, 201)};
    private int colorIndex = 0;

    public ToDoListApp() {
        setTitle("To-Do List");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 500);
        setLayout(new BorderLayout());

        // ----- Top Button Panel -----
        JPanel topPanel = new JPanel();
        topPanel.setBackground(Color.LIGHT_GRAY);

        changeBgButton = new JButton("Change Background");
        saveButton = new JButton("Save Tasks");
        loadButton = new JButton("Load Tasks");

        topPanel.add(changeBgButton);
        topPanel.add(saveButton);
        topPanel.add(loadButton);

        add(topPanel, BorderLayout.NORTH);

        // ----- Task Panel -----
        taskPanel = new JPanel();
        taskPanel.setLayout(new BoxLayout(taskPanel, BoxLayout.Y_AXIS));
        taskPanel.setBackground(colors[colorIndex]);

        JScrollPane scrollPane = new JScrollPane(taskPanel);
        add(scrollPane, BorderLayout.CENTER);

        // ----- Add Task Button -----
        addTaskButton = new JButton("Add Task");
        add(addTaskButton, BorderLayout.SOUTH);

        // ----- Button Listeners -----
        addTaskButton.addActionListener(e -> addTask(""));
        saveButton.addActionListener(e -> saveTasks());
        loadButton.addActionListener(e -> loadTasks());
        changeBgButton.addActionListener(e -> {
            colorIndex = (colorIndex + 1) % colors.length;
            taskPanel.setBackground(colors[colorIndex]);
        });

        setVisible(true);
    }

    // Add a new task row
    private void addTask(String text) {
        Task task = new Task(text);
        tasks.add(task);
        taskPanel.add(task.getPanel());
        taskPanel.revalidate();
    }

    // Save tasks to file
    private void saveTasks() {
        try (PrintWriter pw = new PrintWriter(new FileWriter("tasks.txt"))) {
            for (Task task : tasks) {
                pw.println(task.getText());
            }
            JOptionPane.showMessageDialog(this, "Tasks saved successfully!");
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Error saving tasks.");
        }
    }

    // Load tasks from file
    private void loadTasks() {
        taskPanel.removeAll();
        tasks.clear();
        try (BufferedReader br = new BufferedReader(new FileReader("tasks.txt"))) {
            String line;
            while ((line = br.readLine()) != null) {
                addTask(line);
            }
            JOptionPane.showMessageDialog(this, "Tasks loaded successfully!");
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "No saved tasks found.");
        }
        taskPanel.revalidate();
        taskPanel.repaint();
    }

    // ----- Inner Class for Each Task -----
    private class Task {
        private JPanel panel;
        private JTextField textField;
        private JButton doneButton, deleteButton;

        public Task(String text) {
            panel = new JPanel(new BorderLayout());
            panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

            textField = new JTextField(text);
            textField.setFont(new Font("Arial", Font.PLAIN, 14));
            panel.add(textField, BorderLayout.CENTER);

            JPanel buttonPanel = new JPanel();
            doneButton = new JButton("✔");
            deleteButton = new JButton("✖");

            doneButton.setFocusable(false);
            deleteButton.setFocusable(false);

            buttonPanel.add(doneButton);
            buttonPanel.add(deleteButton);

            panel.add(buttonPanel, BorderLayout.EAST);

            doneButton.addActionListener(e -> {
                textField.setForeground(Color.GRAY);
                textField.setFont(new Font("Arial", Font.ITALIC, 14));
            });

            deleteButton.addActionListener(e -> {
                taskPanel.remove(panel);
                tasks.remove(this);
                taskPanel.revalidate();
                taskPanel.repaint();
            });

            // Alternate color rows
            panel.setBackground(colors[(tasks.size() + colorIndex) % colors.length]);
        }

        public JPanel getPanel() { return panel; }
        public String getText() { return textField.getText(); }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ToDoListApp::new);
    }
}
