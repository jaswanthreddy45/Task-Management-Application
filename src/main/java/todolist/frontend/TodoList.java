package todolist.frontend;

import todolist.backend.Task;
import todolist.backend.QuoteManager;

import javax.swing.*;
import javax.swing.table.*;
import javax.swing.border.*;
import javax.swing.event.TableModelEvent;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Rectangle2D;
import java.util.*;
import java.io.*;
import java.text.SimpleDateFormat;
import java.awt.geom.Arc2D;
import java.util.LinkedHashMap;
import java.util.stream.Collectors;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public class TodoList extends JFrame {
    private JTable taskTable;
    private DefaultTableModel tableModel;
    private JTextField taskInput;
    private JComboBox<String> priorityCombo;
    private JComboBox<String> categoryCombo;
    private JSpinner dateSpinner;
    private JTextArea descriptionArea;
    private JSlider progressSlider;
    private ArrayList<Task> tasks;
    private JLabel statusLabel;
    private JProgressBar progressBar;
    private QuoteManager quoteManager;
    private JLabel quoteLabel;
    private javax.swing.Timer quoteTimer;
    private Color[] quoteColors = {
        new Color(46, 160, 46),   // Green
        new Color(51, 122, 183),  // Blue
        new Color(156, 39, 176),  // Purple
        new Color(230, 74, 25),   // Orange
        new Color(0, 150, 136)    // Teal
    };
    private int currentQuoteColor = 0;
    private JTextArea taskOverview;
    private JPanel pieChartPanel;
    private JPanel rightPanel;
    private boolean analyticsLoading = true;
    private JSpinner customTimeSpinner;
    private JLabel previewLabel;
    private JTextField taskDueDateField;

    public TodoList() {
        super("Todo List Pro");
        tasks = new ArrayList<>();
        quoteManager = new QuoteManager();
        initializeUI();
        loadTasks();
        analyticsLoading = false;
        updateTaskOverview();
        startQuoteUpdater();
        addTableButtonListeners();
        setupTableModelListener();
        
        // Add attractive border to the main frame
        getRootPane().setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(51, 122, 183), 2),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
    }

    private void initializeUI() {
        setLayout(new BorderLayout(10, 10));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1400, 800);

        // Create main components
        createMenuBar();
        
        // Main content panel
        JPanel mainContent = new JPanel(new BorderLayout(10, 10));
        mainContent.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Quote panel at top with caption - much smaller size
        JPanel quotePanel = new JPanel(new BorderLayout(0, 5));  // Reduced vertical gap
        quotePanel.setBorder(BorderFactory.createEmptyBorder(2, 10, 2, 10));  // Minimal padding
        
        // Add TodoList caption with filled background - slightly bigger size
        JPanel captionPanel = new JPanel(new BorderLayout());
        captionPanel.setBackground(new Color(51, 122, 183));
        captionPanel.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));  // More padding for height
        captionPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));  // Increased height
        
        JLabel captionLabel = new JLabel("TodoList", SwingConstants.CENTER);
        captionLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));  // Slightly bigger font
        captionLabel.setForeground(Color.WHITE);
        captionPanel.add(captionLabel, BorderLayout.CENTER);
        
        quotePanel.add(captionPanel, BorderLayout.NORTH);
        
        // Style the quote label
        quoteLabel = new JLabel("Loading quote...", SwingConstants.CENTER);
        quoteLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));  // Made quotes bold
        quoteLabel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1, true),
            BorderFactory.createEmptyBorder(20, 25, 20, 25)
        ));
        quoteLabel.setOpaque(true);
        quoteLabel.setBackground(Color.WHITE);
        
        // Add gradient background to quote panel
        quotePanel.setOpaque(true);
        quotePanel.setBackground(new Color(248, 249, 250));  // Light gray background
        
        quotePanel.add(quoteLabel, BorderLayout.CENTER);
        mainContent.add(quotePanel, BorderLayout.NORTH);
        
        // Create main split pane for left and right sections
        JSplitPane mainSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        mainSplit.setBorder(null);
        mainSplit.setDividerLocation(350);  // Width of left panel
        
        // Left panel - Task input form
        JPanel leftPanel = createTaskPanel();
        mainSplit.setLeftComponent(leftPanel);
        
        // Create right split pane for task list and overview
        JSplitPane rightSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        rightSplit.setBorder(null);
        rightSplit.setDividerLocation(600);  // Width of task list panel
        
        // Middle panel - Task table
        JPanel middlePanel = new JPanel(new BorderLayout(5, 5));
        middlePanel.add(createTablePanel(), BorderLayout.CENTER);
        middlePanel.add(createStatusPanel(), BorderLayout.SOUTH);
        rightSplit.setLeftComponent(middlePanel);
        
        // Right panel - Task overview
        rightPanel = new JPanel(new BorderLayout(5, 5));
        rightPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(51, 122, 183), 2, true),
                "Task Analytics Dashboard",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 14)
            ),
            BorderFactory.createEmptyBorder(20, 15, 15, 15)
        ));
        rightPanel.setBackground(new Color(248, 249, 250));

        // Create a panel for statistics
        JPanel statsPanel = new JPanel(new GridLayout(3, 1, 5, 10));
        statsPanel.setOpaque(false);
        
        // Task completion stats panel
        JPanel completionPanel = createStatsPanel("Total Tasks Completed", new Color(40, 167, 69));
        statsPanel.add(completionPanel);
        
        // Priority stats panel
        JPanel priorityPanel = createStatsPanel("Priority Distribution", new Color(255, 193, 7));
        statsPanel.add(priorityPanel);
        
        // Category stats panel
        JPanel categoryPanel = createStatsPanel("Category Distribution", new Color(51, 122, 183));
        statsPanel.add(categoryPanel);
        
        // Create pie chart panel
        pieChartPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                drawPieCharts(g2d);
            }
        };
        pieChartPanel.setPreferredSize(new Dimension(300, 300));
        pieChartPanel.setBackground(Color.WHITE);
        pieChartPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        // Add components to right panel
        rightPanel.add(statsPanel, BorderLayout.NORTH);
        rightPanel.add(pieChartPanel, BorderLayout.CENTER);
        
        rightSplit.setRightComponent(rightPanel);
        mainSplit.setRightComponent(rightSplit);
        
        mainContent.add(mainSplit, BorderLayout.CENTER);
        add(mainContent);
        setLocationRelativeTo(null);
    }

    private void addTableButtonListeners() {
        taskTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int column = taskTable.columnAtPoint(e.getPoint());
                int row = taskTable.rowAtPoint(e.getPoint());
                
                if (column == 5 && row >= 0) {  // Actions column
                    Rectangle cellRect = taskTable.getCellRect(row, column, false);
                    Point clickPoint = e.getPoint();
                    int relativeX = clickPoint.x - cellRect.x;
                    
                    // Calculate button positions based on FlowLayout
                    int buttonWidth = 80;
                    int buttonSpacing = 10;
                    int startX = (cellRect.width - (2 * buttonWidth + buttonSpacing)) / 2;
                    
                    // Edit button region
                    if (relativeX >= startX && relativeX < startX + buttonWidth) {
                        editTask(row);
                    }
                    // Delete button region
                    else if (relativeX >= startX + buttonWidth + buttonSpacing && 
                             relativeX < startX + 2 * buttonWidth + buttonSpacing) {
                        deleteTask(row);
                    }
                }
            }
        });
    }

    private JPanel createTaskPanel() {
        JPanel taskPanel = new JPanel(new BorderLayout(5, 5));  // Reduced spacing
        taskPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(51, 122, 183), 2, true),
                "Task Management",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 14)
            ),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)  // Reduced padding
        ));
        taskPanel.setBackground(new Color(248, 249, 250));

        // Create form panel with improved layout
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new GridBagLayout());
        formPanel.setOpaque(false);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);  // Reduced spacing
        gbc.weightx = 1.0;
        gbc.gridwidth = GridBagConstraints.REMAINDER;

        // Task Title with improved styling
        JPanel titlePanel = new JPanel(new BorderLayout(5, 0));
        titlePanel.setOpaque(false);
        JLabel titleLabel = new JLabel("Task Title");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        titlePanel.add(titleLabel, BorderLayout.NORTH);
        taskInput = createStyledTextField(30);
        taskInput.setPreferredSize(new Dimension(300, 35));
        titlePanel.add(taskInput, BorderLayout.CENTER);
        formPanel.add(titlePanel, gbc);

        // Priority and Category in a single row with reduced spacing
        JPanel priorityCategoryPanel = new JPanel(new GridLayout(1, 2, 5, 0));  // Reduced gap
        priorityCategoryPanel.setOpaque(false);
        
        // Priority panel
        JPanel priorityPanel = new JPanel(new BorderLayout(5, 0));
        priorityPanel.setOpaque(false);
        JLabel priorityLabel = new JLabel("Priority Level");
        priorityLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        priorityPanel.add(priorityLabel, BorderLayout.NORTH);
        priorityCombo = createPriorityComboBox();
        priorityCombo.setPreferredSize(new Dimension(140, 35));
        priorityPanel.add(priorityCombo, BorderLayout.CENTER);
        
        // Category panel
        JPanel categoryPanel = new JPanel(new BorderLayout(5, 0));
        categoryPanel.setOpaque(false);
        JLabel categoryLabel = new JLabel("Category");
        categoryLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        categoryPanel.add(categoryLabel, BorderLayout.NORTH);
        categoryCombo = createCategoryComboBox();
        categoryCombo.setPreferredSize(new Dimension(140, 35));
        categoryPanel.add(categoryCombo, BorderLayout.CENTER);
        
        priorityCategoryPanel.add(priorityPanel);
        priorityCategoryPanel.add(categoryPanel);
        formPanel.add(priorityCategoryPanel, gbc);

        // Due Date with improved visibility
        JPanel datePanel = new JPanel(new BorderLayout(5, 0));
        datePanel.setOpaque(false);
        JLabel dateLabel = new JLabel("Due Date");
        dateLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        datePanel.add(dateLabel, BorderLayout.NORTH);
        
        // Create a more visible date picker panel
        JPanel datePickerPanel = createDatePickerWithCalendar();
        datePickerPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(51, 122, 183), 1),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        datePickerPanel.setBackground(Color.WHITE);
        datePanel.add(datePickerPanel, BorderLayout.CENTER);
        formPanel.add(datePanel, gbc);

        // Description with reduced spacing
        JPanel descPanel = new JPanel(new BorderLayout(5, 0));
        descPanel.setOpaque(false);
        JLabel descLabel = new JLabel("Description");
        descLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        descPanel.add(descLabel, BorderLayout.NORTH);
        descPanel.add(createDescriptionArea(), BorderLayout.CENTER);
        formPanel.add(descPanel, gbc);

        // Add button panel with reduced spacing
        gbc.insets = new Insets(10, 5, 5, 5);  // Reduced top spacing
        JPanel buttonPanel = createButtonPanel();
        formPanel.add(buttonPanel, gbc);

        taskPanel.add(formPanel, BorderLayout.CENTER);
        return taskPanel;
    }

    private void addFormField(JPanel panel, String labelText, JComponent field, GridBagConstraints gbc) {
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        gbc.insets = new Insets(5, 5, 2, 5);
        gbc.weighty = 0;
        panel.add(label, gbc);

        gbc.insets = new Insets(2, 5, 10, 5);
        panel.add(field, gbc);
    }

    private JComboBox<String> createPriorityComboBox() {
        JComboBox<String> combo = new JComboBox<>(new String[]{"High", "Medium", "Low"});
        stylePriorityComboBox(combo);
        return combo;
    }

    private JComboBox<String> createCategoryComboBox() {
        JComboBox<String> combo = new JComboBox<>(new String[]{"Work", "Personal", "Shopping", "Other"});
        styleComboBox(combo);
        return combo;
    }

    private JScrollPane createDescriptionArea() {
        descriptionArea = new JTextArea(6, 30);
        descriptionArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setBackground(Color.WHITE);
        
        // Add placeholder text
        descriptionArea.putClientProperty("JTextArea.placeholderText", "Enter task description here...");
        
        // Custom styling for the text area
        descriptionArea.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(8, 8, 8, 8)
        ));
        
        // Add focus listener for placeholder effect
        descriptionArea.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (descriptionArea.getText().equals("Enter task description here...")) {
                    descriptionArea.setText("");
                    descriptionArea.setForeground(Color.BLACK);
                }
            }
            
            @Override
            public void focusLost(FocusEvent e) {
                if (descriptionArea.getText().isEmpty()) {
                    descriptionArea.setForeground(Color.GRAY);
                    descriptionArea.setText("Enter task description here...");
                }
            }
        });
        
        // Set initial placeholder
        descriptionArea.setForeground(Color.GRAY);
        descriptionArea.setText("Enter task description here...");
        
        JScrollPane scrollPane = new JScrollPane(descriptionArea);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        return scrollPane;
    }

    private JPanel createDatePickerWithCalendar() {
        JPanel datePanel = new JPanel(new BorderLayout(5, 5));
        datePanel.setOpaque(false);

        // Create separate date and time panels
        JPanel dateTimePanel = new JPanel(new BorderLayout(10, 0));
        dateTimePanel.setOpaque(false);

        // Date panel with calendar
        JPanel dateInputPanel = new JPanel(new BorderLayout(0, 0));  // Removed spacing
        dateInputPanel.setOpaque(false);
        
        // Initialize dateSpinner
        SpinnerDateModel dateModel = new SpinnerDateModel();
        dateSpinner = new JSpinner(dateModel);
        dateSpinner.setEditor(new JSpinner.DateEditor(dateSpinner, "dd MMM yyyy"));
        dateSpinner.setValue(new Date());
        dateSpinner.setFont(new Font("Segoe UI", Font.BOLD, 14));
        dateSpinner.setPreferredSize(new Dimension(150, 35));
        dateSpinner.setBackground(Color.WHITE);
        dateSpinner.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(51, 122, 183), 1),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));

        // Create a text field for date display
        taskDueDateField = new JTextField(new SimpleDateFormat("dd MMM yyyy").format(new Date()));
        taskDueDateField.setFont(new Font("Segoe UI", Font.BOLD, 14));
        taskDueDateField.setPreferredSize(new Dimension(150, 35));
        taskDueDateField.setBackground(Color.WHITE);
        taskDueDateField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(51, 122, 183), 1),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        taskDueDateField.setEditable(false);

        // Simple calendar button with blue colors
        JButton calendarBtn = new JButton("Cal") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Blue background
                if (getModel().isPressed()) {
                    g2d.setColor(new Color(41, 102, 153)); // Darker blue when pressed
                } else if (getModel().isRollover()) {
                    g2d.setColor(new Color(100, 181, 246)); // Medium blue on hover
                } else {
                    g2d.setColor(new Color(51, 122, 183)); // Blue
                }
                g2d.fillRect(0, 0, getWidth(), getHeight());
                
                // Blue border
                g2d.setColor(new Color(41, 102, 153)); // Dark blue border
                g2d.drawRect(0, 0, getWidth() - 1, getHeight() - 1);
                
                // Draw text in white
                g2d.setColor(Color.WHITE);
                g2d.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                FontMetrics fm = g2d.getFontMetrics();
                
                // Draw "Cal" text
                String text = "Cal";
                int textX = (getWidth() - fm.stringWidth(text)) / 2;
                int textY = ((getHeight() - fm.getHeight()) / 2) + fm.getAscent();
                g2d.drawString(text, textX, textY);
            }
        };
        calendarBtn.setPreferredSize(new Dimension(70, 35));
        calendarBtn.setFocusPainted(false);
        calendarBtn.setBorderPainted(false);
        calendarBtn.setContentAreaFilled(false);
        calendarBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        calendarBtn.addActionListener(e -> {
            showCalendarPopup(taskDueDateField);
            // Update the dateSpinner to match the selected date
            try {
                SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy");
                Date selectedDate = dateFormat.parse(taskDueDateField.getText());
                dateSpinner.setValue(selectedDate);
            } catch (Exception ex) {
                // If parsing fails, keep the current date
            }
        });

        dateInputPanel.add(taskDueDateField, BorderLayout.CENTER);
        dateInputPanel.add(calendarBtn, BorderLayout.EAST);

        // Time panel
        JPanel timePanel = new JPanel(new BorderLayout(5, 0));
        timePanel.setOpaque(false);
        
        JTextField timeField = new JTextField();
        timeField.setFont(new Font("Segoe UI", Font.BOLD, 14));
        timeField.setPreferredSize(new Dimension(100, 35));  // Increased width for AM/PM
        timeField.setBackground(Color.WHITE);
        timeField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(51, 122, 183), 1),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        
        // Set default time to current time with AM/PM
        Calendar now = Calendar.getInstance();
        int hour = now.get(Calendar.HOUR);
        if (hour == 0) hour = 12;  // Convert 0 to 12 for 12-hour format
        String amPm = now.get(Calendar.AM_PM) == Calendar.AM ? "AM" : "PM";
        timeField.setText(String.format("%d:%02d %s", hour, now.get(Calendar.MINUTE), amPm));
        
        // Add input validation for time format with AM/PM
        timeField.getDocument().addDocumentListener(new DocumentListener() {
            public void changedUpdate(DocumentEvent e) { validateTime(); }
            public void removeUpdate(DocumentEvent e) { validateTime(); }
            public void insertUpdate(DocumentEvent e) { validateTime(); }
            
            private void validateTime() {
                String time = timeField.getText();
                if (!time.matches("^(0?[1-9]|1[0-2]):[0-5][0-9]\\s?(AM|PM|am|pm)$")) {
                    timeField.setForeground(Color.RED);
                } else {
                    timeField.setForeground(new Color(51, 122, 183));
                }
            }
        });

        timePanel.add(timeField, BorderLayout.CENTER);

        // Add date and time panels to main panel
        dateTimePanel.add(dateInputPanel, BorderLayout.CENTER);
        dateTimePanel.add(timePanel, BorderLayout.EAST);
        datePanel.add(dateTimePanel, BorderLayout.CENTER);

        // Add reminder panel
        JPanel reminderPanel = createReminderPanel();
        datePanel.add(reminderPanel, BorderLayout.SOUTH);

        return datePanel;
    }

    private void showCalendarPopup(JTextField dateField) {
        // Check if this is the task management calendar (not task list)
        boolean isTaskManagement = dateField == taskDueDateField;
        
        JWindow popup = new JWindow();
        JPanel calendarPanel = new JPanel(new BorderLayout());
        calendarPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(51, 122, 183), 2, true),
            BorderFactory.createEmptyBorder(18, 18, 18, 18)
        ));
        calendarPanel.setBackground(new Color(245, 248, 255));

        // Get current date from the date field
        Calendar calendar = Calendar.getInstance();
        try {
            SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy");
            Date currentDate = dateFormat.parse(dateField.getText());
            calendar.setTime(currentDate);
        } catch (Exception e) {
            calendar.setTime(new Date());
        }

        // Create month/year selection panel
        JPanel headerPanel = new JPanel(new BorderLayout(16, 0));
        headerPanel.setBackground(new Color(51, 122, 183));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JButton prevMonth = new JButton("<");
        JButton nextMonth = new JButton(">");
        prevMonth.setPreferredSize(new Dimension(40, 40));
        nextMonth.setPreferredSize(new Dimension(40, 40));
        prevMonth.setBackground(new Color(41, 102, 153));
        nextMonth.setBackground(new Color(41, 102, 153));
        prevMonth.setForeground(Color.WHITE);
        nextMonth.setForeground(Color.WHITE);
        prevMonth.setFocusPainted(false);
        nextMonth.setFocusPainted(false);
        prevMonth.setBorderPainted(false);
        nextMonth.setBorderPainted(false);
        prevMonth.setCursor(new Cursor(Cursor.HAND_CURSOR));
        nextMonth.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JLabel monthLabel = new JLabel(new SimpleDateFormat("MMMM yyyy").format(calendar.getTime()));
        monthLabel.setHorizontalAlignment(JLabel.CENTER);
        monthLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        monthLabel.setForeground(Color.WHITE);

        headerPanel.add(prevMonth, BorderLayout.WEST);
        headerPanel.add(monthLabel, BorderLayout.CENTER);
        headerPanel.add(nextMonth, BorderLayout.EAST);

        // Create days panel with modern styling
        JPanel daysPanel = new JPanel(new GridLayout(7, 7, 4, 4));
        daysPanel.setBackground(new Color(245, 248, 255));
        daysPanel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        
        // Add day labels with modern styling
        String[] dayNames = {"Su", "Mo", "Tu", "We", "Th", "Fr", "Sa"};
        for (String day : dayNames) {
            JLabel dayLabel = new JLabel(day, JLabel.CENTER);
            dayLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
            dayLabel.setForeground(new Color(51, 122, 183));
            dayLabel.setOpaque(true);
            dayLabel.setBackground(new Color(230, 240, 255));
            dayLabel.setBorder(BorderFactory.createEmptyBorder());
            daysPanel.add(dayLabel);
        }

        // Add day buttons with modern styling
        Calendar temp = (Calendar) calendar.clone();
        temp.set(Calendar.DAY_OF_MONTH, 1);
        int firstDay = temp.get(Calendar.DAY_OF_WEEK) - 1;
        int daysInMonth = temp.getActualMaximum(Calendar.DAY_OF_MONTH);

        for (int i = 0; i < firstDay; i++) {
            daysPanel.add(new JLabel());
        }

        for (int i = 1; i <= daysInMonth; i++) {
            final int dayNum = i;
            JButton dayButton = new JButton(String.valueOf(dayNum)) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2d = (Graphics2D) g;
                    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    if (getModel().isPressed()) {
                        g2d.setColor(new Color(41, 102, 153));
                    } else if (getModel().isRollover()) {
                        g2d.setColor(new Color(100, 181, 246));
                    } else if (dayNum == calendar.get(Calendar.DAY_OF_MONTH)) {
                        g2d.setColor(new Color(51, 122, 183));
                    } else {
                        g2d.setColor(Color.WHITE);
                    }
                    g2d.fillRect(0, 0, getWidth(), getHeight());
                    g2d.setColor(dayNum == calendar.get(Calendar.DAY_OF_MONTH) ? Color.WHITE : new Color(51, 122, 183));
                    g2d.setFont(new Font("Segoe UI", Font.BOLD, 14));
                    FontMetrics fm = g2d.getFontMetrics();
                    String text = getText();
                    int x = (getWidth() - fm.stringWidth(text)) / 2;
                    int y = ((getHeight() - fm.getHeight()) / 2) + fm.getAscent();
                    g2d.drawString(text, x, y);
                }
            };
            dayButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
            dayButton.setBackground(Color.WHITE);
            dayButton.setForeground(new Color(51, 122, 183));
            dayButton.setBorder(BorderFactory.createEmptyBorder());
            dayButton.setFocusPainted(false);
            dayButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
            if (dayNum == calendar.get(Calendar.DAY_OF_MONTH)) {
                dayButton.setBackground(new Color(51, 122, 183));
                dayButton.setForeground(Color.WHITE);
            }
            dayButton.addActionListener(e -> {
                calendar.set(Calendar.DAY_OF_MONTH, dayNum);
                String formattedDate = new SimpleDateFormat("dd MMM yyyy").format(calendar.getTime());
                dateField.setText(formattedDate);
                
                // Update the date in the task list if this is the task management calendar
                if (isTaskManagement) {
                    // Update the dateSpinner
                    dateSpinner.setValue(calendar.getTime());
                    
                    // Update the task list's due date column
                    int selectedRow = taskTable.getSelectedRow();
                    if (selectedRow >= 0) {
                        tableModel.setValueAt(formattedDate, selectedRow, 4);
                        // Update the task's due date
                        tasks.get(selectedRow).setDueDate(calendar.getTime());
                        saveTasks();
                    }
                } else {
                    updateDateSpecificStats(calendar.getTime());
                }
                popup.dispose();
            });
            daysPanel.add(dayButton);
        }

        prevMonth.addActionListener(e -> {
            calendar.add(Calendar.MONTH, -1);
            monthLabel.setText(new SimpleDateFormat("MMMM yyyy").format(calendar.getTime()));
            updateCalendarDays(daysPanel, calendar, popup, dateField, isTaskManagement);
        });

        nextMonth.addActionListener(e -> {
            calendar.add(Calendar.MONTH, 1);
            monthLabel.setText(new SimpleDateFormat("MMMM yyyy").format(calendar.getTime()));
            updateCalendarDays(daysPanel, calendar, popup, dateField, isTaskManagement);
        });

        calendarPanel.add(headerPanel, BorderLayout.NORTH);
        calendarPanel.add(daysPanel, BorderLayout.CENTER);

        popup.setContentPane(calendarPanel);
        popup.pack();

        // Position popup above the date field
        Point buttonLocation = dateField.getLocationOnScreen();
        popup.setLocation(buttonLocation.x,
                         buttonLocation.y - popup.getHeight());

        // Add mouse listener to close popup when clicking outside
        Toolkit.getDefaultToolkit().addAWTEventListener(new AWTEventListener() {
            public void eventDispatched(AWTEvent event) {
                if (event instanceof MouseEvent) {
                    MouseEvent me = (MouseEvent) event;
                    if (me.getID() == MouseEvent.MOUSE_PRESSED) {
                        if (!popup.getBounds().contains(me.getLocationOnScreen())) {
                            popup.dispose();
                            Toolkit.getDefaultToolkit().removeAWTEventListener(this);
                        }
                    }
                }
            }
        }, AWTEvent.MOUSE_EVENT_MASK);

        popup.setVisible(true);
    }

    private void updateCalendarDays(JPanel daysPanel, Calendar calendar, JWindow popup, JTextField dateField, boolean isTaskManagement) {
        daysPanel.removeAll();
        
        // Add day labels
        String[] dayNames = {"Su", "Mo", "Tu", "We", "Th", "Fr", "Sa"};
        for (String day : dayNames) {
            JLabel dayLabel = new JLabel(day, JLabel.CENTER);
            dayLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
            dayLabel.setForeground(new Color(51, 122, 183));
            dayLabel.setOpaque(true);
            dayLabel.setBackground(new Color(230, 240, 255));
            dayLabel.setBorder(BorderFactory.createEmptyBorder());
            daysPanel.add(dayLabel);
        }

        // Add empty labels for days before the first day of the month
        Calendar temp = (Calendar) calendar.clone();
        temp.set(Calendar.DAY_OF_MONTH, 1);
        int firstDay = temp.get(Calendar.DAY_OF_WEEK) - 1;
        int daysInMonth = temp.getActualMaximum(Calendar.DAY_OF_MONTH);

        for (int i = 0; i < firstDay; i++) {
            daysPanel.add(new JLabel());
        }

        // Add day buttons
        for (int i = 1; i <= daysInMonth; i++) {
            final int dayNum = i;
            JButton dayButton = new JButton(String.valueOf(dayNum)) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2d = (Graphics2D) g;
                    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    if (getModel().isPressed()) {
                        g2d.setColor(new Color(41, 102, 153));
                    } else if (getModel().isRollover()) {
                        g2d.setColor(new Color(100, 181, 246));
                    } else if (dayNum == calendar.get(Calendar.DAY_OF_MONTH)) {
                        g2d.setColor(new Color(51, 122, 183));
                    } else {
                        g2d.setColor(Color.WHITE);
                    }
                    g2d.fillRect(0, 0, getWidth(), getHeight());
                    g2d.setColor(dayNum == calendar.get(Calendar.DAY_OF_MONTH) ? Color.WHITE : new Color(51, 122, 183));
                    g2d.setFont(new Font("Segoe UI", Font.BOLD, 14));
                    FontMetrics fm = g2d.getFontMetrics();
                    String text = getText();
                    int x = (getWidth() - fm.stringWidth(text)) / 2;
                    int y = ((getHeight() - fm.getHeight()) / 2) + fm.getAscent();
                    g2d.drawString(text, x, y);
                }
            };
            dayButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
            dayButton.setBackground(Color.WHITE);
            dayButton.setForeground(new Color(51, 122, 183));
            dayButton.setBorder(BorderFactory.createEmptyBorder());
            dayButton.setFocusPainted(false);
            dayButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
            
            // Set the current day's button appearance
            if (dayNum == calendar.get(Calendar.DAY_OF_MONTH)) {
                dayButton.setBackground(new Color(51, 122, 183));
                dayButton.setForeground(Color.WHITE);
            }
            
            dayButton.addActionListener(e -> {
                calendar.set(Calendar.DAY_OF_MONTH, dayNum);
                dateField.setText(new SimpleDateFormat("dd MMM yyyy").format(calendar.getTime()));
                if (!isTaskManagement) {
                    updateDateSpecificStats(calendar.getTime());
                }
                popup.dispose();
            });
            daysPanel.add(dayButton);
        }
        
        daysPanel.revalidate();
        daysPanel.repaint();
    }

    private void stylePriorityComboBox(JComboBox<String> comboBox) {
        comboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, 
                    int index, boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(
                    list, value, index, isSelected, cellHasFocus);
                label.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                
                if (value != null) {
                    switch (value.toString()) {
                        case "High":
                            label.setForeground(new Color(220, 53, 69));
                            break;
                        case "Medium":
                            label.setForeground(new Color(255, 193, 7));
                            break;
                        case "Low":
                            label.setForeground(new Color(40, 167, 69));
                            break;
                    }
                }
                return label;
            }
        });
        styleComboBox(comboBox);
    }

    private void styleComboBox(JComboBox<?> comboBox) {
        comboBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        comboBox.setBackground(Color.WHITE);
        comboBox.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
    }

    private JPanel createButtonPanel() {
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.X_AXIS));
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0)); // More space above
        buttonPanel.add(Box.createHorizontalGlue());
        JButton addButton = createStyledButton("Add Task", new Color(40, 167, 69));
        addButton.setPreferredSize(new Dimension(170, 50));
        addButton.setFont(new Font("Segoe UI", Font.BOLD, 16));
        addButton.addActionListener(e -> addTask());
        buttonPanel.add(addButton);
        buttonPanel.add(Box.createRigidArea(new Dimension(30, 0)));
        JButton clearButton = createStyledButton("Clear Form", new Color(108, 117, 125));
        clearButton.setPreferredSize(new Dimension(170, 50));
        clearButton.setFont(new Font("Segoe UI", Font.BOLD, 16));
        clearButton.addActionListener(e -> clearInputFields());
        buttonPanel.add(clearButton);
        buttonPanel.add(Box.createHorizontalGlue());
        return buttonPanel;
    }

    private JButton createStyledButton(String text, Color baseColor) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Enhanced button styling
                if (getModel().isPressed()) {
                    g2d.setColor(baseColor.darker().darker());
                } else if (getModel().isRollover()) {
                    g2d.setColor(baseColor.brighter());
                } else {
                    g2d.setColor(baseColor);
                }
                
                // Draw rounded rectangle with shadow
                g2d.fillRoundRect(2, 2, getWidth() - 4, getHeight() - 4, 10, 10);
                
                // Add highlight effect
                GradientPaint gp = new GradientPaint(
                    0, 0, new Color(255, 255, 255, 80),
                    0, getHeight()/2, new Color(255, 255, 255, 0)
                );
                g2d.setPaint(gp);
                g2d.fillRoundRect(2, 2, getWidth() - 4, getHeight()/2, 10, 10);
                
                // Draw border
                g2d.setColor(baseColor.darker());
                g2d.setStroke(new BasicStroke(1.5f));
                g2d.drawRoundRect(2, 2, getWidth() - 4, getHeight() - 4, 10, 10);
                
                // Draw text with shadow
                FontMetrics fm = g2d.getFontMetrics();
                Rectangle2D r = fm.getStringBounds(getText(), g2d);
                int x = (getWidth() - (int) r.getWidth()) / 2;
                int y = (getHeight() - (int) r.getHeight()) / 2 + fm.getAscent();
                
                // Draw text shadow
                g2d.setColor(new Color(0, 0, 0, 50));
                g2d.drawString(getText(), x + 1, y + 1);
                
                // Draw text
                g2d.setColor(Color.WHITE);
                g2d.drawString(getText(), x, y);
            }
        };
        
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Add hover effect
        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                button.setCursor(new Cursor(Cursor.HAND_CURSOR));
            }
            public void mouseExited(MouseEvent e) {
                button.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
            }
        });
        
        return button;
    }

    private JTextField createStyledTextField(int columns) {
        JTextField field = new JTextField(columns);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        field.setBackground(Color.WHITE);
        return field;
    }

    private JPanel createTablePanel() {
        JPanel tablePanel = new JPanel(new BorderLayout(5, 5));
        tablePanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(51, 122, 183), 2, true),
                "Task List",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 14)
            ),
            BorderFactory.createEmptyBorder(20, 15, 15, 15)
        ));
        tablePanel.setBackground(new Color(248, 249, 250));

        String[] columns = {"Complete", "Task", "Priority", "Category", "Due Date", "Actions"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public Class<?> getColumnClass(int column) {
                if (column == 0) return Boolean.class;
                if (column == 5) return JPanel.class;
                return String.class;
            }
            
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 0;
            }
        };

        taskTable = new JTable(tableModel);
        taskTable.setRowHeight(50);
        taskTable.setShowGrid(true);
        taskTable.setGridColor(new Color(230, 230, 230));
        taskTable.setBackground(Color.WHITE);
        taskTable.setSelectionBackground(new Color(232, 242, 254));
        taskTable.setSelectionForeground(new Color(33, 37, 41));
        taskTable.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        taskTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        // Enhanced header styling
        JTableHeader header = taskTable.getTableHeader();
        header.setBackground(new Color(47, 79, 79));
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));
        header.setBorder(BorderFactory.createLineBorder(new Color(47, 79, 79)));
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 40));

        // Set optimal column widths
        TableColumnModel columnModel = taskTable.getColumnModel();
        columnModel.getColumn(0).setPreferredWidth(80);     // Complete
        columnModel.getColumn(1).setPreferredWidth(250);    // Task
        columnModel.getColumn(2).setPreferredWidth(100);    // Priority
        columnModel.getColumn(3).setPreferredWidth(100);    // Category
        columnModel.getColumn(4).setPreferredWidth(150);    // Due Date
        columnModel.getColumn(5).setMinWidth(200);          // Actions - Fixed minimum width
        columnModel.getColumn(5).setMaxWidth(200);          // Actions - Fixed maximum width

        // Custom header renderer for better visibility
        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(table, value,
                    isSelected, hasFocus, row, column);
                label.setBackground(new Color(47, 79, 79));
                label.setForeground(Color.WHITE);
                label.setFont(new Font("Segoe UI", Font.BOLD, 14));
                label.setHorizontalAlignment(JLabel.CENTER);
                label.setBorder(BorderFactory.createEmptyBorder(8, 4, 8, 4));
                return label;
            }
        };
        
        // Apply the header renderer to all columns
        for (int i = 0; i < taskTable.getColumnCount(); i++) {
            taskTable.getColumnModel().getColumn(i).setHeaderRenderer(headerRenderer);
        }

        // Priority column with color coding
        columnModel.getColumn(2).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(table, value,
                    isSelected, hasFocus, row, column);
                label.setHorizontalAlignment(JLabel.CENTER);
                if (value != null) {
                    switch (value.toString()) {
                        case "High":
                            label.setForeground(new Color(220, 53, 69));
                            break;
                        case "Medium":
                            label.setForeground(new Color(255, 193, 7));
                            break;
                        case "Low":
                            label.setForeground(new Color(40, 167, 69));
                            break;
                    }
                }
                return label;
            }
        });

        // Actions column with proper button styling
        columnModel.getColumn(5).setCellRenderer(new TableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
                panel.setBackground(isSelected ? table.getSelectionBackground() : table.getBackground());

                // Edit button
                JButton editBtn = createTableButton("Edit", new Color(255, 193, 7));
                
                // Delete button
                JButton deleteBtn = createTableButton("Delete", new Color(220, 53, 69));

                panel.add(editBtn);
                panel.add(deleteBtn);

                return panel;
            }
        });

        // Create a custom scroll pane
        JScrollPane scrollPane = new JScrollPane(taskTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(Color.WHITE);
        
        tablePanel.add(scrollPane, BorderLayout.CENTER);
        return tablePanel;
    }

    // Helper method for improved completed/pending stats
    private void updateCompletedPendingStatsForDate(Date selectedDate, JLabel completedLabel, JLabel pendingLabel) {
        int completed = 0;
        int pending = 0;
        Calendar selectedCal = Calendar.getInstance();
        selectedCal.setTime(selectedDate);
        selectedCal.set(Calendar.HOUR_OF_DAY, 0);
        selectedCal.set(Calendar.MINUTE, 0);
        selectedCal.set(Calendar.SECOND, 0);
        selectedCal.set(Calendar.MILLISECOND, 0);
        for (Task task : tasks) {
            Calendar taskDate = Calendar.getInstance();
            taskDate.setTime(task.getDueDate());
            taskDate.set(Calendar.HOUR_OF_DAY, 0);
            taskDate.set(Calendar.MINUTE, 0);
            taskDate.set(Calendar.SECOND, 0);
            taskDate.set(Calendar.MILLISECOND, 0);
            if (taskDate.equals(selectedCal)) {
                if (task.isComplete()) completed++;
                else pending++;
            }
        }
        completedLabel.setText("✔ Completed: " + completed);
        pendingLabel.setText("✗ Pending: " + pending);
    }

    private JButton createTableButton(String text, Color baseColor) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Draw background
                g2d.setColor(baseColor);
                g2d.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                
                // Draw border
                g2d.setColor(baseColor.darker());
                g2d.setStroke(new BasicStroke(1.5f));
                g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                
                // Draw text
                g2d.setColor(Color.WHITE);
                g2d.setFont(new Font("Segoe UI", Font.BOLD, 12));
                FontMetrics fm = g2d.getFontMetrics();
                int textX = (getWidth() - fm.stringWidth(text)) / 2;
                int textY = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2d.drawString(text, textX, textY);
            }
        };
        button.setPreferredSize(new Dimension(80, 30));
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        return button;
    }

    private JPanel createStatusPanel() {
        JPanel statusPanel = new JPanel(new BorderLayout(20, 0));
        statusPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        
        // Left panel for date selection and stats
        JPanel leftPanel = new JPanel();
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.setOpaque(false);
        
        // Date selection panel
        JPanel datePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));  // Removed spacing
        datePanel.setOpaque(false);
        
        JLabel dateLabel = new JLabel("Select Date:");
        dateLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        datePanel.add(dateLabel);
        
        // Replace JLabel with JTextField for date display in the task list section
        JTextField dateField = new JTextField(new SimpleDateFormat("dd MMM yyyy").format(new Date()));
        dateField.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        dateField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(51, 122, 183), 1),
            BorderFactory.createEmptyBorder(2, 10, 2, 10)
        ));
        dateField.setBackground(Color.WHITE);
        dateField.setOpaque(true);
        dateField.setPreferredSize(new Dimension(150, 25));
        dateField.setEditable(false);
        datePanel.add(dateField);
        
        JButton calendarBtn = new JButton("Cal") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                if (getModel().isPressed()) {
                    g2d.setColor(new Color(41, 102, 153));
                } else if (getModel().isRollover()) {
                    g2d.setColor(new Color(100, 181, 246));
                } else {
                    g2d.setColor(new Color(51, 122, 183));
                }
                g2d.fillRect(0, 0, getWidth(), getHeight());
                
                g2d.setColor(Color.WHITE);
                g2d.setFont(new Font("Segoe UI", Font.BOLD, 12));
                FontMetrics fm = g2d.getFontMetrics();
                String text = "Cal";
                int textX = (getWidth() - fm.stringWidth(text)) / 2;
                int textY = ((getHeight() - fm.getHeight()) / 2) + fm.getAscent();
                g2d.drawString(text, textX, textY);
            }
        };
        calendarBtn.setPreferredSize(new Dimension(50, 25));
        calendarBtn.setFocusPainted(false);
        calendarBtn.setBorderPainted(false);
        calendarBtn.setContentAreaFilled(false);
        calendarBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        calendarBtn.addActionListener(e -> showCalendarPopup(dateField));
        datePanel.add(calendarBtn);
        
        // Add space between calendar button and Show All Tasks button
        datePanel.add(Box.createRigidArea(new Dimension(20, 0)));
        
        JButton showAllBtn = new JButton("Show All Tasks");
        showAllBtn.setPreferredSize(new Dimension(120, 25));
        showAllBtn.setBackground(new Color(51, 122, 183));
        showAllBtn.setForeground(Color.WHITE);
        showAllBtn.setFocusPainted(false);
        showAllBtn.setBorderPainted(false);
        showAllBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        showAllBtn.addActionListener(e -> {
            refreshTaskTable();
            updateTaskStatus();
        });
        datePanel.add(showAllBtn);
        
        // Stats panel
        JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 30, 5));
        statsPanel.setOpaque(false);
        
        statusLabel = new JLabel("Ready");
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        statusLabel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(51, 122, 183), 1),
            BorderFactory.createEmptyBorder(8, 15, 8, 15)
        ));
        statusLabel.setBackground(Color.WHITE);
        statusLabel.setOpaque(true);
        statsPanel.add(statusLabel);
        
        leftPanel.add(datePanel);
        leftPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        leftPanel.add(statsPanel);
        
        statusPanel.add(leftPanel, BorderLayout.WEST);
        
        return statusPanel;
    }

    private void deleteTask(int row) {
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete this task?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );
        
        if (confirm == JOptionPane.YES_OPTION) {
            tasks.remove(row);
            tableModel.removeRow(row);
            updateTaskStatus();
            updateTaskOverview();
            saveTasks();
            // Refresh the task list to ensure proper display
            refreshTaskTable();
        }
    }

    private void updateTaskStatus() {
        int total = tasks.size();
        int completed = 0;
        int dueToday = 0;
        int dueTomorrow = 0;
        int completedToday = 0;
        
        Calendar today = Calendar.getInstance();
        Calendar tomorrow = Calendar.getInstance();
        tomorrow.add(Calendar.DAY_OF_YEAR, 1);
        
        // Reset calendar time to start of day
        today.set(Calendar.HOUR_OF_DAY, 0);
        today.set(Calendar.MINUTE, 0);
        today.set(Calendar.SECOND, 0);
        today.set(Calendar.MILLISECOND, 0);
        
        tomorrow.set(Calendar.HOUR_OF_DAY, 0);
        tomorrow.set(Calendar.MINUTE, 0);
        tomorrow.set(Calendar.SECOND, 0);
        tomorrow.set(Calendar.MILLISECOND, 0);

        // Calculate statistics
        for (Task task : tasks) {
            Calendar taskDate = Calendar.getInstance();
            taskDate.setTime(task.getDueDate());
            taskDate.set(Calendar.HOUR_OF_DAY, 0);
            taskDate.set(Calendar.MINUTE, 0);
            taskDate.set(Calendar.SECOND, 0);
            taskDate.set(Calendar.MILLISECOND, 0);
            
            if (task.isComplete()) {
                completed++;
                if (taskDate.equals(today)) {
                    completedToday++;
                }
            } else {
                // Only count incomplete tasks for due today/tomorrow
                if (taskDate.equals(today)) {
                    dueToday++;
                } else if (taskDate.equals(tomorrow)) {
                    dueTomorrow++;
                }
            }
        }

        // Update status label with due today, due tomorrow, and completed today
        statusLabel.setText(String.format("Due Today: %d | Due Tomorrow: %d | Completed Today: %d",
            dueToday, dueTomorrow, completedToday));
    }

    private void updateDateSpecificStats(Date selectedDate) {
        int completedOnDate = 0;
        int pendingOnDate = 0;
        
        Calendar selectedCal = Calendar.getInstance();
        selectedCal.setTime(selectedDate);
        selectedCal.set(Calendar.HOUR_OF_DAY, 0);
        selectedCal.set(Calendar.MINUTE, 0);
        selectedCal.set(Calendar.SECOND, 0);
        selectedCal.set(Calendar.MILLISECOND, 0);

        // Clear the current table
        tableModel.setRowCount(0);
        
        // Filter tasks for the selected date
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
        boolean hasTasks = false;
        
        for (Task task : tasks) {
            Calendar taskDate = Calendar.getInstance();
            taskDate.setTime(task.getDueDate());
            taskDate.set(Calendar.HOUR_OF_DAY, 0);
            taskDate.set(Calendar.MINUTE, 0);
            taskDate.set(Calendar.SECOND, 0);
            taskDate.set(Calendar.MILLISECOND, 0);
            
            if (taskDate.equals(selectedCal)) {
                hasTasks = true;
                if (task.isComplete()) {
                    completedOnDate++;
        } else {
                    pendingOnDate++;
                }
                
                // Add task to the table with all columns
                tableModel.addRow(new Object[]{
                    task.isComplete(),
                    task.getTitle(),
                    task.getPriority(),
                    task.getCategory(),
                    dateFormat.format(task.getDueDate()),
                    "Actions"
                });
            }
        }

        // If no tasks found, show popup message
        if (!hasTasks) {
            JOptionPane.showMessageDialog(this,
                "No tasks were assigned",
                "No Tasks",
                JOptionPane.INFORMATION_MESSAGE);
        }

        // Update status label with larger font and padding
        SimpleDateFormat displayFormat = new SimpleDateFormat("dd MMM yyyy");
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        statusLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        statusLabel.setText(String.format("Tasks for %s - Completed: %d | Pending: %d",
            displayFormat.format(selectedDate), completedOnDate, pendingOnDate));
            
        // Ensure the table is properly refreshed
        taskTable.revalidate();
        taskTable.repaint();
        
        // Reset the table column renderers to ensure proper display
        taskTable.getColumnModel().getColumn(0).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JCheckBox checkBox = new JCheckBox();
                checkBox.setSelected(value != null && (Boolean)value);
                checkBox.setHorizontalAlignment(SwingConstants.CENTER);
                checkBox.setBackground(isSelected ? table.getSelectionBackground() : table.getBackground());
                return checkBox;
            }
        });
        
        taskTable.getColumnModel().getColumn(5).setCellRenderer(new TableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
                panel.setBackground(isSelected ? table.getSelectionBackground() : table.getBackground());

                JButton editBtn = createTableButton("Edit", new Color(255, 193, 7));
                JButton deleteBtn = createTableButton("Delete", new Color(220, 53, 69));

                panel.add(editBtn);
                panel.add(deleteBtn);

                return panel;
            }
        });
    }

    private void startQuoteUpdater() {
        quoteTimer = new javax.swing.Timer(30000, e -> updateQuote());  // Update every 30 seconds
        quoteTimer.start();
        updateQuote();  // Initial update
    }

    private void updateQuote() {
        String quote = quoteManager.getRandomQuote();
        // Add quotation marks to the quote
        quoteLabel.setText("\"" + quote + "\"");
        quoteLabel.setForeground(quoteColors[currentQuoteColor]);
        currentQuoteColor = (currentQuoteColor + 1) % quoteColors.length;
    }

    private void editTask(int row) {
        Task task = tasks.get(row);
        taskInput.setText(task.getTitle());
        priorityCombo.setSelectedItem(task.getPriority());
        categoryCombo.setSelectedItem(task.getCategory());
        dateSpinner.setValue(task.getDueDate());
        descriptionArea.setText(task.getDescription());
        tasks.remove(row);
        tableModel.removeRow(row);
        updateTaskStatus();
        updateTaskOverview();
    }

    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        menuBar.setBackground(new Color(51, 51, 51));
        menuBar.setBorder(BorderFactory.createEmptyBorder());

        // File menu
        JMenu fileMenu = createStyledMenu("File");
        addStyledMenuItem(fileMenu, "Save", e -> saveTasks());
        addStyledMenuItem(fileMenu, "Exit", e -> System.exit(0));

        // View menu
        JMenu viewMenu = createStyledMenu("View");
        addStyledMenuItem(viewMenu, "Refresh", e -> refreshTaskTable());

        // Help menu
        JMenu helpMenu = createStyledMenu("Help");
        addStyledMenuItem(helpMenu, "About", e -> showAboutDialog());

        menuBar.add(fileMenu);
        menuBar.add(viewMenu);
        menuBar.add(helpMenu);
        setJMenuBar(menuBar);
    }

    private JMenu createStyledMenu(String text) {
        JMenu menu = new JMenu(text);
        menu.setForeground(Color.WHITE);
        menu.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        return menu;
    }

    private void addStyledMenuItem(JMenu menu, String text, ActionListener listener) {
        JMenuItem item = new JMenuItem(text);
        item.setBackground(new Color(51, 51, 51));
        item.setForeground(Color.WHITE);
        item.addActionListener(listener);
        menu.add(item);
    }

    private void showAboutDialog() {
        JOptionPane.showMessageDialog(this,
            "Todo List Pro\nVersion 1.0\n\nA simple and elegant task management application.",
            "About",
            JOptionPane.INFORMATION_MESSAGE);
    }

    private void setupTableModelListener() {
        tableModel.addTableModelListener(e -> {
            if (e.getType() == TableModelEvent.UPDATE && e.getColumn() == 0) {
                // Update task completion status
                int row = e.getFirstRow();
                boolean isComplete = (boolean) tableModel.getValueAt(row, 0);
                tasks.get(row).setComplete(isComplete);
                updateTaskStatus();  // Update due today/tomorrow counts
                updateTaskOverview(); // Update analytics dashboard
                saveTasks();
            }
        });
    }

    private void addTask() {
        String title = taskInput.getText().trim();
        if (title.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please enter a task title",
                "Input Error",
                JOptionPane.ERROR_MESSAGE);
            return;
        }

        Task task = new Task(
            title,
            (String) priorityCombo.getSelectedItem(),
            (String) categoryCombo.getSelectedItem(),
            (Date) dateSpinner.getValue(),
            descriptionArea.getText().trim()
        );
        
        // Add task to the list
        tasks.add(task);
        
        // Update UI components immediately
        SwingUtilities.invokeLater(() -> {
            // Refresh the task table
            refreshTaskTable();
            
            // Update task overview and analytics
            updateTaskOverview();
            
            // Clear input fields
            clearInputFields();
            
            // Save tasks to file
            saveTasks();
            
            // Force immediate repaint of all components
            taskTable.revalidate();
            taskTable.repaint();
            pieChartPanel.revalidate();
            pieChartPanel.repaint();
            rightPanel.revalidate();
            rightPanel.repaint();
        });
    }

    private void clearInputFields() {
        taskInput.setText("");
        priorityCombo.setSelectedIndex(0);
        categoryCombo.setSelectedIndex(0);
        dateSpinner.setValue(new Date());
        descriptionArea.setText("");
        taskInput.requestFocus();
    }

    private void loadTasks() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream("tasks.dat"))) {
            tasks = (ArrayList<Task>) ois.readObject();
            refreshTaskTable();
        } catch (Exception e) {
            System.out.println("No existing tasks found or error loading tasks: " + e.getMessage());
        }
    }

    private void saveTasks() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream("tasks.dat"))) {
            oos.writeObject(tasks);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this,
                "Error saving tasks: " + e.getMessage(),
                "Save Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refreshTaskTable() {
        // Clear the table model
        tableModel.setRowCount(0);
        
        // Format for date display
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
        
        // Add tasks to the table
        for (Task task : tasks) {
            tableModel.addRow(new Object[]{
                task.isComplete(),
                task.getTitle(),
                task.getPriority(),
                task.getCategory(),
                dateFormat.format(task.getDueDate()),
                "Actions"
            });
        }
        
        // Update task status and overview immediately
        updateTaskStatus();
        updateTaskOverview();
        
        // Force immediate repaint of the table
        taskTable.revalidate();
        taskTable.repaint();
        
        // Ensure the table is visible and scrolls to the latest entry
        if (taskTable.getRowCount() > 0) {
            taskTable.scrollRectToVisible(taskTable.getCellRect(
                taskTable.getRowCount() - 1, 0, true));
        }
    }

    private void updateTaskOverview() {
        // Update analytics in real-time with smooth transitions
        SwingUtilities.invokeLater(() -> {
            int total = tasks.size();
            int completed = 0;
            Map<String, Integer> categoryCount = new LinkedHashMap<>();
            Map<String, Integer> priorityCount = new LinkedHashMap<>();
            
            // Initialize with zero counts
            categoryCount.put("Work", 0);
            categoryCount.put("Personal", 0);
            categoryCount.put("Shopping", 0);
            categoryCount.put("Other", 0);
            priorityCount.put("High", 0);
            priorityCount.put("Medium", 0);
            priorityCount.put("Low", 0);

            // Calculate statistics with animation
            for (Task task : tasks) {
                if (task.isComplete()) completed++;
                categoryCount.merge(task.getCategory(), 1, Integer::sum);
                priorityCount.merge(task.getPriority(), 1, Integer::sum);
            }

            // Update statistics panels with smooth transitions
            if (rightPanel != null && rightPanel.getComponentCount() > 0) {
                JPanel statsPanel = (JPanel)rightPanel.getComponent(0);
                if (statsPanel.getComponentCount() >= 3) {
                    if (analyticsLoading || total == 0) {
                        updateStatsPanelWithAnimation((JPanel)statsPanel.getComponent(0), "Loading...", "");
                        updateStatsPanelWithAnimation((JPanel)statsPanel.getComponent(1), "Loading...", "");
                        updateStatsPanelWithAnimation((JPanel)statsPanel.getComponent(2), "Loading...", "");
                    } else {
                        // Calculate percentages and format statistics
                        int completionPercentage = total > 0 ? (completed * 100 / total) : 0;
                        String completionText = String.format("%d%%", completionPercentage);
                        String completionSubtext = String.format("%d/%d Tasks", completed, total);
                        
                        String priorityText = String.format("%d High", priorityCount.get("High"));
                        String prioritySubtext = String.format("%d Medium, %d Low", 
                            priorityCount.get("Medium"), priorityCount.get("Low"));
                        
                        String categoryText = "Category Breakdown";
                        String categorySubtext = categoryCount.entrySet().stream()
                            .map(e -> String.format("%s: %d", e.getKey(), e.getValue()))
                            .collect(Collectors.joining(", "));

                        // Update panels with animations
                        updateStatsPanelWithAnimation((JPanel)statsPanel.getComponent(0), 
                            completionText, completionSubtext);
                        updateStatsPanelWithAnimation((JPanel)statsPanel.getComponent(1), 
                            priorityText, prioritySubtext);
                        updateStatsPanelWithAnimation((JPanel)statsPanel.getComponent(2), 
                            categoryText, categorySubtext);
                    }
                }
            }
            
            // Repaint pie chart with animation
            animatePieChartUpdate();
            
            // Force immediate repaint of all components
            rightPanel.revalidate();
            rightPanel.repaint();
            pieChartPanel.revalidate();
            pieChartPanel.repaint();
        });
    }

    private void updateStatsPanelWithAnimation(JPanel panel, String value, String subtitle) {
        // Create a smooth transition effect
        javax.swing.Timer timer = new javax.swing.Timer(20, null);
        timer.setRepeats(false);
        
        JLabel valueLabel = (JLabel)panel.getComponent(1);
        String oldValue = valueLabel.getText();
        
        timer.addActionListener(e -> {
            valueLabel.setText(value);
            valueLabel.setForeground(new Color(51, 122, 183));
            
            // Update subtitle with animation
            if (panel.getComponentCount() > 2) {
                panel.remove(2);
            }
            JLabel subtitleLabel = new JLabel(subtitle);
            subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            subtitleLabel.setHorizontalAlignment(SwingConstants.CENTER);
            panel.add(subtitleLabel, BorderLayout.SOUTH);
            
            panel.revalidate();
            panel.repaint();
            
            // Fade out the highlight color
            javax.swing.Timer fadeTimer = new javax.swing.Timer(50, null);
            fadeTimer.setRepeats(false);
            fadeTimer.addActionListener(e2 -> {
                valueLabel.setForeground(Color.BLACK);
                panel.repaint();
            });
            fadeTimer.start();
        });
        timer.start();
    }

    private void animatePieChartUpdate() {
        // Create a smooth transition for the pie chart
        javax.swing.Timer timer = new javax.swing.Timer(20, null);
        timer.setRepeats(false);
        timer.addActionListener(e -> pieChartPanel.repaint());
        timer.start();
    }

    private JPanel createStatsPanel(String title, Color color) {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(color, 1, true),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        titleLabel.setForeground(color);
        panel.add(titleLabel, BorderLayout.NORTH);
        
        JLabel valueLabel = new JLabel("Loading...");
        valueLabel.setFont(new Font("Segoe UI", Font.PLAIN, 24));
        valueLabel.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(valueLabel, BorderLayout.CENTER);
        
        return panel;
    }

    private void drawPieCharts(Graphics2D g2d) {
        int width = pieChartPanel.getWidth();
        int height = pieChartPanel.getHeight();
        
        // Calculate responsive chart size based on panel dimensions
        int chartSize = Math.min(width - 150, height - 80);  // Increased margins for better spacing
        int x = 30;  // Increased left margin
        int y = 20;  // Increased top margin

        // Only draw priority pie chart
        Map<String, Double> priorityData = getPriorityData();
        if (analyticsLoading || tasks.size() == 0) {
            g2d.setColor(Color.LIGHT_GRAY);
            g2d.setFont(new Font("Segoe UI", Font.BOLD, 16));
            String msg = "No Data";
            int msgWidth = g2d.getFontMetrics().stringWidth(msg);
            g2d.drawString(msg, (width - msgWidth) / 2, height / 2);
            return;
        }

        // Draw single priority pie chart
        drawPieChart(g2d, x, y, chartSize, priorityData, "Priority Distribution");
        
        // Draw priority labels beside the pie chart with responsive positioning
        int labelX = x + chartSize + 30;  // Increased spacing
        int labelY = y + chartSize/2;     // Center labels vertically with the chart
        
        // Draw priority labels with their respective colors
        Map<String, Color> priorityColors = new LinkedHashMap<>();
        priorityColors.put("High", new Color(220, 53, 69));    // Red
        priorityColors.put("Medium", new Color(255, 193, 7));  // Yellow
        priorityColors.put("Low", new Color(40, 167, 69));     // Green

        int labelSpacing = 35;  // Increased spacing between labels
        int boxSize = 15;       // Size of the color box
        int currentY = labelY - (priorityColors.size() * labelSpacing) / 2;  // Center the labels vertically

        g2d.setFont(new Font("Segoe UI", Font.BOLD, 12));
        for (Map.Entry<String, Color> entry : priorityColors.entrySet()) {
            // Draw color box
            g2d.setColor(entry.getValue());
            g2d.fillRect(labelX, currentY, boxSize, boxSize);
            g2d.setColor(Color.BLACK);
            g2d.drawRect(labelX, currentY, boxSize, boxSize);

            // Draw label text with count
            String label = entry.getKey() + " Priority";
            double count = priorityData.getOrDefault(entry.getKey(), 0.0);
            String countText = String.format(" (%d)", (int)count);
            
            g2d.setColor(Color.BLACK);
            g2d.drawString(label + countText, labelX + boxSize + 5, currentY + boxSize - 3);
            
            currentY += labelSpacing;
        }
    }

    private void drawPieChart(Graphics2D g2d, int x, int y, int size, Map<String, Double> data, String title) {
        double total = data.values().stream().mapToDouble(Double::doubleValue).sum();
        if (total == 0) return;
        
        double startAngle = 0;
        
        // Define fixed colors for priorities
        Map<String, Color> priorityColors = new LinkedHashMap<>();
        priorityColors.put("High", new Color(220, 53, 69));    // Red
        priorityColors.put("Medium", new Color(255, 193, 7));  // Yellow
        priorityColors.put("Low", new Color(40, 167, 69));     // Green

        // Enable anti-aliasing for smoother rendering
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        
        for (Map.Entry<String, Double> entry : data.entrySet()) {
            double angle = (entry.getValue() / total) * 360;
            
            // Use the predefined color for each priority
            g2d.setColor(priorityColors.get(entry.getKey()));
            Arc2D arc = new Arc2D.Double(x, y, size, size, startAngle, angle, Arc2D.PIE);
            g2d.fill(arc);
            g2d.setColor(Color.WHITE);
            g2d.setStroke(new BasicStroke(1.5f));  // Reduced stroke width
            g2d.draw(arc);
            
            startAngle += angle;
        }
        
        // Draw title with smaller font
        g2d.setColor(Color.BLACK);
        g2d.setFont(new Font("Segoe UI", Font.BOLD, 12));  // Reduced font size
        FontMetrics fm = g2d.getFontMetrics();
        int titleX = x + (size - fm.stringWidth(title)) / 2;
        g2d.drawString(title, titleX, y + size + 12);  // Reduced spacing
    }

    private Map<String, Double> getPriorityData() {
        Map<String, Double> data = new LinkedHashMap<>();
        int high = 0, medium = 0, low = 0;
        
        for (Task task : tasks) {
            switch (task.getPriority()) {
                case "High": high++; break;
                case "Medium": medium++; break;
                case "Low": low++; break;
            }
        }
        
        data.put("High", (double)high);
        data.put("Medium", (double)medium);
        data.put("Low", (double)low);
        return data;
    }

    private JPanel createReminderPanel() {
        JPanel reminderPanel = new JPanel(new BorderLayout(5, 5));
        reminderPanel.setOpaque(false);
        reminderPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(51, 122, 183), 1),
                "Set Reminder",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 12)
            ),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));

        // Top row: Reminder checkbox and time selection
        JPanel reminderRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        reminderRow.setOpaque(false);
        
        JCheckBox reminderCheck = new JCheckBox("Enable Reminder");
        reminderCheck.setFont(new Font("Segoe UI", Font.BOLD, 12));
        reminderCheck.setOpaque(false);
        
        // Enhanced time selection with real-time preview
        JComboBox<String> reminderTimeCombo = new JComboBox<>(new String[]{
            "At due time", "5m before", "10m before", "15m before",
            "30m before", "1h before", "2h before", "1d before", "2d before",
            "Custom time"
        });
        reminderTimeCombo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        reminderTimeCombo.setPreferredSize(new Dimension(120, 25));
        reminderTimeCombo.setEnabled(false);
        
        // Custom time input with real-time preview
        JPanel customTimePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        customTimePanel.setOpaque(false);
        customTimePanel.setVisible(false);
        
        customTimeSpinner = new JSpinner(new SpinnerNumberModel(30, 1, 10080, 1));
        customTimeSpinner.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        customTimeSpinner.setPreferredSize(new Dimension(60, 25));
        
        JLabel minLabel = new JLabel("minutes before");
        minLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        // Preview label for custom time
        previewLabel = new JLabel("");
        previewLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        previewLabel.setForeground(new Color(51, 122, 183));
        
        JButton setCustomTimeBtn = new JButton("Set");
        setCustomTimeBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        setCustomTimeBtn.setBackground(new Color(51, 122, 183));
        setCustomTimeBtn.setForeground(Color.WHITE);
        setCustomTimeBtn.setFocusPainted(false);
        setCustomTimeBtn.setPreferredSize(new Dimension(60, 25));
        
        customTimePanel.add(customTimeSpinner);
        customTimePanel.add(minLabel);
        customTimePanel.add(previewLabel);
        customTimePanel.add(setCustomTimeBtn);
        
        // Add real-time preview for custom time
        customTimeSpinner.addChangeListener(e -> {
            if (reminderCheck.isSelected()) {
                updateReminderPreview();
            }
        });

        // Add components to reminder row
        reminderRow.add(reminderCheck);
        reminderRow.add(reminderTimeCombo);
        reminderRow.add(customTimePanel);

        // Add listeners with real-time updates
        reminderTimeCombo.addActionListener(e -> {
            customTimePanel.setVisible("Custom time".equals(reminderTimeCombo.getSelectedItem()));
            if (reminderCheck.isSelected()) {
                if ("Custom time".equals(reminderTimeCombo.getSelectedItem())) {
                    updateReminderPreview();
                } else {
                    scheduleReminder(tryParseDate(taskDueDateField.getText()), 
                        reminderTimeCombo.getSelectedItem().toString());
                }
            }
        });

        // Add set custom time button listener
        setCustomTimeBtn.addActionListener(e -> {
            if (reminderCheck.isSelected()) {
                int minutes = (Integer) customTimeSpinner.getValue();
                scheduleCustomReminder(tryParseDate(taskDueDateField.getText()), minutes);
                JOptionPane.showMessageDialog(this,
                    "Reminder set for " + previewLabel.getText(),
                    "Reminder Set",
                    JOptionPane.INFORMATION_MESSAGE);
            }
        });

        reminderCheck.addActionListener(e -> {
            boolean selected = reminderCheck.isSelected();
            reminderTimeCombo.setEnabled(selected);
            customTimePanel.setVisible(selected && "Custom time".equals(reminderTimeCombo.getSelectedItem()));
            
            if (selected) {
                if ("Custom time".equals(reminderTimeCombo.getSelectedItem())) {
                    updateReminderPreview();
                } else {
                    scheduleReminder(tryParseDate(taskDueDateField.getText()), 
                        reminderTimeCombo.getSelectedItem().toString());
                }
            }
        });

        reminderPanel.add(reminderRow, BorderLayout.CENTER);
        return reminderPanel;
    }

    private void updateReminderPreview() {
        int minutes = (Integer) customTimeSpinner.getValue();
        Date dueDate = tryParseDate(taskDueDateField.getText());
        Date reminderTime = new Date(dueDate.getTime() - (minutes * 60 * 1000));
        SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a");
        previewLabel.setText("(Reminder at " + timeFormat.format(reminderTime) + ")");
    }

    private void scheduleReminder(Date dueDate, String reminderTime) {
        if (dueDate == null) {
            JOptionPane.showMessageDialog(this,
                "Please select a valid due date first",
                "Invalid Date",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Get the current task title from the input field
        String taskTitle = taskInput.getText().trim();
        if (taskTitle.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please enter a task title first",
                "Invalid Task",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        long reminderDelay = calculateReminderDelay(dueDate, reminderTime);
        if (reminderDelay <= 0) {
            showInvalidReminderMessage(dueDate);
            return;
        }

        // Format the reminder time for display
        SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a");
        String formattedTime = timeFormat.format(dueDate);
        String displayTime = reminderTime.equals("At due time") ? 
            "at " + formattedTime : 
            reminderTime + " (" + formattedTime + ")";

        // Create a new timer for this reminder
        java.util.Timer timer = new java.util.Timer();
        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                SwingUtilities.invokeLater(() -> {
                    showReminderNotification(dueDate, displayTime, taskTitle);
                });
            }
        }, new Date(System.currentTimeMillis() + reminderDelay));

        // Show confirmation message
        JOptionPane.showMessageDialog(this,
            "Reminder set for " + displayTime,
            "Reminder Set",
            JOptionPane.INFORMATION_MESSAGE);
    }

    private void scheduleCustomReminder(Date dueDate, int minutesBefore) {
        if (dueDate == null) {
            JOptionPane.showMessageDialog(this,
                "Please select a valid due date first",
                "Invalid Date",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Get the current task title from the input field
        String taskTitle = taskInput.getText().trim();
        if (taskTitle.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please enter a task title first",
                "Invalid Task",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        long reminderDelay = calculateCustomReminderDelay(dueDate, minutesBefore);
        if (reminderDelay <= 0) {
            showInvalidReminderMessage(dueDate);
            return;
        }

        // Format the reminder time for better display
        SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a");
        Date reminderTime = new Date(dueDate.getTime() - (minutesBefore * 60 * 1000));
        String formattedTime = timeFormat.format(reminderTime);
        String displayMessage = minutesBefore + " minutes before (" + formattedTime + ")";

        // Create a new timer for this reminder
        java.util.Timer timer = new java.util.Timer();
        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                SwingUtilities.invokeLater(() -> {
                    showReminderNotification(dueDate, displayMessage, taskTitle);
                });
            }
        }, new Date(System.currentTimeMillis() + reminderDelay));

        // Show confirmation message
        JOptionPane.showMessageDialog(this,
            "Reminder set for " + displayMessage,
            "Reminder Set",
            JOptionPane.INFORMATION_MESSAGE);
    }

    private void showReminderNotification(Date dueDate, String reminderTime, String taskTitle) {
        SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a");
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy");
        String formattedTime = timeFormat.format(dueDate);
        String formattedDate = dateFormat.format(dueDate);
        
        // Create a more visible notification dialog
        JDialog dialog = new JDialog(this, "Task Reminder", true);
        dialog.setLayout(new BorderLayout(10, 10));
        
        JPanel contentPanel = new JPanel(new BorderLayout(10, 10));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        contentPanel.setBackground(new Color(248, 249, 250));
        
        // Create a more prominent message with task title
        JLabel messageLabel = new JLabel("<html><body style='width: 300px'>" +
            "<h2 style='color: #337ab7; margin: 0 0 15px 0;'>⏰ Task Reminder</h2>" +
            "<p style='font-size: 14px; margin: 10px 0;'><b>Task:</b> " + taskTitle + "</p>" +
            "<p style='font-size: 14px; margin: 10px 0;'><b>Due:</b></p>" +
            "<p style='font-size: 16px; margin: 5px 0; color: #dc3545;'>" + formattedDate + " at " + formattedTime + "</p>" +
            "<p style='font-size: 14px; margin: 10px 0; color: #666;'>" + reminderTime + "</p>" +
            "</body></html>");
        messageLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        
        // Create a more visible OK button
        JButton okButton = new JButton("OK") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Draw button background
                if (getModel().isPressed()) {
                    g2d.setColor(new Color(41, 102, 153)); // Darker blue when pressed
                } else if (getModel().isRollover()) {
                    g2d.setColor(new Color(100, 181, 246)); // Medium blue on hover
                } else {
                    g2d.setColor(new Color(51, 122, 183)); // Blue
                }
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                
                // Draw button border
                g2d.setColor(new Color(41, 102, 153));
                g2d.setStroke(new BasicStroke(1.5f));
                g2d.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                
                // Draw text
                g2d.setColor(Color.WHITE);
                g2d.setFont(new Font("Segoe UI", Font.BOLD, 14));
                FontMetrics fm = g2d.getFontMetrics();
                String text = getText();
                int textX = (getWidth() - fm.stringWidth(text)) / 2;
                int textY = ((getHeight() - fm.getHeight()) / 2) + fm.getAscent();
                g2d.drawString(text, textX, textY);
            }
        };
        okButton.setPreferredSize(new Dimension(120, 40));
        okButton.setBorderPainted(false);
        okButton.setContentAreaFilled(false);
        okButton.setFocusPainted(false);
        okButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        okButton.addActionListener(e -> dialog.dispose());
        
        // Center the OK button
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setOpaque(false);
        buttonPanel.add(okButton);
        
        contentPanel.add(messageLabel, BorderLayout.CENTER);
        contentPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        dialog.add(contentPanel);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        
        // Make the dialog more noticeable
        dialog.setAlwaysOnTop(true);
        Toolkit.getDefaultToolkit().beep();  // Add a beep sound
        dialog.setVisible(true);
    }

    private void showInvalidReminderMessage(Date dueDate) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy HH:mm");
        JOptionPane.showMessageDialog(this,
            "Cannot set reminder for past date: " + dateFormat.format(dueDate) + "\nPlease select a future date and time.",
            "Invalid Reminder",
            JOptionPane.WARNING_MESSAGE);
    }

    private long calculateReminderDelay(Date dueDate, String reminderTime) {
        long dueTime = dueDate.getTime();
        long currentTime = System.currentTimeMillis();
        long delay = 0;

        switch (reminderTime) {
            case "At due time": delay = 0; break;
            case "5m before": delay = 5 * 60 * 1000; break;
            case "10m before": delay = 10 * 60 * 1000; break;
            case "15m before": delay = 15 * 60 * 1000; break;
            case "30m before": delay = 30 * 60 * 1000; break;
            case "1h before": delay = 60 * 60 * 1000; break;
            case "2h before": delay = 2 * 60 * 60 * 1000; break;
            case "1d before": delay = 24 * 60 * 60 * 1000; break;
            case "2d before": delay = 2 * 24 * 60 * 60 * 1000; break;
        }
        
        return dueTime - currentTime - delay;
    }

    private long calculateCustomReminderDelay(Date dueDate, int minutesBefore) {
        long dueTime = dueDate.getTime();
        long currentTime = System.currentTimeMillis();
        return dueTime - currentTime - (minutesBefore * 60 * 1000);
    }

    private Date tryParseDate(String dateStr) {
        try {
            // Get the time from the time field
            String timeStr = ((JTextField)((JPanel)((JPanel)taskDueDateField.getParent().getParent()).getComponent(1)).getComponent(0)).getText();
            
            // Parse the date
            SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy");
            Date date = dateFormat.parse(dateStr);
            
            // Parse the time
            SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a");
            Date time = timeFormat.parse(timeStr);
            
            // Combine date and time
            Calendar dateCal = Calendar.getInstance();
            dateCal.setTime(date);
            
            Calendar timeCal = Calendar.getInstance();
            timeCal.setTime(time);
            
            dateCal.set(Calendar.HOUR_OF_DAY, timeCal.get(Calendar.HOUR_OF_DAY));
            dateCal.set(Calendar.MINUTE, timeCal.get(Calendar.MINUTE));
            dateCal.set(Calendar.SECOND, 0);
            dateCal.set(Calendar.MILLISECOND, 0);
            
            return dateCal.getTime();
        } catch (Exception e) {
            return new Date();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }
            new LoginPage().setVisible(true);
        });
    }
} 