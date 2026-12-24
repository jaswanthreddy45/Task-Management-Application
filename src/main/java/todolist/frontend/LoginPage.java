package todolist.frontend;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Rectangle2D;
import java.util.HashMap;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;

public class LoginPage extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private HashMap<String, String> userCredentials;
    private static final String ADMIN_USER = "admin";
    private static final String ADMIN_PASS = "8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918"; // admin

    public LoginPage() {
        super("Welcome to Todo List");
        userCredentials = new HashMap<>();
        userCredentials.put(ADMIN_USER, ADMIN_PASS);
        
        // Load existing users from properties file
        try {
            Properties props = new Properties();
            props.load(new FileInputStream("users.properties"));
            for (String username : props.stringPropertyNames()) {
                userCredentials.put(username, props.getProperty(username));
            }
        } catch (IOException ex) {
            // File doesn't exist yet, that's okay
        }
        
        initializeUI();
    }

    private void initializeUI() {
        setLayout(new BorderLayout());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 400);
        setLocationRelativeTo(null);

        // Create main panel with gradient background
        JPanel mainPanel = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();
                Color color1 = new Color(30, 50, 100);  // Dark blue
                Color color2 = new Color(70, 120, 180); // Light blue
                GradientPaint gp = new GradientPaint(0, 0, color2, 0, h, color1);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, w, h);
            }
        };
        mainPanel.setOpaque(false);

        // Create login panel
        JPanel loginPanel = createLoginPanel();
        loginPanel.setOpaque(false);
        mainPanel.add(loginPanel);

        add(mainPanel);

        // Add key listener for Enter key
        getRootPane().setDefaultButton(loginPanel.getComponent(6) instanceof JButton ? 
            (JButton)loginPanel.getComponent(6) : null);
    }

    private JPanel createLoginPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        // Title
        JLabel titleLabel = new JLabel("Welcome to Todo List");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        titleLabel.setForeground(Color.WHITE);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(0, 0, 10, 0);
        panel.add(titleLabel, gbc);

        // Welcome message
        JLabel welcomeLabel = new JLabel("Please login to continue");
        welcomeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        welcomeLabel.setForeground(new Color(220, 220, 220));
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 30, 0);
        panel.add(welcomeLabel, gbc);

        // Username
        JLabel userLabel = new JLabel("Username:");
        userLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        userLabel.setForeground(Color.WHITE);
        gbc.gridy = 2;
        gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(5, 5, 5, 5);
        panel.add(userLabel, gbc);

        usernameField = new JTextField(20);
        usernameField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        usernameField.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(200, 200, 200)), 
            BorderFactory.createEmptyBorder(5, 10, 5, 10)));
        gbc.gridx = 1;
        panel.add(usernameField, gbc);

        // Password
        JLabel passLabel = new JLabel("Password:");
        passLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        passLabel.setForeground(Color.WHITE);
        gbc.gridx = 0;
        gbc.gridy = 3;
        panel.add(passLabel, gbc);

        passwordField = new JPasswordField(20);
        passwordField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        passwordField.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(200, 200, 200)), 
            BorderFactory.createEmptyBorder(5, 10, 5, 10)));
        gbc.gridx = 1;
        panel.add(passwordField, gbc);

        // Create a panel for buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        buttonPanel.setOpaque(false);

        // Login button
        JButton loginButton = new JButton("Login") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isPressed()) {
                    g2d.setColor(new Color(40, 140, 40));  // Darker green when pressed
                } else if (getModel().isRollover()) {
                    g2d.setColor(new Color(60, 179, 60));  // Lighter green on hover
                } else {
                    g2d.setColor(new Color(46, 160, 46));  // Default green
                }
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                
                // Add subtle gradient
                GradientPaint gp = new GradientPaint(
                    0, 0, new Color(255, 255, 255, 50),
                    0, getHeight(), new Color(255, 255, 255, 0));
                g2d.setPaint(gp);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight()/2, 12, 12);

                // Draw text
                FontMetrics fm = g2d.getFontMetrics();
                Rectangle2D r = fm.getStringBounds(getText(), g2d);
                int x = (getWidth() - (int) r.getWidth()) / 2;
                int y = (getHeight() - (int) r.getHeight()) / 2 + fm.getAscent();
                g2d.setColor(Color.WHITE);
                g2d.drawString(getText(), x, y);
            }
        };
        loginButton.setFont(new Font("Segoe UI", Font.BOLD, 16));
        loginButton.setForeground(Color.WHITE);
        loginButton.setPreferredSize(new Dimension(150, 45));  // Fixed size for both buttons
        loginButton.setBorderPainted(false);
        loginButton.setContentAreaFilled(false);
        loginButton.setFocusPainted(false);
        loginButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        loginButton.addActionListener(e -> attemptLogin());

        // Signup button with same styling
        JButton signupButton = new JButton("Sign Up") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isPressed()) {
                    g2d.setColor(new Color(40, 140, 40));  // Darker green when pressed
                } else if (getModel().isRollover()) {
                    g2d.setColor(new Color(60, 179, 60));  // Lighter green on hover
                } else {
                    g2d.setColor(new Color(46, 160, 46));  // Default green
                }
                g2d.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                
                // Add subtle gradient
                GradientPaint gp = new GradientPaint(
                    0, 0, new Color(255, 255, 255, 50),
                    0, getHeight(), new Color(255, 255, 255, 0));
                g2d.setPaint(gp);
                g2d.fillRoundRect(0, 0, getWidth(), getHeight()/2, 12, 12);

                // Draw text
                FontMetrics fm = g2d.getFontMetrics();
                Rectangle2D r = fm.getStringBounds(getText(), g2d);
                int x = (getWidth() - (int) r.getWidth()) / 2;
                int y = (getHeight() - (int) r.getHeight()) / 2 + fm.getAscent();
                g2d.setColor(Color.WHITE);
                g2d.drawString(getText(), x, y);
            }
        };
        signupButton.setFont(new Font("Segoe UI", Font.BOLD, 16));
        signupButton.setForeground(Color.WHITE);
        signupButton.setPreferredSize(new Dimension(150, 45));  // Same size as login button
        signupButton.setBorderPainted(false);
        signupButton.setContentAreaFilled(false);
        signupButton.setFocusPainted(false);
        signupButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        signupButton.addActionListener(e -> showSignupDialog());

        // Add both buttons to the button panel
        buttonPanel.add(loginButton);
        buttonPanel.add(signupButton);

        // Add the button panel to the main panel
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(30, 0, 0, 0);
        panel.add(buttonPanel, gbc);

        return panel;
    }

    private void attemptLogin() {
        String username = usernameField.getText();
        String password = hashPassword(new String(passwordField.getPassword()));

        if (userCredentials.containsKey(username) && userCredentials.get(username).equals(password)) {
            dispose();
            SwingUtilities.invokeLater(() -> new TodoList().setVisible(true));
        } else {
            JOptionPane.showMessageDialog(this,
                "Invalid username or password",
                "Login Error",
                JOptionPane.ERROR_MESSAGE);
            passwordField.setText("");
        }
    }

    private String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private void showSignupDialog() {
        JDialog signupDialog = new JDialog(this, "Sign Up", true);
        signupDialog.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Username
        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel userLabel = new JLabel("Username:");
        userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        signupDialog.add(userLabel, gbc);

        gbc.gridx = 1;
        JTextField newUserField = new JTextField(20);
        newUserField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        signupDialog.add(newUserField, gbc);

        // Password
        gbc.gridx = 0;
        gbc.gridy = 1;
        JLabel passLabel = new JLabel("Password:");
        passLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        signupDialog.add(passLabel, gbc);

        gbc.gridx = 1;
        JPasswordField newPassField = new JPasswordField(20);
        newPassField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        signupDialog.add(newPassField, gbc);

        // Confirm Password
        gbc.gridx = 0;
        gbc.gridy = 2;
        JLabel confirmLabel = new JLabel("Confirm Password:");
        confirmLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        signupDialog.add(confirmLabel, gbc);

        gbc.gridx = 1;
        JPasswordField confirmPassField = new JPasswordField(20);
        confirmPassField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        signupDialog.add(confirmPassField, gbc);

        // Sign Up Button
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(20, 0, 0, 0);
        JButton signupBtn = new JButton("Create Account");
        styleButton(signupBtn, new Color(40, 167, 69));
        signupBtn.addActionListener(e -> {
            String username = newUserField.getText().trim();
            String password = new String(newPassField.getPassword());
            String confirmPass = new String(confirmPassField.getPassword());

            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(signupDialog,
                    "Please fill in all fields",
                    "Sign Up Error",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (!password.equals(confirmPass)) {
                JOptionPane.showMessageDialog(signupDialog,
                    "Passwords do not match",
                    "Sign Up Error",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (username.equals(ADMIN_USER)) {
                JOptionPane.showMessageDialog(signupDialog,
                    "Cannot use reserved username",
                    "Sign Up Error",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Hash the password before saving
            String hashedPassword = hashPassword(password);

            // Check if user already exists
            if (userCredentials.containsKey(username)) {
                JOptionPane.showMessageDialog(signupDialog,
                    "Username already exists",
                    "Sign Up Error",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Add new user to credentials
            userCredentials.put(username, hashedPassword);

            // Save to properties file
            try {
                Properties props = new Properties();
                // Load existing users if file exists
                try {
                    props.load(new FileInputStream("users.properties"));
                } catch (IOException ex) {
                    // File doesn't exist yet, that's okay
                }
                
                // Add new user
                props.setProperty(username, hashedPassword);
                
                // Save to file
                props.store(new FileOutputStream("users.properties"), "User credentials");
                
                JOptionPane.showMessageDialog(signupDialog,
                    "Account created successfully! You can now login.",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);
                
                // Clear fields and close dialog
                newUserField.setText("");
                newPassField.setText("");
                confirmPassField.setText("");
                signupDialog.dispose();
                
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(signupDialog,
                    "Error creating account: " + ex.getMessage(),
                    "Sign Up Error",
                    JOptionPane.ERROR_MESSAGE);
            }
        });

        signupDialog.add(signupBtn, gbc);
        signupDialog.pack();
        signupDialog.setLocationRelativeTo(this);
        signupDialog.setVisible(true);
    }

    private void styleButton(JButton button, Color color) {
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setPreferredSize(new Dimension(120, 35));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Add hover effect
        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                button.setBackground(color.brighter());
            }
            public void mouseExited(MouseEvent e) {
                button.setBackground(color);
            }
        });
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