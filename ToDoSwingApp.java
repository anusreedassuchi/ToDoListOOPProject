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



        
    
