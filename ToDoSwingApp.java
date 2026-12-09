package miniProjects.todoListApp;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.font.TextAttribute;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Complete Single-File Java Swing To-Do List Application (Full OOP).
 * File Name MUST be: ToDoSwingApp.java
 */
public class ToDoSwingApp extends JFrame {
    private final TaskManager taskManager;
    private final DefaultListModel<Task> listModel;
    private final JList<Task> taskList;

    private final JTextField taskInputField;
    private final JComboBox<Priority> priorityComboBox;

    private final JTextField searchField;
    private final JComboBox<String> filterComboBox;

    private final JLabel statusLabel;

    public ToDoSwingApp() {
        this.taskManager = new TaskManager();
        this.listModel = new DefaultListModel<>();
        this.taskList = new JList<>(listModel);

        this.taskInputField = new JTextField();
        this.priorityComboBox = new JComboBox<>(Priority.values());

        this.searchField = new JTextField();
        this.filterComboBox = new JComboBox<>(new String[]{"All", "Pending", "Completed"});

        this.statusLabel = new JLabel();

        initUI();
        refreshTaskList();
    }

    private void initUI() {
        setTitle("Smart To-Do List — Java Swing");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(680, 560);
        setMinimumSize(new Dimension(560, 440));
        setLocationRelativeTo(null); // Center window on screen

        JPanel rootPanel = new JPanel(new BorderLayout(12, 12));
        rootPanel.setBorder(new EmptyBorder(16, 16, 16, 16));
        setContentPane(rootPanel);

        rootPanel.add(createTopPanel(), BorderLayout.NORTH);
        rootPanel.add(createCenterPanel(), BorderLayout.CENTER);
        rootPanel.add(createBottomPanel(), BorderLayout.SOUTH);
    }

    private JPanel createTopPanel() {
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));

        // 1. Header Row (Title + Today's Date)
        JPanel headerPanel = new JPanel(new BorderLayout());
        JLabel titleLabel = new JLabel("My To-Do List");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 22));

        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, dd MMM yyyy"));
        JLabel dateLabel = new JLabel(today);
        dateLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        dateLabel.setForeground(Color.GRAY);

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(dateLabel, BorderLayout.EAST);

        // 2. Task Input Row (Text Field + Priority + Add Button)
        JPanel inputPanel = new JPanel(new BorderLayout(8, 0));
        inputPanel.setBorder(new EmptyBorder(10, 0, 8, 0));

        taskInputField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        taskInputField.setToolTipText("Type a task and press Enter or click Add Task");
        taskInputField.addActionListener(e -> handleAddTask());

        priorityComboBox.setSelectedItem(Priority.MEDIUM);
        priorityComboBox.setFont(new Font("SansSerif", Font.PLAIN, 13));
        priorityComboBox.setToolTipText("Select task priority");

        JButton addButton = new JButton("+ Add Task");
        addButton.setFont(new Font("SansSerif", Font.BOLD, 13));
        addButton.addActionListener(e -> handleAddTask());

        JPanel rightInputControls = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        rightInputControls.add(new JLabel("Priority:"));
        rightInputControls.add(priorityComboBox);
        rightInputControls.add(addButton);

        inputPanel.add(taskInputField, BorderLayout.CENTER);
        inputPanel.add(rightInputControls, BorderLayout.EAST);

        // 3. Search & Filter Row
        JPanel filterPanel = new JPanel(new BorderLayout(8, 0));
        filterPanel.setBorder(new EmptyBorder(0, 0, 4, 0));

        JPanel searchBoxPanel = new JPanel(new BorderLayout(6, 0));
        searchField.setFont(new Font("SansSerif", Font.PLAIN, 13));
        searchField.setToolTipText("Search tasks...");
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { refreshTaskList(); }
            @Override
            public void removeUpdate(DocumentEvent e) { refreshTaskList(); }
            @Override
            public void changedUpdate(DocumentEvent e) { refreshTaskList(); }
        });
        searchBoxPanel.add(new JLabel("Search:"), BorderLayout.WEST);
        searchBoxPanel.add(searchField, BorderLayout.CENTER);

        JPanel filterControlPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        filterComboBox.setFont(new Font("SansSerif", Font.PLAIN, 13));
        filterComboBox.addActionListener(e -> refreshTaskList());
        filterControlPanel.add(new JLabel("Filter:"));
        filterControlPanel.add(filterComboBox);

        filterPanel.add(searchBoxPanel, BorderLayout.CENTER);
        filterPanel.add(filterControlPanel, BorderLayout.EAST);

        topPanel.add(headerPanel);
        topPanel.add(inputPanel);
        topPanel.add(filterPanel);

        return topPanel;
    }

    private JScrollPane createCenterPanel() {
        taskList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        taskList.setCellRenderer(new TaskCellRenderer());

        // Double-click toggles Done/Undone
        taskList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && taskList.getSelectedIndex() != -1) {
                    handleToggleDone();
                }
            }
        });

        // Delete key deletes selected task
        taskList.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_DELETE && taskList.getSelectedIndex() != -1) {
                    handleDeleteTask();
                }
            }
        });

        return new JScrollPane(taskList);
    }

    private JPanel createBottomPanel() {
        JPanel bottomPanel = new JPanel(new BorderLayout(8, 10));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton toggleButton = new JButton("Mark Done / Undone");
        JButton editButton = new JButton("Edit Task");
        JButton deleteButton = new JButton("Delete Task");
        JButton clearDoneButton = new JButton("Clear Completed");

        toggleButton.addActionListener(e -> handleToggleDone());
        editButton.addActionListener(e -> handleEditTask());
        deleteButton.addActionListener(e -> handleDeleteTask());
        clearDoneButton.addActionListener(e -> handleClearCompleted());

        buttonPanel.add(toggleButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearDoneButton);

        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        statusLabel.setForeground(Color.DARK_GRAY);

        bottomPanel.add(buttonPanel, BorderLayout.NORTH);
        bottomPanel.add(statusLabel, BorderLayout.SOUTH);

        return bottomPanel;
    }
private void handleAddTask() {
        String text = taskInputField.getText();
        Priority selectedPriority = (Priority) priorityComboBox.getSelectedItem();

        try {
            taskManager.addTask(text, selectedPriority);
            taskInputField.setText("");
            taskInputField.requestFocusInWindow();
            refreshTaskList();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Invalid Task",
                    JOptionPane.WARNING_MESSAGE
            );
            taskInputField.requestFocusInWindow();
        }
    }

    private void handleToggleDone() {
        Task selectedTask = taskList.getSelectedValue();
        if (selectedTask == null) {
            showNoSelectionMessage("Please select a task to mark Done/Undone.");
            return;
        }
        taskManager.toggleTask(selectedTask);
        refreshTaskList();
        taskList.setSelectedValue(selectedTask, true);
    }

    private void handleEditTask() {
        Task selectedTask = taskList.getSelectedValue();
        if (selectedTask == null) {
            showNoSelectionMessage("Please select a task to edit.");
            return;
        }

        JTextField editField = new JTextField(selectedTask.getDescription(), 24);
        JComboBox<Priority> editPriorityBox = new JComboBox<>(Priority.values());
        editPriorityBox.setSelectedItem(selectedTask.getPriority());

        JPanel editPanel = new JPanel(new GridLayout(0, 1, 6, 6));
        editPanel.add(new JLabel("Task Description:"));
        editPanel.add(editField);
        editPanel.add(new JLabel("Priority:"));
        editPanel.add(editPriorityBox);

        int result = JOptionPane.showConfirmDialog(
                this,
                editPanel,
                "Edit Task",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result == JOptionPane.OK_OPTION) {
            try {
                taskManager.editTask(
                        selectedTask,
                        editField.getText(),
                        (Priority) editPriorityBox.getSelectedItem()
                );
                refreshTaskList();
                taskList.setSelectedValue(selectedTask, true);
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(
                        this,
                        ex.getMessage(),
                        "Invalid Task",
                        JOptionPane.WARNING_MESSAGE
                );
            }
        }
    }

    private void handleDeleteTask() {
        Task selectedTask = taskList.getSelectedValue();
        if (selectedTask == null) {
            showNoSelectionMessage("Please select a task to delete.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Delete \"" + selectedTask.getDescription() + "\"?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {
            taskManager.deleteTask(selectedTask);
            refreshTaskList();
        }
    }

    private void handleClearCompleted() {
        if (taskManager.getCompletedCount() == 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "There are no completed tasks to clear.",
                    "Info",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Remove all completed tasks?",
                "Clear Completed",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {
            taskManager.clearCompletedTasks();
            refreshTaskList();
        }
    }

    private void showNoSelectionMessage(String message) {
        JOptionPane.showMessageDialog(this, message, "No Task Selected", JOptionPane.INFORMATION_MESSAGE);
    }

    private void refreshTaskList() {
        String filterMode = (String) filterComboBox.getSelectedItem();
        String searchQuery = searchField.getText();
        List<Task> filtered = taskManager.getFilteredTasks(filterMode, searchQuery);

        listModel.clear();
        for (Task task : filtered) {
            listModel.addElement(task);
        }

        statusLabel.setText(String.format(
                "Total: %d  |  Completed: %d  |  Pending: %d  |  Showing: %d   (Double-click to toggle, Del key to delete)",
                taskManager.getTotalCount(),
                taskManager.getCompletedCount(),
                taskManager.getPendingCount(),
                filtered.size()
        ));
    }

    private static class TaskCellRenderer extends JPanel implements ListCellRenderer<Task> {
        private final JLabel statusBadge = new JLabel();
        private final JLabel priorityBadge = new JLabel();
        private final JLabel descriptionLabel = new JLabel();
        private final JLabel timeLabel = new JLabel();
        private final Font normalFont = new Font("SansSerif", Font.PLAIN, 14);

        public TaskCellRenderer() {
            setLayout(new BorderLayout(10, 4));
            setBorder(BorderFactory.createCompoundBorder(
                    new MatteBorder(0, 0, 1, 0, new Color(230, 230, 230)),
                    new EmptyBorder(8, 10, 8, 10)
            ));

            JPanel leftBadges = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
            leftBadges.setOpaque(false);

            statusBadge.setFont(new Font("SansSerif", Font.BOLD, 12));
            priorityBadge.setFont(new Font("SansSerif", Font.BOLD, 11));
            priorityBadge.setOpaque(true);
            priorityBadge.setBorder(new EmptyBorder(2, 6, 2, 6));

            leftBadges.add(statusBadge);
            leftBadges.add(priorityBadge);

            timeLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));

            add(leftBadges, BorderLayout.WEST);
            add(descriptionLabel, BorderLayout.CENTER);
            add(timeLabel, BorderLayout.EAST);
        }

        @Override
        public Component getListCellRendererComponent(
                JList<? extends Task> list, Task task, int index, boolean isSelected, boolean cellHasFocus) {

            statusBadge.setText(task.isDone() ? "[Done]" : "[Todo]");
            priorityBadge.setText(task.getPriority().getLabel().toUpperCase());
            descriptionLabel.setText((index + 1) + ". " + task.getDescription());
            timeLabel.setText(task.getFormattedCreatedAt());

            switch (task.getPriority()) {
                case HIGH:
                    priorityBadge.setBackground(new Color(255, 220, 220));
                    priorityBadge.setForeground(new Color(180, 30, 30));
                    break;
                case MEDIUM:
                    priorityBadge.setBackground(new Color(255, 238, 205));
                    priorityBadge.setForeground(new Color(175, 105, 0));
                    break;
                case LOW:
                    priorityBadge.setBackground(new Color(220, 238, 255));
                    priorityBadge.setForeground(new Color(25, 95, 175));
                    break;
            }
            if (task.isDone()) {
                Map<TextAttribute, Object> attrs = new HashMap<>(normalFont.getAttributes());
                attrs.put(TextAttribute.STRIKETHROUGH, TextAttribute.STRIKETHROUGH_ON);
                descriptionLabel.setFont(normalFont.deriveFont(attrs));
            } else {
                descriptionLabel.setFont(normalFont);
            }

            if (isSelected) {
                setBackground(list.getSelectionBackground());
                descriptionLabel.setForeground(list.getSelectionForeground());
                statusBadge.setForeground(list.getSelectionForeground());
                timeLabel.setForeground(list.getSelectionForeground());
            } else {
                setBackground(list.getBackground());
                if (task.isDone()) {
                    descriptionLabel.setForeground(Color.GRAY);
                    statusBadge.setForeground(new Color(40, 140, 60));
                } else {
                    descriptionLabel.setForeground(new Color(30, 30, 30));
                    statusBadge.setForeground(new Color(90, 90, 90));
                }
                timeLabel.setForeground(Color.GRAY);
            }

            return this;
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(() -> new ToDoSwingApp().setVisible(true));
    }
}

enum Priority {
    HIGH("High"),
    MEDIUM("Medium"),
    LOW("Low");

    private final String label;

    Priority(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}

class Task {
    private static final DateTimeFormatter DISPLAY_FORMAT =
            DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

    private String description;
    private Priority priority;
    private boolean isDone;
    private final LocalDateTime createdAt;

    public Task(String description, Priority priority) {
        this(description, priority, false, LocalDateTime.now());
    }

    public Task(String description, Priority priority, boolean isDone, LocalDateTime createdAt) {
        setDescription(description);
        setPriority(priority);
        this.isDone = isDone;
        this.createdAt = (createdAt != null) ? createdAt : LocalDateTime.now();
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Task description cannot be empty.");
        }
        this.description = description.replaceAll("[\\r\\n]+", " ").trim();
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = (priority != null) ? priority : Priority.MEDIUM;
    }

    public boolean isDone() {
        return isDone;
    }

    public void toggleDone() {
        this.isDone = !this.isDone;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public String getFormattedCreatedAt() {
        return createdAt.format(DISPLAY_FORMAT);
    }

    @Override
    public String toString() {
        String status = isDone ? "[Done]" : "[Undone]";
        return status + " [" + priority.getLabel().toUpperCase() + "] " + description;
    }
}

class TaskStorage {
    private final Path filePath;

    public TaskStorage(String fileName) {
        this.filePath = Paths.get(fileName);
    }

    public void saveTasks(List<Task> tasks) {
        try (BufferedWriter writer = Files.newBufferedWriter(filePath, StandardCharsets.UTF_8)) {
            for (Task task : tasks) {
                String doneFlag = task.isDone() ? "1" : "0";
                String line = String.join("|",
                        doneFlag,
                        task.getPriority().name(),
                        task.getCreatedAt().toString(),
                        task.getDescription()
                );
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Failed to save tasks: " + e.getMessage());
        }
    }
    public List<Task> loadTasks() {
        List<Task> loadedTasks = new ArrayList<>();
        if (!Files.exists(filePath)) {
            return loadedTasks;
        }

        try (BufferedReader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                Task task = parseLine(line);
                if (task != null) {
                    loadedTasks.add(task);
                }
            }
        } catch (IOException e) {
            System.err.println("Failed to load tasks: " + e.getMessage());
        }
        return loadedTasks;
    }

    private Task parseLine(String line) {
        try {
            String[] parts = line.split("\\|", 4);
            if (parts.length < 4) {
                return null;
            }
            boolean isDone = "1".equals(parts[0]);
            Priority priority = Priority.valueOf(parts[1]);
            LocalDateTime createdAt = LocalDateTime.parse(parts[2]);
            String description = parts[3];

            return new Task(description, priority, isDone, createdAt);
        } catch (Exception e) {
            return null;
        }
    }
}
class TaskManager {
    private final List<Task> tasks;
    private final TaskStorage storage;

    public TaskManager() {
        this.storage = new TaskStorage("todo_tasks.txt");
        this.tasks = new ArrayList<>(storage.loadTasks());
    }

    public void addTask(String description, Priority priority) {
        Task newTask = new Task(description, priority);
        tasks.add(newTask);
        save();
    }

    public void editTask(Task task, String newDescription, Priority newPriority) {
        if (task == null) return;
        task.setDescription(newDescription);
        task.setPriority(newPriority);
        save();
    }

    public void toggleTask(Task task) {
        if (task == null) return;
        task.toggleDone();
        save();
    }

    public boolean deleteTask(Task task) {
        if (task == null) return false;
        boolean removed = tasks.remove(task);
        if (removed) {
            save();
        }
        return removed;
    }

    public int clearCompletedTasks() {
        int before = tasks.size();
        tasks.removeIf(Task::isDone);
        int removedCount = before - tasks.size();
        if (removedCount > 0) {
            save();
        }
        return removedCount;
    }

    public List<Task> getFilteredTasks(String filterMode, String searchQuery) {
        String query = (searchQuery == null) ? "" : searchQuery.trim().toLowerCase();
        List<Task> result = new ArrayList<>();

        for (Task task : tasks) {
            boolean matchesFilter;
            if ("Pending".equals(filterMode)) {
                matchesFilter = !task.isDone();
            } else if ("Completed".equals(filterMode)) {
                matchesFilter = task.isDone();
            } else {
                matchesFilter = true;
            }

            boolean matchesSearch = query.isEmpty()
                    || task.getDescription().toLowerCase().contains(query);

            if (matchesFilter && matchesSearch) {
                result.add(task);
            }
        }
        return Collections.unmodifiableList(result);
    }

    public int getTotalCount() {
        return tasks.size();
    }

    public int getCompletedCount() {
        int count = 0;
        for (Task task : tasks) {
            if (task.isDone()) {
                count++;
            }
        }
        return count;
    }

    public int getPendingCount() {
        return getTotalCount() - getCompletedCount();
    }

    private void save() {
        storage.saveTasks(tasks);
    }
}         
            
