import javax.swing.*;
import javax.swing.border.*;
import javax.swing.text.StyleConstants;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.plaf.basic.BasicSplitPaneUI;
import javax.swing.plaf.basic.BasicSplitPaneDivider;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.Timer;

public class ClientGUI {
    private static final String SERVER_ADDRESS = "localhost";
    private static final int SERVER_PORT = 9001;
    
    // Dark Theme Colors
    private static final Color BG_DARK = new Color(18, 18, 18);        // #121212 - Main dark background
    private static final Color BG_CONTENT = new Color(30, 30, 30);     // #1E1E1E - Chat/panel background
    private static final Color BG_INPUT = new Color(44, 44, 44);       // #2C2C2C - Input field background
    private static final Color BG_BUTTON = new Color(51, 51, 51);      // #333333 - Button background
    private static final Color BG_BUTTON_HOVER = new Color(68, 68, 68); // #444444 - Button hover background
    
    // Text Colors
    private static final Color TEXT_PRIMARY = new Color(255, 255, 255);  // #FFFFFF - Primary text
    private static final Color TEXT_SECONDARY = new Color(224, 224, 224); // #E0E0E0 - Secondary text
    
    // Accent Colors
    private static final Color PRIMARY_COLOR = new Color(79, 193, 233);   // Light blue accent
    private static final Color ACCENT_COLOR = new Color(0, 150, 136);     // Teal accent color
    private static final Color ONLINE_COLOR = new Color(76, 175, 80);     // Green for online status
    private static final Color ERROR_COLOR = new Color(244, 67, 54);      // Red for errors
    
    // Legacy color references (renamed)
    private static final Color BUTTON_TEXT = TEXT_PRIMARY;
    private static final Color SECONDARY_COLOR = PRIMARY_COLOR.darker();
    
    // Animation durations
    private static final int TRANSITION_DURATION = 300; // ms
    private static final int BUTTON_ANIMATION_DURATION = 150; // ms
    private static final boolean ENABLE_LOGO_ANIMATION = false; // Set to false to disable the logo animation
    
    private JFrame frame;
    private JTextField messageField;
    private JTextPane chatPane;
    private DefaultListModel<String> userListModel;
    private JList<String> activeUsersList;
    
    // Login components
    private JPanel loginPanel;
    private JTextField loginUsernameField;
    private JPasswordField loginPasswordField;
    private JButton loginButton;
    private JLabel goToRegisterLink;
    
    // Registration components
    private JPanel registerPanel;
    private JTextField regUsernameField;
    private JPasswordField regPasswordField;
    private JPasswordField regConfirmPasswordField;
    private JButton registerButton;
    private JLabel goToLoginLink;
    
    // Chat components
    private JPanel chatPanel;
    private String username;
    private String displayName;
    private JLabel statusLabel;
    private JLabel timeLabel;
    
    // Loading indicator
    private JPanel loadingPanel;
    private JLabel loadingLabel;
    
    // Card layout for switching between panels
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private JPanel transitionPanel; // Panel for smooth transitions
    
    private Socket socket;
    private PrintWriter out;
    private BufferedReader in;
    
    // Animation timers
    private Timer fadeTimer;
    private JPanel currentPanel;
    private JPanel nextPanel;
    
    public static void main(String[] args) {
        try {
            // Use cross-platform look and feel
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            
            // Set global UI properties for dark theme
            UIManager.put("Panel.background", BG_DARK);
            UIManager.put("OptionPane.background", BG_DARK);
            UIManager.put("OptionPane.messageForeground", TEXT_PRIMARY);
            UIManager.put("Button.background", BG_BUTTON);
            UIManager.put("Button.foreground", TEXT_PRIMARY);
            UIManager.put("Button.font", new Font("Segoe UI", Font.BOLD, 14));
            UIManager.put("Label.foreground", TEXT_PRIMARY);
            UIManager.put("TextField.background", BG_INPUT);
            UIManager.put("TextField.foreground", TEXT_PRIMARY);
            UIManager.put("TextField.caretForeground", TEXT_PRIMARY);
            UIManager.put("TextArea.background", BG_CONTENT);
            UIManager.put("TextArea.foreground", TEXT_PRIMARY);
            UIManager.put("TextPane.background", BG_CONTENT);
            UIManager.put("TextPane.foreground", TEXT_PRIMARY);
            UIManager.put("List.background", BG_CONTENT);
            UIManager.put("List.foreground", TEXT_PRIMARY);
            UIManager.put("ScrollPane.background", BG_CONTENT);
            UIManager.put("PasswordField.background", BG_INPUT);
            UIManager.put("PasswordField.foreground", TEXT_PRIMARY);
            UIManager.put("ComboBox.background", BG_INPUT);
            UIManager.put("ComboBox.foreground", TEXT_PRIMARY);
            UIManager.put("TitledBorder.titleColor", TEXT_PRIMARY);
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        SwingUtilities.invokeLater(() -> {
            try {
                new ClientGUI().createAndShowGUI();
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }
    
    private void createAndShowGUI() {
        // Set up the main frame
        frame = new JFrame("Unichat - Student Chat Application");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(900, 650);
        frame.setMinimumSize(new Dimension(800, 600));
        
        // Create card layout to switch between panels
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        
        // Create transition panel for animated transitions
        transitionPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                
                // Add subtle gradient background
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                
                int w = getWidth();
                int h = getHeight();
                GradientPaint gp = new GradientPaint(0, 0, 
                    new Color(15, 15, 15), 0, h, new Color(22, 22, 22));
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, w, h);
                g2d.dispose();
            }
        };
        transitionPanel.setBackground(BG_DARK);
        
        // Create loading panel
        createLoadingPanel();
        
        // Create login panel
        createLoginPanel();
        
        // Create registration panel
        createRegisterPanel();
        
        // Create chat panel
        createChatPanel();
        
        // Add panels to main panel
        mainPanel.add(transitionPanel, "transition");
        mainPanel.add(loginPanel, "login");
        mainPanel.add(registerPanel, "register");
        mainPanel.add(chatPanel, "chat");
        mainPanel.add(loadingPanel, "loading");
        
        // Add main panel to frame
        frame.add(mainPanel);
        
        // Show login panel first
        currentPanel = loginPanel;
        cardLayout.show(mainPanel, "login");
        
        // Center the frame
        frame.setLocationRelativeTo(null);
        
        // Apply rounded corners to frame (Mac OS style)
        frame.setUndecorated(true);
        frame.setShape(new RoundRectangle2D.Double(0, 0, frame.getWidth(), frame.getHeight(), 12, 12));
        
        // Add custom window controls
        addWindowControls();
        
        frame.setVisible(true);
        
        // Start the clock
        startClock();
    }
    
    private void addWindowControls() {
        // Add a draggable title bar
        JPanel titleBar = new JPanel(new BorderLayout());
        titleBar.setBackground(new Color(12, 12, 12));
        titleBar.setPreferredSize(new Dimension(0, 30));
        
        // App title
        JLabel titleLabel = new JLabel("UniChat");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        titleLabel.setForeground(PRIMARY_COLOR);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 0));
        
        // Window controls
        JPanel controlsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        controlsPanel.setOpaque(false);
        
        // Minimize button
        JButton minimizeBtn = createControlButton("−", "Minimize");
        minimizeBtn.addActionListener(e -> frame.setState(Frame.ICONIFIED));
        
        // Close button
        JButton closeBtn = createControlButton("×", "Close");
        closeBtn.addActionListener(e -> System.exit(0));
        
        controlsPanel.add(minimizeBtn);
        controlsPanel.add(closeBtn);
        
        titleBar.add(titleLabel, BorderLayout.WEST);
        titleBar.add(controlsPanel, BorderLayout.EAST);
        
        // Add title bar to frame
        frame.getContentPane().add(titleBar, BorderLayout.NORTH);
        
        // Make frame draggable
        MouseAdapter dragAdapter = new MouseAdapter() {
            private Point initialClick;
            
            @Override
            public void mousePressed(MouseEvent e) {
                initialClick = e.getPoint();
            }
            
            @Override
            public void mouseDragged(MouseEvent e) {
                int thisX = frame.getLocation().x;
                int thisY = frame.getLocation().y;
                
                int xMoved = thisX + e.getX() - initialClick.x;
                int yMoved = thisY + e.getY() - initialClick.y;
                
                frame.setLocation(xMoved, yMoved);
            }
        };
        
        titleBar.addMouseListener(dragAdapter);
        titleBar.addMouseMotionListener(dragAdapter);
    }
    
    private JButton createControlButton(String text, String tooltip) {
        JButton button = new JButton(text);
        button.setToolTipText(tooltip);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setFont(new Font("Arial", Font.BOLD, 16));
        button.setForeground(TEXT_SECONDARY);
        button.setPreferredSize(new Dimension(45, 30));
        
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setForeground(TEXT_PRIMARY);
                if (text.equals("×")) {
                    button.setBackground(ERROR_COLOR);
                    button.setContentAreaFilled(true);
                }
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                button.setForeground(TEXT_SECONDARY);
                button.setContentAreaFilled(false);
            }
        });
        
        return button;
    }
    
    private void createLoadingPanel() {
        loadingPanel = new JPanel(new BorderLayout());
        loadingPanel.setBackground(BG_DARK);
        
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setBackground(BG_DARK);
        
        // Loading spinner (8-frame animation)
        loadingLabel = new JLabel();
        loadingLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        loadingLabel.setForeground(PRIMARY_COLOR);
        loadingLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        // Loading animation using text for now (could be replaced with proper spinner graphic)
        startLoadingAnimation();
        
        centerPanel.add(loadingLabel);
        loadingPanel.add(centerPanel, BorderLayout.CENTER);
    }
    
    private void startLoadingAnimation() {
        final String[] frames = {"⠋", "⠙", "⠹", "⠸", "⠼", "⠴", "⠦", "⠧", "⠇", "⠏"};
        final int[] frameIndex = {0};
        
        Timer timer = new Timer();
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                SwingUtilities.invokeLater(() -> {
                    if (loadingLabel != null) {
                        loadingLabel.setText(frames[frameIndex[0]] + " Loading...");
                        frameIndex[0] = (frameIndex[0] + 1) % frames.length;
                    } else {
                        this.cancel();
                    }
                });
            }
        }, 0, 100);
    }
    
    // Method to animate transition between panels
    private void animatePanelTransition(String targetPanel) {
        // Save the current panel
        JPanel targetPanelObj = null;
        
        switch (targetPanel) {
            case "login":
                targetPanelObj = loginPanel;
                break;
            case "register":
                targetPanelObj = registerPanel;
                break;
            case "chat":
                targetPanelObj = chatPanel;
                break;
            case "loading":
                targetPanelObj = loadingPanel;
                break;
        }
        
        if (targetPanelObj == currentPanel) return;
        
        nextPanel = targetPanelObj;
        
        // Show transition panel during animation
        cardLayout.show(mainPanel, "transition");
        
        // Schedule the actual panel change
        Timer timer = new Timer();
        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                SwingUtilities.invokeLater(() -> {
                    cardLayout.show(mainPanel, targetPanel);
                    currentPanel = nextPanel;
                });
            }
        }, 150);
    }
    
    // Custom button with animation effects
    private JButton createAnimatedButton(String text, Color bgColor, Color textColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBackground(bgColor);
        button.setForeground(textColor);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Rounded corners
        button.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        
        // Hover animation
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                animateButtonColor(button, bgColor, bgColor.darker(), 8);
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                animateButtonColor(button, button.getBackground(), bgColor, 8);
            }
            
            @Override
            public void mousePressed(MouseEvent e) {
                // Click effect - slight darkening and size reduction
                button.setBackground(bgColor.darker().darker());
            }
            
            @Override
            public void mouseReleased(MouseEvent e) {
                button.setBackground(bgColor.darker());
            }
        });
        
        return button;
    }
    
    // Animate color change
    private void animateButtonColor(JButton button, Color startColor, Color endColor, int steps) {
        Timer timer = new Timer();
        timer.scheduleAtFixedRate(new TimerTask() {
            int step = 0;
            
            @Override
            public void run() {
                if (step >= steps) {
                    this.cancel();
                    return;
                }
                
                float ratio = (float) step / steps;
                
                int r = (int) (startColor.getRed() + ratio * (endColor.getRed() - startColor.getRed()));
                int g = (int) (startColor.getGreen() + ratio * (endColor.getGreen() - startColor.getGreen()));
                int b = (int) (startColor.getBlue() + ratio * (endColor.getBlue() - startColor.getBlue()));
                
                Color newColor = new Color(r, g, b);
                
                SwingUtilities.invokeLater(() -> button.setBackground(newColor));
                
                step++;
            }
        }, 0, BUTTON_ANIMATION_DURATION / steps);
    }
    
    private void startClock() {
        Timer timer = new Timer(true);
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                if (timeLabel != null) {
                    SwingUtilities.invokeLater(() -> {
                        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss");
                        timeLabel.setText(sdf.format(new Date()));
                    });
                }
            }
        }, 0, 1000);
    }
    
    private void showError(String message) {
        JOptionPane.showMessageDialog(
            frame, 
            message, 
            "Error", 
            JOptionPane.ERROR_MESSAGE
        );
    }
    
    private void createLoginPanel() {
        loginPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                
                // Create subtle gradient background
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                
                int w = getWidth();
                int h = getHeight();
                Color color1 = new Color(18, 18, 18);
                Color color2 = new Color(28, 28, 28);
                GradientPaint gp = new GradientPaint(0, 0, color1, w, h, color2);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, w, h);
                
                // Add subtle pattern overlay
                g2d.setColor(new Color(255, 255, 255, 10));
                for (int i = 0; i < h; i += 3) {
                    g2d.drawLine(0, i, w, i);
                }
                
                g2d.dispose();
            }
        };
        
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setOpaque(false);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));
        
        // Logo panel with animation
        JPanel logoPanel = new JPanel();
        logoPanel.setLayout(new BoxLayout(logoPanel, BoxLayout.Y_AXIS));
        logoPanel.setOpaque(false);
        logoPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        logoPanel.setPreferredSize(new Dimension(300, 150));
        logoPanel.setMaximumSize(new Dimension(300, 150));
        
        // App logo (using Unicode for simplicity, could be replaced with an ImageIcon)
        JLabel logoLabel = new JLabel("🌐");
        logoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 48));
        logoLabel.setForeground(PRIMARY_COLOR);
        logoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // App title with modern font and styling
        JLabel titleLabel = new JLabel("UniChat");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        titleLabel.setForeground(PRIMARY_COLOR);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // App description
        JLabel descLabel = new JLabel("Connect with your university peers");
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        descLabel.setForeground(TEXT_SECONDARY);
        descLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        logoPanel.add(logoLabel);
        logoPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        logoPanel.add(titleLabel);
        logoPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        logoPanel.add(descLabel);
        
        // Login form panel with floating labels and animations
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setOpaque(false);
        formPanel.setBorder(BorderFactory.createEmptyBorder(40, 0, 0, 0));
        formPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        formPanel.setMaximumSize(new Dimension(320, 250));
        
        // Create custom text fields with floating label effect
        JPanel usernameFieldPanel = createFloatingLabelTextField("Username", false);
        loginUsernameField = (JTextField) usernameFieldPanel.getClientProperty("textField");
        
        JPanel passwordFieldPanel = createFloatingLabelTextField("Password", true);
        loginPasswordField = (JPasswordField) passwordFieldPanel.getClientProperty("textField");
        
        // Login button with modern styling and animations
        loginButton = createAnimatedButton("Login", PRIMARY_COLOR, Color.WHITE);
        loginButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        loginButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // "Remember me" checkbox
        JPanel checkboxPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        checkboxPanel.setOpaque(false);
        checkboxPanel.setMaximumSize(new Dimension(320, 30));
        
        JCheckBox rememberMeCheckbox = new JCheckBox("Remember me");
        rememberMeCheckbox.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        rememberMeCheckbox.setForeground(TEXT_SECONDARY);
        rememberMeCheckbox.setOpaque(false);
        rememberMeCheckbox.setFocusPainted(false);
        rememberMeCheckbox.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        checkboxPanel.add(rememberMeCheckbox);
        
        // Register link panel
        JPanel registerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        registerPanel.setOpaque(false);
        
        JLabel registerPromptLabel = new JLabel("Don't have an account?");
        registerPromptLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        registerPromptLabel.setForeground(TEXT_SECONDARY);
        
        goToRegisterLink = new JLabel("Register");
        goToRegisterLink.setFont(new Font("Segoe UI", Font.BOLD, 14));
        goToRegisterLink.setForeground(PRIMARY_COLOR);
        goToRegisterLink.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Add hover effect to register link
        goToRegisterLink.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                goToRegisterLink.setText("<html><u>Register</u></html>");
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                goToRegisterLink.setText("Register");
            }
        });
        
        registerPanel.add(registerPromptLabel);
        registerPanel.add(Box.createHorizontalStrut(5));
        registerPanel.add(goToRegisterLink);
        
        // Add components to form panel with spacing
        formPanel.add(usernameFieldPanel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        formPanel.add(passwordFieldPanel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        formPanel.add(checkboxPanel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 25)));
        formPanel.add(loginButton);
        
        // Add all components to content panel
        contentPanel.add(logoPanel);
        contentPanel.add(formPanel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 25)));
        contentPanel.add(registerPanel);
        
        // Center the content in the login panel
        loginPanel.add(new JPanel(new FlowLayout(FlowLayout.CENTER)) {
            {
                setOpaque(false);
                add(contentPanel);
            }
        }, BorderLayout.CENTER);
        
        // Add action listeners
        loginButton.addActionListener(e -> {
            loginButton.setEnabled(false);
            loginButton.setText("Connecting...");
            attemptLogin();
        });
        
        goToRegisterLink.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                showRegisterPanel();
            }
        });
        
        // Enter key for login
        loginPasswordField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    loginButton.doClick();
                }
            }
        });
        
        // Add pulsing animation to the logo
        startLogoPulseAnimation(logoLabel);
    }
    
    // Create a text field with floating label effect
    private JPanel createFloatingLabelTextField(String labelText, boolean isPassword) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        
        // Label that will float or stay as placeholder
        JLabel floatingLabel = new JLabel(labelText);
        floatingLabel.setForeground(TEXT_SECONDARY);
        floatingLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        // The text field
        JTextField textField;
        if (isPassword) {
            textField = new JPasswordField();
        } else {
            textField = new JTextField();
        }
        
        textField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        textField.setBackground(BG_INPUT);
        textField.setForeground(TEXT_PRIMARY);
        textField.setCaretColor(TEXT_PRIMARY);
        textField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 2, 0, BG_BUTTON),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        
        // Store reference to text field
        panel.putClientProperty("textField", textField);
        
        // Panel to hold the floating label
        JPanel labelPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        labelPanel.setOpaque(false);
        labelPanel.add(floatingLabel);
        
        panel.add(labelPanel, BorderLayout.NORTH);
        panel.add(textField, BorderLayout.CENTER);
        
        // Add focus listeners for animation
        textField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                textField.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 2, 0, PRIMARY_COLOR),
                        BorderFactory.createEmptyBorder(10, 10, 10, 10)));
                floatingLabel.setForeground(PRIMARY_COLOR);
            }
            
            @Override
            public void focusLost(FocusEvent e) {
                textField.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 2, 0, BG_BUTTON),
                        BorderFactory.createEmptyBorder(10, 10, 10, 10)));
                floatingLabel.setForeground(TEXT_SECONDARY);
            }
        });
        
        return panel;
    }
    
    // Pulsing animation for the logo
    private void startLogoPulseAnimation(JLabel logoLabel) {
        if (!ENABLE_LOGO_ANIMATION) return;
        
        Timer pulseTimer = new Timer();
        pulseTimer.scheduleAtFixedRate(new TimerTask() {
            float scale = 1.0f;
            boolean growing = false;
            Font originalFont = logoLabel.getFont();
            int baseSize = originalFont.getSize();
            
            @Override
            public void run() {
                if (growing) {
                    scale += 0.005f; // Reduced increment
                    if (scale >= 1.05f) { // Reduced maximum size
                        growing = false;
                    }
                } else {
                    scale -= 0.005f; // Reduced decrement
                    if (scale <= 1.0f) {
                        growing = true;
                    }
                }
                
                final float currentScale = scale;
                SwingUtilities.invokeLater(() -> {
                    int newSize = (int) (baseSize * currentScale);
                    logoLabel.setFont(new Font(originalFont.getName(), originalFont.getStyle(), newSize));
                    
                    // Request parent container to validate layout
                    logoLabel.getParent().revalidate();
                });
            }
        }, 100, 100); // Slower animation (100ms instead of 50ms)
    }
    
    private void createRegisterPanel() {
        registerPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                
                // Create subtle gradient background
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                
                int w = getWidth();
                int h = getHeight();
                Color color1 = new Color(18, 18, 18);
                Color color2 = new Color(28, 28, 28);
                GradientPaint gp = new GradientPaint(w, 0, color1, 0, h, color2);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, w, h);
                
                // Add subtle pattern overlay
                g2d.setColor(new Color(255, 255, 255, 10));
                for (int i = 0; i < h; i += 3) {
                    g2d.drawLine(0, i, w, i);
                }
                
                g2d.dispose();
            }
        };
        
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setOpaque(false);
        contentPanel.setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));
        
        // Header panel
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setOpaque(false);
        headerPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // App title with animation
        JLabel titleLabel = new JLabel("Create Your Account");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(PRIMARY_COLOR);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // App description
        JLabel descLabel = new JLabel("Join the university community");
        descLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        descLabel.setForeground(TEXT_SECONDARY);
        descLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        headerPanel.add(titleLabel);
        headerPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        headerPanel.add(descLabel);
        
        // Register form panel
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setOpaque(false);
        formPanel.setBorder(BorderFactory.createEmptyBorder(30, 0, 0, 0));
        formPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        formPanel.setMaximumSize(new Dimension(350, 400));
        
        // Create custom text fields with floating label effect
        JPanel usernameFieldPanel = createFloatingLabelTextField("Username", false);
        regUsernameField = (JTextField) usernameFieldPanel.getClientProperty("textField");
        
        JPanel passwordFieldPanel = createFloatingLabelTextField("Password", true);
        regPasswordField = (JPasswordField) passwordFieldPanel.getClientProperty("textField");
        
        JPanel confirmPasswordFieldPanel = createFloatingLabelTextField("Confirm Password", true);
        regConfirmPasswordField = (JPasswordField) confirmPasswordFieldPanel.getClientProperty("textField");
        
        // Create account button with animation effects
        registerButton = createAnimatedButton("Create Account", PRIMARY_COLOR, Color.WHITE);
        registerButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        registerButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Terms and conditions checkbox
        JPanel termsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        termsPanel.setOpaque(false);
        termsPanel.setMaximumSize(new Dimension(350, 50));
        
        JCheckBox termsCheckbox = new JCheckBox("I agree to the ");
        termsCheckbox.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        termsCheckbox.setForeground(TEXT_SECONDARY);
        termsCheckbox.setOpaque(false);
        termsCheckbox.setFocusPainted(false);
        termsCheckbox.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        JLabel termsLink = new JLabel("Terms & Conditions");
        termsLink.setFont(new Font("Segoe UI", Font.BOLD, 14));
        termsLink.setForeground(PRIMARY_COLOR);
        termsLink.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Add hover effect to terms link
        termsLink.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                termsLink.setText("<html><u>Terms & Conditions</u></html>");
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                termsLink.setText("Terms & Conditions");
            }
        });
        
        termsPanel.add(termsCheckbox);
        termsPanel.add(termsLink);
        
        // Login link panel
        JPanel loginLinkPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        loginLinkPanel.setOpaque(false);
        
        JLabel loginPromptLabel = new JLabel("Already have an account?");
        loginPromptLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        loginPromptLabel.setForeground(TEXT_SECONDARY);
        
        goToLoginLink = new JLabel("Sign In");
        goToLoginLink.setFont(new Font("Segoe UI", Font.BOLD, 14));
        goToLoginLink.setForeground(PRIMARY_COLOR);
        goToLoginLink.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Add hover effect to login link
        goToLoginLink.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                goToLoginLink.setText("<html><u>Sign In</u></html>");
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                goToLoginLink.setText("Sign In");
            }
        });
        
        loginLinkPanel.add(loginPromptLabel);
        loginLinkPanel.add(Box.createHorizontalStrut(5));
        loginLinkPanel.add(goToLoginLink);
        
        // Add components to form panel with spacing
        formPanel.add(usernameFieldPanel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        formPanel.add(passwordFieldPanel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        formPanel.add(confirmPasswordFieldPanel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        formPanel.add(termsPanel);
        formPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        formPanel.add(registerButton);
        
        // Add all components to content panel
        contentPanel.add(headerPanel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        contentPanel.add(formPanel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        contentPanel.add(loginLinkPanel);
        
        // Center the content in the register panel
        registerPanel.add(new JPanel(new FlowLayout(FlowLayout.CENTER)) {
            {
                setOpaque(false);
                add(contentPanel);
            }
        }, BorderLayout.CENTER);
        
        // Add action listeners
        registerButton.addActionListener(e -> {
            if (!termsCheckbox.isSelected()) {
                showError("You must agree to the Terms & Conditions");
                return;
            }
            registerButton.setText("Creating Account...");
            registerButton.setEnabled(false);
            attemptRegister();
        });
        
        goToLoginLink.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                showLoginPanel();
            }
        });
        
        // Enter key for register
        regConfirmPasswordField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    registerButton.doClick();
                }
            }
        });
        
        // Terms link action
        termsLink.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                JDialog termsDialog = new JDialog(frame, "Terms & Conditions", true);
                termsDialog.setSize(500, 400);
                termsDialog.setLocationRelativeTo(frame);
                
                JPanel dialogContent = new JPanel(new BorderLayout());
                dialogContent.setBackground(BG_DARK);
                dialogContent.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
                
                JTextPane termsText = new JTextPane();
                termsText.setEditable(false);
                termsText.setBackground(BG_DARK);
                termsText.setForeground(TEXT_PRIMARY);
                termsText.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                termsText.setText("Terms and Conditions for UniChat\n\n" +
                        "1. Acceptance of Terms\n" +
                        "By using UniChat, you agree to these Terms & Conditions.\n\n" +
                        "2. Privacy Policy\n" +
                        "Your data is protected according to our Privacy Policy.\n\n" +
                        "3. Code of Conduct\n" +
                        "- Be respectful to other users\n" +
                        "- No harassment or bullying\n" +
                        "- No sharing of inappropriate content\n" +
                        "- No spamming or flooding the chat\n\n" +
                        "4. Account Security\n" +
                        "You are responsible for maintaining the security of your account.");
                
                JScrollPane scrollPane = new JScrollPane(termsText);
                scrollPane.setBorder(BorderFactory.createEmptyBorder());
                scrollPane.getVerticalScrollBar().setUI(new ModernScrollBarUI());
                
                JButton closeButton = createAnimatedButton("Close", BG_BUTTON, TEXT_PRIMARY);
                closeButton.addActionListener(event -> termsDialog.dispose());
                
                dialogContent.add(scrollPane, BorderLayout.CENTER);
                dialogContent.add(closeButton, BorderLayout.SOUTH);
                
                termsDialog.getContentPane().add(dialogContent);
                termsDialog.setVisible(true);
            }
        });
    }
    
    private void createChatPanel() {
        chatPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                
                // Create subtle gradient background
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                
                int w = getWidth();
                int h = getHeight();
                Color color1 = new Color(18, 18, 18);
                Color color2 = new Color(25, 25, 25);
                GradientPaint gp = new GradientPaint(0, 0, color1, w, h, color2);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, w, h);
                
                g2d.dispose();
            }
        };
        
        // No border on the main panel - we'll add borders to the internal components
        chatPanel.setBorder(null);

        // Top panel (Header) with solid background
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(25, 25, 33));
        topPanel.setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15));

        // Create app logo with animation
        JPanel logoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        logoPanel.setOpaque(false);
        
        JLabel logoIcon = new JLabel("🌐");
        logoIcon.setFont(new Font("Segoe UI", Font.PLAIN, 22));
        logoIcon.setForeground(PRIMARY_COLOR);
        
        JLabel appTitleLabel = new JLabel("UniChat");
        appTitleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        appTitleLabel.setForeground(PRIMARY_COLOR);
        
        logoPanel.add(logoIcon);
        logoPanel.add(appTitleLabel);
        
        // Status and time panel
        JPanel statusTimePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        statusTimePanel.setOpaque(false);
        
        statusLabel = new JLabel(" ");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        statusLabel.setForeground(TEXT_SECONDARY);
        // Add status indicator circle
        statusLabel.setIcon(createStatusIcon(ONLINE_COLOR, 10));
        
        timeLabel = new JLabel("00:00:00");
        timeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        timeLabel.setForeground(TEXT_SECONDARY);
        timeLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        
        statusTimePanel.add(statusLabel);
        statusTimePanel.add(timeLabel);

        topPanel.add(logoPanel, BorderLayout.WEST);
        topPanel.add(statusTimePanel, BorderLayout.EAST);

        // Center panel (Chat Area and User List) with split pane
        JSplitPane centerPanel = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        centerPanel.setOpaque(false);
        centerPanel.setDividerLocation(650);
        centerPanel.setContinuousLayout(true);
        centerPanel.setDividerSize(2);
        centerPanel.setBorder(null);
        
        // Create a custom divider
        centerPanel.setUI(new BasicSplitPaneUI() {
            @Override
            public BasicSplitPaneDivider createDefaultDivider() {
                return new BasicSplitPaneDivider(this) {
                    @Override
                    public void paint(Graphics g) {
                        g.setColor(new Color(50, 50, 60));
                        g.fillRect(0, 0, this.getWidth(), this.getHeight());
                    }
                };
            }
        });
        
        // Fix for the uneven border - reset the main panel border
        chatPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        
        // Add consistent border to the overall layout after components are added
        SwingUtilities.invokeLater(() -> {
            centerPanel.setBorder(BorderFactory.createLineBorder(new Color(50, 50, 60), 1));
        });

        // Chat area with custom styling
        chatPane = new JTextPane() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Paint custom background
                g2d.setColor(BG_DARK);
                g2d.fillRect(0, 0, getWidth(), getHeight());
                
                // Add subtle pattern
                g2d.setColor(new Color(30, 30, 30));
                for (int i = 0; i < getHeight(); i += 4) {
                    g2d.drawLine(0, i, getWidth(), i);
                }
                
                g2d.dispose();
                
                super.paintComponent(g);
            }
        };
        chatPane.setEditable(false);
        chatPane.setOpaque(false);
        chatPane.setForeground(TEXT_PRIMARY);
        chatPane.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        chatPane.setMargin(new Insets(15, 15, 15, 15));
        
        // Create a custom scroll pane for chat
        JScrollPane chatScrollPane = new JScrollPane(chatPane);
        chatScrollPane.setBorder(BorderFactory.createLineBorder(new Color(50, 50, 60), 1));
        chatScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        chatScrollPane.getVerticalScrollBar().setUI(new ModernScrollBarUI());
        chatScrollPane.getVerticalScrollBar().setPreferredSize(new Dimension(8, 0));
        chatScrollPane.setOpaque(false);
        chatScrollPane.getViewport().setOpaque(false);

        // User list panel with glassmorphism effect
        JPanel userListContainer = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                
                // Simple solid background
                g.setColor(new Color(30, 30, 38));
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        userListContainer.setOpaque(true);
        userListContainer.setBackground(new Color(28, 28, 35)); // Fallback color
        userListContainer.setBorder(BorderFactory.createLineBorder(new Color(50, 50, 60), 1));
        
        // Online users header with solid background
        JPanel usersHeaderPanel = new JPanel(new BorderLayout());
        usersHeaderPanel.setBackground(new Color(25, 25, 33));
        usersHeaderPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        usersHeaderPanel.setOpaque(true);
        
        // Add title
        JLabel usersHeader = new JLabel("Online Users");
        usersHeader.setFont(new Font("Segoe UI", Font.BOLD, 16));
        usersHeader.setForeground(TEXT_PRIMARY);
        
        // Add online count badge
        JLabel onlineCountLabel = new JLabel("0");
        onlineCountLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        onlineCountLabel.setForeground(Color.WHITE);
        onlineCountLabel.setOpaque(true);
        onlineCountLabel.setBackground(ONLINE_COLOR);
        onlineCountLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        // Make it round
        onlineCountLabel.setBorder(new EmptyBorder(3, 8, 3, 8) {
            @Override
            public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(ONLINE_COLOR);
                g2.fillRoundRect(x, y, width, height, 12, 12);
                g2.dispose();
            }
        });
        
        usersHeaderPanel.add(usersHeader, BorderLayout.WEST);
        usersHeaderPanel.add(onlineCountLabel, BorderLayout.EAST);
        
        // User list with custom cell renderer
        userListModel = new DefaultListModel<>();
        activeUsersList = new JList<>(userListModel);
        activeUsersList.setBackground(new Color(28, 28, 35)); // Opaque background matching the container
        activeUsersList.setForeground(TEXT_PRIMARY);
        activeUsersList.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        activeUsersList.setSelectionBackground(new Color(PRIMARY_COLOR.getRed(), PRIMARY_COLOR.getGreen(), PRIMARY_COLOR.getBlue(), 150));
        activeUsersList.setSelectionForeground(Color.WHITE);
        activeUsersList.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        activeUsersList.setFixedCellHeight(36);
        activeUsersList.setOpaque(true);
        
        // Custom cell renderer for users
        activeUsersList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JPanel panel = new JPanel(new BorderLayout());
                panel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
                
                if (isSelected) {
                    panel.setBackground(new Color(PRIMARY_COLOR.getRed(), PRIMARY_COLOR.getGreen(), PRIMARY_COLOR.getBlue(), 150));
                } else {
                    panel.setBackground(new Color(28, 28, 35)); // Match the container background
                }
                panel.setOpaque(true);
                
                // Status icon with ripple effect
                JLabel statusIcon = new JLabel();
                statusIcon.setIcon(createPulsingStatusIcon(ONLINE_COLOR, 8));
                statusIcon.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));
                
                // Username
                JLabel nameLabel = new JLabel(value.toString());
                nameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                nameLabel.setForeground(isSelected ? Color.WHITE : TEXT_PRIMARY);
                
                panel.add(statusIcon, BorderLayout.WEST);
                panel.add(nameLabel, BorderLayout.CENTER);
                
                return panel;
            }
        });

        JScrollPane userListScrollPane = new JScrollPane(activeUsersList);
        userListScrollPane.setBorder(BorderFactory.createEmptyBorder());
        userListScrollPane.getVerticalScrollBar().setUI(new ModernScrollBarUI());
        userListScrollPane.getVerticalScrollBar().setPreferredSize(new Dimension(6, 0));
        userListScrollPane.setOpaque(true);
        userListScrollPane.setBackground(new Color(28, 28, 35));
        userListScrollPane.getViewport().setOpaque(true);
        userListScrollPane.getViewport().setBackground(new Color(28, 28, 35));
        
        userListContainer.add(usersHeaderPanel, BorderLayout.NORTH);
        userListContainer.add(userListScrollPane, BorderLayout.CENTER);
        
        // Add components to split pane
        centerPanel.setLeftComponent(chatScrollPane);
        centerPanel.setRightComponent(userListContainer);
        
        // Create a wrapper panel with a uniform border
        JPanel wrapperPanel = new JPanel(new BorderLayout());
        wrapperPanel.setBorder(BorderFactory.createLineBorder(new Color(50, 50, 60), 1));
        wrapperPanel.add(centerPanel);

        // Bottom panel (Input Field and Send Button) with solid background
        JPanel bottomPanel = new JPanel(new BorderLayout(10, 0));
        bottomPanel.setBackground(new Color(25, 25, 33));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Custom text field with rounded corners
        messageField = new JTextField() {
            private final int leftPadding = 30;  // Reduced padding from 45 to 30
            
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BG_INPUT);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                // Create left padding
                g2.setClip(leftPadding, 0, getWidth() - leftPadding, getHeight());
                super.paintComponent(g);
                g2.dispose();
            }
            
            @Override
            public void setBorder(Border border) {
                // Use empty border for padding
                super.setBorder(BorderFactory.createEmptyBorder(10, leftPadding, 10, 15));
            }
            
            // Override getInsets to provide proper text positioning
            @Override
            public Insets getInsets() {
                return new Insets(10, leftPadding, 10, 15);
            }
        };
        messageField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        messageField.setOpaque(false);
        messageField.setForeground(TEXT_PRIMARY);
        messageField.setCaretColor(TEXT_PRIMARY);
        // Don't set margin here as we're handling it in getInsets and setBorder
        
        // Add placeholder text
        messageField.setText("Type a message...");
        messageField.setForeground(TEXT_SECONDARY);
        
        messageField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (messageField.getText().equals("Type a message...")) {
                    messageField.setText("");
                    messageField.setForeground(TEXT_PRIMARY);
                }
            }
            
            @Override
            public void focusLost(FocusEvent e) {
                if (messageField.getText().isEmpty()) {
                    messageField.setText("Type a message...");
                    messageField.setForeground(TEXT_SECONDARY);
                }
            }
        });

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttonPanel.setOpaque(false);
        
        // Create animated buttons
        JButton sendButton = createRoundIconButton("➤", "Send", PRIMARY_COLOR);
        
        JButton emoticonButton = createRoundIconButton("😊", "Emoticons", BG_BUTTON);
        
        JButton attachButton = createRoundIconButton("📎", "Attach File", BG_BUTTON);
        
        JButton logoutButton = createAnimatedButton("Logout", BG_BUTTON, TEXT_PRIMARY);
        logoutButton.setPreferredSize(new Dimension(90, 40));
        
        // Add buttons to panel
        buttonPanel.add(emoticonButton);
        buttonPanel.add(attachButton);
        buttonPanel.add(sendButton);
        buttonPanel.add(Box.createHorizontalStrut(10));
        buttonPanel.add(logoutButton);

        bottomPanel.add(messageField, BorderLayout.CENTER);
        bottomPanel.add(buttonPanel, BorderLayout.EAST);

        // Add panels to the main chat panel
        chatPanel.add(topPanel, BorderLayout.NORTH);
        chatPanel.add(wrapperPanel, BorderLayout.CENTER);
        chatPanel.add(bottomPanel, BorderLayout.SOUTH);

        // Add action listeners
        sendButton.addActionListener(e -> sendMessage());
        logoutButton.addActionListener(e -> logout());

        messageField.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    sendMessage();
                }
            }
        });
        
        // Add emoticon button functionality
        emoticonButton.addActionListener(e -> {
            JPopupMenu emojiMenu = new JPopupMenu();
            emojiMenu.setBackground(BG_CONTENT);
            emojiMenu.setBorder(BorderFactory.createLineBorder(BG_BUTTON));
            
            String[] emojis = {"😊", "😂", "😍", "👍", "🎉", "💡", "👋", "❤️", "🤔", "👏", "🙌", "🔥"};
            
            // Create emoji grid
            JPanel emojiPanel = new JPanel(new GridLayout(3, 4, 5, 5));
            emojiPanel.setBackground(BG_CONTENT);
            emojiPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
            
            for (String emoji : emojis) {
                JButton emojiButton = new JButton(emoji);
                emojiButton.setFont(new Font("Segoe UI", Font.PLAIN, 20));
                emojiButton.setFocusPainted(false);
                emojiButton.setBorderPainted(false);
                emojiButton.setContentAreaFilled(false);
                emojiButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
                
                emojiButton.addActionListener(event -> {
                    // Insert emoji at cursor position
                    messageField.replaceSelection(emoji);
                    emojiMenu.setVisible(false);
                    messageField.requestFocus();
                });
                
                emojiPanel.add(emojiButton);
            }
            
            emojiMenu.add(emojiPanel);
            emojiMenu.show(emoticonButton, 0, -emojiMenu.getPreferredSize().height);
        });
        
        // Update online count when user list changes
        userListModel.addListDataListener(new javax.swing.event.ListDataListener() {
            @Override
            public void intervalAdded(javax.swing.event.ListDataEvent e) {
                updateOnlineCount(onlineCountLabel);
            }
            
            @Override
            public void intervalRemoved(javax.swing.event.ListDataEvent e) {
                updateOnlineCount(onlineCountLabel);
            }
            
            @Override
            public void contentsChanged(javax.swing.event.ListDataEvent e) {
                updateOnlineCount(onlineCountLabel);
            }
        });

        // Initial setup
        updateStatus("Connected", ONLINE_COLOR);
    }
    
    // Update status display with color
    private void updateStatus(String status, Color color) {
        if (statusLabel != null) {
            statusLabel.setText(status);
            statusLabel.setForeground(color);
        }
    }
    
    // Update online count badge
    private void updateOnlineCount(JLabel countLabel) {
        countLabel.setText(String.valueOf(userListModel.getSize()));
    }
    
    // Create a round icon button
    private JButton createRoundIconButton(String text, String tooltip, Color bgColor) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                if (getModel().isPressed()) {
                    g2.setColor(bgColor.darker().darker());
                } else if (getModel().isRollover()) {
                    g2.setColor(bgColor.darker());
                } else {
                    g2.setColor(bgColor);
                }
                
                g2.fillOval(0, 0, getWidth(), getHeight());
                
                // Draw the text centered
                FontMetrics metrics = g2.getFontMetrics(getFont());
                int x = (getWidth() - metrics.stringWidth(getText())) / 2;
                int y = ((getHeight() - metrics.getHeight()) / 2) + metrics.getAscent();
                
                if (getModel().isPressed()) {
                    g2.translate(1, 1);
                }
                
                g2.setFont(getFont());
                g2.setColor(Color.WHITE);
                g2.drawString(getText(), x, y);
                
                g2.dispose();
            }
            
            @Override
            public Dimension getPreferredSize() {
                return new Dimension(40, 40);
            }
        };
        
        button.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setToolTipText(tooltip);
        
        return button;
    }
    
    // Create a pulsing status icon with ripple effect
    private Icon createPulsingStatusIcon(Color color, int size) {
        return new Icon() {
            private final Timer pulseTimer = new Timer();
            private float pulseSize = 0.0f;
            private boolean growing = true;
            private final float MAX_PULSE = 2.5f;
            private JComponent lastComponent;
            
            {
                // Start the pulse animation
                pulseTimer.scheduleAtFixedRate(new TimerTask() {
                    @Override
                    public void run() {
                        if (growing) {
                            pulseSize += 0.2f;
                            if (pulseSize >= MAX_PULSE) {
                                growing = false;
                            }
                        } else {
                            pulseSize -= 0.2f;
                            if (pulseSize <= 0) {
                                growing = true;
                            }
                        }
                        
                        // Repaint the component when pulse size changes
                        if (lastComponent != null) {
                            SwingUtilities.invokeLater(() -> lastComponent.repaint());
                        }
                    }
                }, 0, 75);
            }
            
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Store last component for repainting
                if (c instanceof JComponent) {
                    lastComponent = (JComponent) c;
                }
                
                // Draw ripple effect (outer circles with decreasing opacity)
                if (pulseSize > 0) {
                    float alpha = 0.7f - (pulseSize / MAX_PULSE) * 0.7f;
                    g2d.setColor(new Color(color.getRed()/255f, color.getGreen()/255f, color.getBlue()/255f, alpha));
                    int pulseRadius = (int)(size * (1.0f + pulseSize * 0.5f));
                    g2d.fillOval(x - (pulseRadius - size)/2, y - (pulseRadius - size)/2, pulseRadius, pulseRadius);
                }
                
                // Draw the actual status dot
                g2d.setColor(color);
                g2d.fillOval(x, y, size, size);
                g2d.dispose();
            }
            
            @Override
            public int getIconWidth() {
                return size;
            }
            
            @Override
            public int getIconHeight() {
                return size;
            }
        };
    }
    
    // Create a colored status icon (non-pulsing version for statusLabel)
    private Icon createStatusIcon(Color color, int size) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(color);
                g2d.fillOval(x, y, size, size);
                g2d.dispose();
            }
            
            @Override
            public int getIconWidth() {
                return size;
            }
            
            @Override
            public int getIconHeight() {
                return size;
            }
        };
    }
    
    private void connectAndAuthenticate(String username, String password, boolean isRetry) {
        this.username = username;
        
        // Simulate connection delay for better UX
        new Thread(() -> {
            try {
                Thread.sleep(800);
                SwingUtilities.invokeLater(() -> {
                    try {
                        socket = new Socket(SERVER_ADDRESS, SERVER_PORT);
                        out = new PrintWriter(socket.getOutputStream(), true);
                        in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                        
                        // Handle authentication in a separate thread
                        new Thread(() -> {
                            try {
                                String serverResponse;
                                while ((serverResponse = in.readLine()) != null) {
                                    if (serverResponse.equals("AUTH_REQUIRED")) {
                                        // Send login credentials
                                        out.println("LOGIN " + username + " " + password);
                                    } else if (serverResponse.startsWith("AUTH_SUCCESS")) {
                                        // Authentication successful
                                        String displayName = serverResponse.substring(12);
                                        this.displayName = displayName;
                                        
                                        SwingUtilities.invokeLater(() -> {
                                            // Reset login button
                                            loginButton.setEnabled(true);
                                            loginButton.setText("Login");
                                            
                                            // Switch to chat panel
                                            cardLayout.show(mainPanel, "chat");
                                            messageField.requestFocus();
                                            
                                            // Start message listener
                                            startMessageListener();
                                        });
                                        break;
                                    } else if (serverResponse.startsWith("AUTH_ERROR")) {
                                        // Authentication failed
                                        String errorMsg = serverResponse.substring(10);
                                        SwingUtilities.invokeLater(() -> {
                                            showError(errorMsg);
                                            loginButton.setEnabled(true);
                                            loginButton.setText("Login");
                                            statusLabel.setText("Login failed. Try again.");
                                        });
                                        
                                        // Close connection
                                        socket.close();
                                        break;
                                    }
                                }
                            } catch (IOException e) {
                                SwingUtilities.invokeLater(() -> {
                                    showError("Connection error: " + e.getMessage());
                                    loginButton.setEnabled(true);
                                    loginButton.setText("Login");
                                    statusLabel.setText("Connection error. Try again.");
                                });
                            }
                        }).start();
                        
                    } catch (IOException e) {
                        showError("Could not connect to the server at " + SERVER_ADDRESS + ":" + SERVER_PORT + 
                                "\nPlease make sure the server is running.");
                        loginButton.setEnabled(true);
                        loginButton.setText("Login");
                        statusLabel.setText("Connection failed. Try again.");
                    }
                });
            } catch (InterruptedException ex) {
                ex.printStackTrace();
            }
        }).start();
    }
    
    private void connectAndRegister(String username, String password, String email, String studentId, String displayName) {
        // Simulate connection delay for better UX
        new Thread(() -> {
            try {
                Thread.sleep(800);
                SwingUtilities.invokeLater(() -> {
                    try {
                        socket = new Socket(SERVER_ADDRESS, SERVER_PORT);
                        out = new PrintWriter(socket.getOutputStream(), true);
                        in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                        
                        // Handle registration in a separate thread
                        new Thread(() -> {
                            try {
                                String serverResponse;
                                while ((serverResponse = in.readLine()) != null) {
                                    if (serverResponse.equals("AUTH_REQUIRED")) {
                                        // Send registration details
                                        out.println("REGISTER " + username + " " + password + " " + 
                                                   email + " " + studentId + " " + displayName);
                                    } else if (serverResponse.startsWith("AUTH_SUCCESS")) {
                                        // Registration successful
                                        this.username = username;
                                        this.displayName = displayName;
                                        
                                        SwingUtilities.invokeLater(() -> {
                                            // Reset register button
                                            registerButton.setEnabled(true);
                                            registerButton.setText("Create Account");
                                            
                                            // Switch to chat panel
                                            cardLayout.show(mainPanel, "chat");
                                            messageField.requestFocus();
                                            
                                            // Start message listener
                                            startMessageListener();
                                        });
                                        break;
                                    } else if (serverResponse.startsWith("AUTH_ERROR")) {
                                        // Registration failed
                                        String errorMsg = serverResponse.substring(10);
                                        SwingUtilities.invokeLater(() -> {
                                            showError(errorMsg);
                                            registerButton.setEnabled(true);
                                            registerButton.setText("Create Account");
                                        });
                                        
                                        // Close connection
                                        socket.close();
                                        break;
                                    }
                                }
                            } catch (IOException e) {
                                SwingUtilities.invokeLater(() -> {
                                    showError("Connection error: " + e.getMessage());
                                    registerButton.setEnabled(true);
                                    registerButton.setText("Create Account");
                                });
                            }
                        }).start();
                        
                    } catch (IOException e) {
                        showError("Could not connect to the server at " + SERVER_ADDRESS + ":" + SERVER_PORT + 
                                "\nPlease make sure the server is running.");
                        registerButton.setEnabled(true);
                        registerButton.setText("Create Account");
                    }
                });
            } catch (InterruptedException ex) {
                ex.printStackTrace();
            }
        }).start();
    }
    
    private void startMessageListener() {
        // Start reading messages from server in a new thread
        new Thread(() -> {
            try {
                String serverMessage;
                while ((serverMessage = in.readLine()) != null) {
                    if (serverMessage.startsWith("USERS_LIST ")) {
                        // Update users list
                        String usersList = serverMessage.substring(11);
                        String[] users = usersList.split(",");
                        updateUsersList(users);
                    } else if (serverMessage.startsWith("SERVER: ")) {
                        // Server announcement
                        appendToChat("system", serverMessage.substring(8));
                    } else {
                        // Regular chat message
                        int colonIndex = serverMessage.indexOf(": ");
                        if (colonIndex > 0) {
                            String sender = serverMessage.substring(0, colonIndex);
                            String content = serverMessage.substring(colonIndex + 2);
                            appendToChat(sender, content);
                        } else {
                            appendToChat("system", serverMessage);
                        }
                    }
                }
            } catch (IOException e) {
                appendToChat("system", "Lost connection to server");
                // Try to reconnect
                SwingUtilities.invokeLater(() -> {
                    showError("Lost connection to server. Please login again.");
                    cardLayout.show(mainPanel, "login");
                });
            }
        }).start();
    }
    
    private void updateUsersList(String[] users) {
        SwingUtilities.invokeLater(() -> {
            userListModel.clear();
            for (String user : users) {
                userListModel.addElement(user);
            }
        });
    }
    
    private void appendToChat(String sender, String message) {
        SwingUtilities.invokeLater(() -> {
            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm");
            String timestamp = sdf.format(new Date());
            
            javax.swing.text.StyledDocument doc = chatPane.getStyledDocument();
            
            // Define styles
            javax.swing.text.Style timestampStyle = chatPane.addStyle("Timestamp", null);
            StyleConstants.setForeground(timestampStyle, new Color(100, 100, 100));
            StyleConstants.setFontSize(timestampStyle, 11);
            
            javax.swing.text.Style senderStyle = chatPane.addStyle("Sender", null);
            StyleConstants.setBold(senderStyle, true);
            
            javax.swing.text.Style messageStyle = chatPane.addStyle("Message", null);
            
            if (sender.equals("system")) {
                // System messages in gray italic
                StyleConstants.setForeground(senderStyle, new Color(120, 120, 120));
                StyleConstants.setItalic(senderStyle, true);
                StyleConstants.setForeground(messageStyle, new Color(120, 120, 120));
                StyleConstants.setItalic(messageStyle, true);
            } else if (sender.equals(displayName)) {
                // My messages in blue
                StyleConstants.setForeground(senderStyle, new Color(0, 102, 204));
            } else {
                // Other users' messages in dark color
                StyleConstants.setForeground(senderStyle, new Color(51, 51, 51));
            }
            
            try {
                doc.insertString(doc.getLength(), "[" + timestamp + "] ", timestampStyle);
                
                if (!sender.equals("system")) {
                    doc.insertString(doc.getLength(), sender + ": ", senderStyle);
                }
                
                doc.insertString(doc.getLength(), message + "\n", messageStyle);
                chatPane.setCaretPosition(doc.getLength());
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }
    
    private void sendMessage() {
        String message = messageField.getText().trim();
        if (!message.isEmpty() && out != null) {
            out.println(message);
            messageField.setText("");
        }
        messageField.requestFocus();
    }
    
    // Helper method to create image icons
    private ImageIcon createImageIcon(String path, String description) {
        try {
            return new ImageIcon(getClass().getResource(path), description);
        } catch (Exception e) {
            System.out.println("Couldn't find icon: " + path);
            return null;
        }
    }
    
    // Custom ScrollBar UI for modern look
    private class ModernScrollBarUI extends BasicScrollBarUI {
        @Override
        protected void configureScrollBarColors() {
            this.thumbColor = BG_BUTTON;
            this.trackColor = BG_DARK;
        }
        
        @Override
        protected JButton createDecreaseButton(int orientation) {
            return createZeroButton();
        }
        
        @Override
        protected JButton createIncreaseButton(int orientation) {
            return createZeroButton();
        }
        
        private JButton createZeroButton() {
            JButton button = new JButton();
            button.setPreferredSize(new Dimension(0, 0));
            button.setMinimumSize(new Dimension(0, 0));
            button.setMaximumSize(new Dimension(0, 0));
            return button;
        }
        
        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle thumbBounds) {
            if (thumbBounds.isEmpty() || !scrollbar.isEnabled()) {
                return;
            }
            
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            g2.setColor(thumbColor);
            g2.fillRoundRect(thumbBounds.x, thumbBounds.y, 
                    thumbBounds.width, thumbBounds.height, 
                    8, 8);
            
            g2.dispose();
        }
    }

    // --- Stub methods for actions --- 
    
    private void attemptLogin() {
        // Get user input
        String username = loginUsernameField.getText().trim();
        String password = new String(loginPasswordField.getPassword());
        
        // Validate input
        if (username.isEmpty() || password.isEmpty()) {
            showError("Username and password cannot be empty");
            return;
        }
        
        // Update UI to show login in progress
        loginButton.setText("Connecting...");
        loginButton.setEnabled(false);
        
        // Attempt to connect and authenticate
        connectAndAuthenticate(username, password, false);
    }

    private void attemptRegister() {
        // Get user input
        String username = regUsernameField.getText().trim();
        String password = new String(regPasswordField.getPassword());
        String confirmPassword = new String(regConfirmPasswordField.getPassword());
        
        // Validate input
        if (username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            showError("All fields are required");
            return;
        }
        
        if (!password.equals(confirmPassword)) {
            showError("Passwords do not match");
            return;
        }
        
        if (username.length() < 3) {
            showError("Username must be at least 3 characters");
            return;
        }
        
        if (password.length() < 6) {
            showError("Password must be at least 6 characters");
            return;
        }
        
        // Update UI to show registration in progress
        registerButton.setText("Creating Account...");
        registerButton.setEnabled(false);
        
        // Using username as display name for simplicity
        // Email and studentId are placeholder values for now
        connectAndRegister(username, password, "student@example.com", "1234567", username);
    }

    private void showLoginPanel() {
        animatePanelTransition("login");
    }

    private void showRegisterPanel() {
        animatePanelTransition("register");
    }

    private void showLoadingPanel(String message) {
        if (loadingLabel != null) {
            loadingLabel.setText(message);
        }
        animatePanelTransition("loading");
    }

    private void logout() {
        // TODO: Implement logout logic (send message to server, close socket)
        System.out.println("Logout requested...");
        try {
            if (socket != null && !socket.isClosed()) {
                out.println("LOGOUT"); // Inform the server
                socket.close(); // Close the connection
            }
        } catch (IOException e) {
            System.err.println("Error closing socket during logout: " + e.getMessage());
        } finally {
            // Always switch back to login panel
            cardLayout.show(mainPanel, "login");
            // Clear sensitive fields
            loginUsernameField.setText("");
            loginPasswordField.setText("");
            regUsernameField.setText("");
            regPasswordField.setText("");
            regConfirmPasswordField.setText("");
            chatPane.setText(""); // Clear chat area
            userListModel.clear(); // Clear user list
            updateStatus("Disconnected", ERROR_COLOR);
        }
    }
    
    // --- End Stub Methods ---
}  