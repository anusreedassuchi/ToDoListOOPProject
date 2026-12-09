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

        JPanel headerPanel = new JPanel(new BorderLayout());
        JLabel titleLabel = new JLabel("My To-Do List");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 22));

        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, dd MMM yyyy"));
        JLabel dateLabel = new JLabel(today);
        dateLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        dateLabel.setForeground(Color.GRAY);

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(dateLabel, BorderLayout.EAST);
        JPanel inputPanel = new JPanel(new BorderLayout(8, 0));
        inputPanel.setBorder(new EmptyBorder(10, 0, 8, 0));

        taskInputField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        taskInputField.setToolTipText("Type a task and press Enter or click Add Task");
        taskInputField.addActionListener(e -> handleAddTask());

        priorityComboBox.setSelectedItem(Priority.MEDIUM);
        priorityComboBox.setFont(new Font("SansSerif", Font.PLAIN, 13));
        priorityComboBox.setToolTipText("Select task priority");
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




        
    
