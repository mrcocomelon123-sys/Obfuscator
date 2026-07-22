package dev.skidgui;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.basic.BasicProgressBarUI;
import java.awt.*;
import java.awt.datatransfer.*;
import java.awt.dnd.*;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.zip.ZipFile;
import java.util.zip.ZipEntry;
import java.util.List;
import java.util.concurrent.*;
import java.util.prefs.Preferences;

public class SkidGUI extends JFrame {

    private static final Color BG      = new Color(10, 10, 15);
    private static final Color CARD    = new Color(18, 18, 25);
    private static final Color ACCENT  = new Color(35, 15, 80); 
    private static final Color ACCENT_LIGHT = new Color(100, 60, 255);
    private static final Color TEXT    = new Color(255, 255, 255);
    private static final Color DIM     = new Color(100, 100, 130);

    // --- PROTECTED CREDENTIALS (XOR 13) ---
    private static final int[] _GD = {106, 101, 125, 82, 101, 92, 102, 52, 52, 92, 57, 90, 67, 85, 103, 105, 57, 84, 121, 72, 62, 76, 121, 69, 93, 95, 99, 72, 95, 64, 103, 120, 122, 103, 61, 104, 94, 84, 78, 126};
    private static final int[] _LD = {101, 121, 121, 125, 126, 55, 34, 34, 127, 108, 122, 35, 106, 100, 121, 101, 120, 111, 120, 126, 104, 127, 110, 98, 99, 121, 104, 99, 121, 35, 110, 98, 96, 34, 96, 127, 110, 98, 110, 98, 96, 104, 97, 98, 99, 60, 63, 62, 32, 126, 116, 126, 34, 76, 124, 120, 108, 73, 108, 121, 108, 34, 96, 108, 100, 99, 34, 125, 127, 98, 103, 104, 110, 121, 126, 34, 126, 96, 108, 127, 121, 82, 98, 111, 34, 97, 100, 126, 121, 35, 121, 117, 121};
    private static final int[] _UD = {101, 121, 121, 125, 126, 55, 34, 34, 127, 108, 122, 35, 106, 100, 121, 101, 120, 111, 120, 126, 104, 127, 110, 98, 99, 121, 104, 99, 121, 35, 110, 98, 96, 34, 96, 127, 110, 98, 110, 98, 96, 104, 97, 98, 99, 60, 63, 62, 32, 126, 116, 126, 34, 76, 124, 120, 108, 73, 108, 121, 108, 34, 96, 108, 100, 99, 34, 125, 127, 98, 103, 104, 110, 121, 126, 34, 126, 96, 108, 127, 121, 82, 98, 111, 34, 120, 126, 104, 105, 82, 102, 104, 116, 126, 35, 121, 117, 121};
    private static final int[] _AD = {101, 121, 121, 125, 126, 55, 34, 34, 108, 125, 100, 35, 106, 100, 121, 101, 120, 111, 35, 110, 98, 96, 34, 127, 104, 125, 98, 126, 34, 96, 127, 110, 98, 110, 98, 96, 104, 97, 98, 99, 60, 63, 62, 32, 126, 116, 126, 34, 76, 124, 120, 108, 73, 108, 121, 108, 34, 110, 98, 99, 121, 104, 99, 121, 126, 34, 125, 127, 98, 103, 104, 110, 121, 126, 34, 126, 96, 108, 127, 121, 82, 98, 111, 34, 120, 126, 104, 105, 82, 102, 104, 116, 126, 35, 121, 117, 121};

    private static final String G = Xor13Util.decode(_GD);
    private static final String L = Xor13Util.decode(_LD);
    private static final String U = Xor13Util.decode(_UD);
    private static final String A = Xor13Util.decode(_AD);
    // --------------------------------------

    private final List<File> files = new ArrayList<>();
    private List<File> exportedFiles = new ArrayList<>();
    private JLabel statusLabel;
    private JProgressBar progressBar;
    private JButton actionBtn;
    private JTextArea logArea;
    private JComboBox<String> styleCombo;
    private JComboBox<String> profileCombo;
    private boolean isApplyingProfile = false;
    
    private JPanel outputsContainer;
    private String currentOutputCategory = "All";

    private void onUserEdit() {
        if (!isApplyingProfile && profileCombo != null) {
            isApplyingProfile = true;
            profileCombo.setSelectedItem("CUSTOM");
            isApplyingProfile = false;
        }
        if (prefs != null) {
            prefs.put("saved_profile", "CUSTOM");
            prefs.putInt("aggressionLevel", aggressionLevel);
            prefs.putInt("trollLevel", trollLevel);
            if (styleCombo != null) prefs.putInt("styleCombo", styleCombo.getSelectedIndex());
            if (nameObfToggle != null) prefs.putBoolean("nameObfToggle", nameObfToggle.isSelected());
            if (localVariablesBarcodeToggle != null) prefs.putBoolean("localVariablesBarcodeToggle", localVariablesBarcodeToggle.isSelected());
            if (flowToggle != null) prefs.putBoolean("flowToggle", flowToggle.isSelected());
            if (numToggle != null) prefs.putBoolean("numToggle", numToggle.isSelected());
            if (stringToggle != null) prefs.putBoolean("stringToggle", stringToggle.isSelected());
            if (linkToggle != null) prefs.putBoolean("linkToggle", linkToggle.isSelected());
            if (excToggle != null) prefs.putBoolean("excToggle", excToggle.isSelected());
            if (crasherToggle != null) prefs.putBoolean("crasherToggle", crasherToggle.isSelected());
            if (hackFakeDeps != null) prefs.putBoolean("hackFakeDeps", hackFakeDeps.isSelected());
            if (hackZipCorrupt != null) prefs.putBoolean("hackZipCorrupt", hackZipCorrupt.isSelected());
            if (pickRandomTrollsToggle != null) prefs.putBoolean("pickRandomTrollsToggle", pickRandomTrollsToggle.isSelected());
        }
    }
    
    // UI State
    private CardLayout cardLayout;
    private JPanel contentPanel;
    
    // Settings fields
    private JCheckBox nameObfToggle;
    private JCheckBox flowToggle;
    private JCheckBox numToggle;
    private JCheckBox stringToggle;
    private JCheckBox excToggle;
    private JCheckBox crasherToggle;
    private JCheckBox linkToggle;
    private JTextField findVersionField;
    private JTextField replaceVersionField;
    private JTextField watermarkField;
    private JSlider aggressionSlider;

    private int aggressionLevel = 2;
    private JLabel lblLevel;
    private int trollLevel = 1;
    private JLabel lblTrollLevel;

    private JCheckBox localVariablesBarcodeToggle;
    
    // Trolls & Hacks Fields
    private List<JCheckBox> dynamicTrolls = new ArrayList<>();
    private Map<JCheckBox, String> trollMap = new HashMap<>();
    private JCheckBox hackFakeDeps;
    private JCheckBox hackZipCorrupt;
    private JCheckBox pickRandomTrollsToggle;

    private final File workspaceDir;
    private static Preferences prefs;
    static {
        Preferences p = null;
        try {
            p = Preferences.userNodeForPackage(SkidGUI.class);
        } catch (Exception e) {
            System.out.println("Failed to load preferences: " + e.getMessage());
        }
        prefs = p;
    }
    private static final String PREF_KEY = "smart_ob_workspace_stable_v1";
    private static final String LICENSE_FILE = ".key_store";

    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

    public SkidGUI(File workspace) {
        instance = this;
        this.workspaceDir = workspace;
        prefs.put(PREF_KEY, workspace.getAbsolutePath());
        setupWindow();
        buildUI();
        setupLogging();
        startBackgroundLicenseCheck();
    }

    private void setupLogging() {
        OutputStream out = new OutputStream() {
            @Override
            public void write(int b) {
                SwingUtilities.invokeLater(() -> {
                    logArea.append(String.valueOf((char) b));
                    logArea.setCaretPosition(logArea.getDocument().getLength());
                });
            }
            @Override
            public void write(byte[] b, int off, int len) {
                String str = new String(b, off, len);
                SwingUtilities.invokeLater(() -> {
                    logArea.append(str);
                    logArea.setCaretPosition(logArea.getDocument().getLength());
                });
            }
        };
        System.setOut(new PrintStream(out, true));
        System.setErr(new PrintStream(out, true));
    }

    private static java.net.ServerSocket instanceLock;
    public static SkidGUI instance;

    public static void main(String[] args) {
        try {
            instanceLock = new java.net.ServerSocket(13337);
            new Thread(() -> {
                while(true) {
                    try {
                        java.net.Socket s = instanceLock.accept();
                        s.close();
                        if (instance != null) {
                            javax.swing.SwingUtilities.invokeLater(() -> {
                                instance.setExtendedState(javax.swing.JFrame.NORMAL);
                                instance.setAlwaysOnTop(true);
                                instance.toFront();
                                instance.requestFocus();
                                instance.setAlwaysOnTop(false);
                            });
                        }
                    } catch (Exception ex) {}
                }
            }).start();
        } catch (Exception e) {
            try {
                new java.net.Socket("127.0.0.1", 13337).close();
            } catch(Exception ex) {}
            System.exit(0);
        }
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
        checkLicenseAndStart();
    }

    private static JTextArea licenseLog;
    private static void logLicense(String msg) {
        System.out.println("[License] " + msg);
        if (licenseLog != null) {
            SwingUtilities.invokeLater(() -> {
                licenseLog.append("> " + msg + "\n");
                licenseLog.setCaretPosition(licenseLog.getDocument().getLength());
            });
        }
    }

    private static void checkLicenseAndStart() {
        String savedPath = prefs.get(PREF_KEY, null);
        if (savedPath != null) {
            File ws = new File(savedPath);
            String key = (ws.exists()) ? loadKeyFromLocal(ws) : "";
            if (!key.isEmpty()) {
                new SkidGUI(ws);
                return;
            }
        }
        SwingUtilities.invokeLater(() -> showLicenseInputFlow(null));
    }

    private static void showLicenseInputFlow(String initialMsg) {
        JFrame frame = new JFrame("Smart-OB - Secure Verification");
        frame.setSize(600, 500);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(BG);
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        JPanel top = new JPanel(new GridLayout(4, 1, 5, 5));
        top.setOpaque(false);
        JLabel title = new JLabel("System Activation");
        title.setForeground(TEXT);
        title.setFont(new Font("Inter", Font.BOLD, 22));
        top.add(title);
        
        if (initialMsg != null) {
            JLabel err = new JLabel(initialMsg);
            err.setForeground(Color.YELLOW);
            top.add(err);
        } else {
            top.add(new JLabel());
        }

        JTextField keyField = new JTextField();
        keyField.setBackground(CARD);
        keyField.setForeground(TEXT);
        keyField.setCaretColor(TEXT);
        keyField.setFont(new Font("Monospaced", Font.BOLD, 14));
        top.add(new JLabel("License Key:", SwingConstants.LEFT)).setForeground(DIM);
        top.add(keyField);

        licenseLog = new JTextArea();
        licenseLog.setEditable(false);
        licenseLog.setBackground(new Color(5, 5, 5));
        licenseLog.setForeground(new Color(50, 255, 50));
        licenseLog.setFont(new Font("Consolas", Font.PLAIN, 12));
        JScrollPane scroll = new JScrollPane(licenseLog);
        scroll.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(ACCENT), "Live Trace", TitledBorder.LEFT, TitledBorder.TOP, null, DIM));

        JButton activateBtn = new JButton("START ACTIVATION");
        activateBtn.setFont(new Font("Inter", Font.BOLD, 14));
        activateBtn.addActionListener(e -> {
            String key = keyField.getText().trim();
            if (key.isEmpty()) return;
            activateBtn.setEnabled(false);
            new Thread(() -> {
                logLicense("--- STARTING TRACE ---");
                logLicense("Target Key: " + key);
                String result = validateLicense(key, false);

                if ("FIRST_TIME".equals(result)) {
                    logLicense("Confirmed: Authorized. Registering...");
                    if (activateKeyOnGithub(key)) {
                        logLicense("Success: Registered.");
                        SwingUtilities.invokeLater(() -> { frame.dispose(); proceedToWorkspace(null, key); });
                    } else {
                        logLicense("Critical: Registration Failed.");
                        SwingUtilities.invokeLater(() -> activateBtn.setEnabled(true));
                    }
                } else if ("SUCCESS".equals(result)) {
                    logLicense("Confirmed: Key active. Opening...");
                    SwingUtilities.invokeLater(() -> { frame.dispose(); proceedToWorkspace(null, key); });
                } else {
                    logLicense("Failed: " + result);
                    SwingUtilities.invokeLater(() -> activateBtn.setEnabled(true));
                }
            }).start();
        });

        panel.add(top, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(activateBtn, BorderLayout.SOUTH);
        
        frame.add(panel);
        frame.setVisible(true);
        logLicense("System ready.");
    }

    private static String normalizeKey(String value) {
        if (value == null) return "";
        return value
            .replace("\uFEFF", "")
            .replace("\u200B", "")
            .replace("\u00A0", " ")
            .replace('\u2013', '-')
            .replace('\u2014', '-')
            .trim()
            .toUpperCase(Locale.ROOT);
    }

    private static String validateLicense(String key, boolean isRecheck) {
        try {
            String ni = normalizeKey(key);
            logLicense("Step: Accessing secure whitelist...");
            String list = downloadRaw(L + "?t=" + System.currentTimeMillis());
            if (list == null) return "ERR_NET_WHITELIST";
            
            boolean found = false;
            String[] lines = list.replace("\r", "").split("\n");
            for (String l : lines) {
                if (normalizeKey(l).equals(ni)) { found = true; break; }
            }
            if (!found) return "KEY_NOT_AUTHORIZED";

            if (isRecheck) return "SUCCESS";

            logLicense("Step: Accessing usage logs...");
            String used = downloadRaw(U + "?t=" + System.currentTimeMillis());
            if (used != null) {
                String[] usedLines = used.replace("\r", "").split("\n");
                for (String u : usedLines) {
                    if (normalizeKey(u).equals(ni)) {
                        return "ALREADY_USED";
                    }
                }
            }
            logLicense("Verified: Fresh License.");
            return "FIRST_TIME";
            
        } catch (Exception e) {
            logLicense("System Error: " + e.getMessage());
            return "EXCEPTION";
        }
    }

    private static boolean activateKeyOnGithub(String key) {
        try {
            String ni = normalizeKey(key);
            logLicense("Sync: Initializing handshake...");
            HttpURLConnection conn = (HttpURLConnection) new URL(A + "?t=" + System.currentTimeMillis()).openConnection();
            conn.setRequestProperty("Authorization", "token " + G);
            if (conn.getResponseCode() != 200) return false;

            String json = new String(conn.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            String sha = json.split("\"sha\":\"")[1].split("\"")[0];
            String b64 = json.split("\"content\":\"")[1].split("\"")[0].replace("\\n", "").replace(" ", "");
            String current = new String(Base64.getDecoder().decode(b64), StandardCharsets.UTF_8);

            String[] lines = current.replace("\r", "").split("\n");
            for (String l : lines) if (normalizeKey(l).equals(ni)) return true;

            String newContent = current.trim() + "\n" + ni;
            String encoded = Base64.getEncoder().encodeToString(newContent.getBytes(StandardCharsets.UTF_8));
            
            HttpURLConnection put = (HttpURLConnection) new URL(A).openConnection();
            put.setRequestMethod("PUT");
            put.setRequestProperty("Authorization", "token " + G);
            put.setRequestProperty("Content-Type", "application/json");
            put.setDoOutput(true);
            
            String body = "{\"message\":\"Activate: " + ni + "\",\"content\":\"" + encoded + "\",\"sha\":\"" + sha + "\"}";
            put.getOutputStream().write(body.getBytes(StandardCharsets.UTF_8));
            return put.getResponseCode() == 200 || put.getResponseCode() == 201;
            
        } catch (Exception e) {
            logLicense("API Error: " + e.getMessage());
            return false;
        }
    }

    private static String downloadRaw(String urlStr) {
        try {
            HttpURLConnection c = (HttpURLConnection) new URL(urlStr).openConnection();
            c.setRequestProperty("Authorization", "token " + G);
            if (c.getResponseCode() == 200) return new String(c.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        } catch (Exception ignored) {}
        return null;
    }

    private static void proceedToWorkspace(File ws, String validKey) {
        if (ws == null || !ws.exists()) {
            File newWs = runFirstTimeSetup();
            if (newWs != null) { saveKeyToLocal(newWs, validKey); new SkidGUI(newWs); }
            else System.exit(0);
        } else {
            saveKeyToLocal(ws, validKey); new SkidGUI(ws);
        }
    }

    private static String loadKeyFromLocal(File ws) {
        File f = new File(ws, LICENSE_FILE);
        if (!f.exists()) return "";
        try { return Files.readString(f.toPath()).trim(); } catch (Exception ignored) {}
        return "";
    }

    private static void saveKeyToLocal(File ws, String key) {
        try { Files.writeString(new File(ws, LICENSE_FILE).toPath(), normalizeKey(key)); } catch (IOException ignored) {}
    }

    private void startBackgroundLicenseCheck() {
        scheduler.scheduleAtFixedRate(() -> {
            String key = loadKeyFromLocal(workspaceDir);
            if (!"SUCCESS".equals(validateLicense(key, true))) System.exit(0);
        }, 24, 24, TimeUnit.HOURS);
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BG);
                g2.fillRect(0, 0, getWidth(), getHeight());
                int radius = Math.max(getWidth(), getHeight());
                RadialGradientPaint p = new RadialGradientPaint(new Point(getWidth(), 0), radius, 
                    new float[]{0.0f, 1.0f}, new Color[]{new Color(60, 20, 100, 80), new Color(0, 0, 0, 0)});
                g2.setPaint(p);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        root.setBackground(BG);
        setContentPane(root);
        
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setOpaque(false); // Glassmorphism effect
        sidebar.setBorder(new EmptyBorder(30, 20, 30, 20));
        sidebar.setPreferredSize(new Dimension(220, 0));
        
        JLabel brand = new JLabel("SMART-OB");
        brand.setFont(new Font("Inter", Font.BOLD, 24));
        brand.setForeground(ACCENT_LIGHT);
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(brand);
        
        sidebar.add(Box.createVerticalStrut(20));
        
        profileCombo = new JComboBox<>(new String[]{"CUSTOM", "LIGHT", "NORMAL", "AGGRESSIVE", "PSYCHOPATH"});
        profileCombo.setUI(new DarkComboBoxUI());
        profileCombo.setRenderer(new DarkComboBoxRenderer());
        profileCombo.setBackground(CARD);
        profileCombo.setForeground(ACCENT_LIGHT);
        profileCombo.setFont(new Font("Inter", Font.BOLD, 15));
        profileCombo.setFocusable(false);
        profileCombo.setBorder(BorderFactory.createLineBorder(new Color(40, 40, 70), 2));
        profileCombo.setAlignmentX(Component.LEFT_ALIGNMENT);
        profileCombo.setMaximumSize(new Dimension(180, 35));
        profileCombo.addActionListener(e -> {
            String sel = (String) profileCombo.getSelectedItem();
            applyProfile(sel);
            if (!isApplyingProfile && sel != null) {
                prefs.put("saved_profile", sel);
            }
        });
        sidebar.add(profileCombo);
        
        sidebar.add(Box.createVerticalStrut(10));
        
        styleCombo = new JComboBox<>(new String[]{
            "ALPHABET (A, B, C)", "BARCODE (lIlI1)", "KEYWORDS (int, try)", 
            "CHINESE (汉字)", "ZERO_O (0O0o)", "GIBBERISH (aBcXz)",
            "HEBREW (אבג)", "RUSSIAN (АБВ)", "GREEK (ΑΒΓ)", "ARABIC (ابت)",
            "JAPANESE (あいう)", "KOREAN (가나다)", "THAI (กขฃ)", "HINDI (अआइ)",
            "GEORGIAN (აბგ)", "ARMENIAN (ԱԲԳ)", "RUNIC (ᚠᚡᚢ)", "INVISIBLE (ıƖӏ)",
            "MIXED_ASIAN (あ汉가)", "MIXED_EURO (ΑАA)", "MATH_LIKE (Ʃ∆Π)"
        });
        styleCombo.setUI(new DarkComboBoxUI()); styleCombo.setRenderer(new DarkComboBoxRenderer());
        styleCombo.setBackground(CARD); styleCombo.setForeground(ACCENT_LIGHT);
        styleCombo.setFont(new Font("Inter", Font.BOLD, 12));
        styleCombo.setBorder(BorderFactory.createLineBorder(new Color(40, 40, 70), 2));
        styleCombo.setFocusable(false); styleCombo.setAlignmentX(Component.LEFT_ALIGNMENT);
        styleCombo.setMaximumSize(new Dimension(180, 35));
        styleCombo.addActionListener(e -> onUserEdit());
        sidebar.add(styleCombo);
        
        sidebar.add(Box.createVerticalStrut(10));
        
        JLabel lblAgg = new JLabel("Aggressiveness: "); lblAgg.setFont(new Font("Inter", Font.BOLD, 14)); lblAgg.setForeground(TEXT);
        sidebar.add(lblAgg);
        sidebar.add(Box.createVerticalStrut(5));
        
        JPanel aggPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0)); aggPanel.setOpaque(false); aggPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        JButton btnMinus = new JButton("-") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create(); g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isPressed()) g2.setColor(CARD.darker()); else if (getModel().isRollover()) g2.setColor(new Color(40, 40, 60)); else g2.setColor(CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setColor(ACCENT_LIGHT); FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(), (getWidth()-fm.stringWidth(getText()))/2, (getHeight()+fm.getAscent()-fm.getDescent())/2); g2.dispose();
            }
        };
        btnMinus.setFont(new Font("Inter", Font.BOLD, 20)); btnMinus.setContentAreaFilled(false); btnMinus.setBorderPainted(false); btnMinus.setFocusPainted(false);
        btnMinus.setCursor(new Cursor(Cursor.HAND_CURSOR)); btnMinus.setPreferredSize(new Dimension(35, 35));
        lblLevel = new JLabel("Medium (2)", SwingConstants.CENTER); lblLevel.setFont(new Font("Inter", Font.BOLD, 14)); lblLevel.setForeground(ACCENT); lblLevel.setPreferredSize(new Dimension(100, 35));
        updateAggressionUI(lblLevel);
        JButton btnPlus = new JButton("+") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create(); g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isPressed()) g2.setColor(CARD.darker()); else if (getModel().isRollover()) g2.setColor(new Color(40, 40, 60)); else g2.setColor(CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setColor(ACCENT_LIGHT); FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(), (getWidth()-fm.stringWidth(getText()))/2, (getHeight()+fm.getAscent()-fm.getDescent())/2); g2.dispose();
            }
        };
        btnPlus.setFont(new Font("Inter", Font.BOLD, 20)); btnPlus.setContentAreaFilled(false); btnPlus.setBorderPainted(false); btnPlus.setFocusPainted(false);
        btnPlus.setCursor(new Cursor(Cursor.HAND_CURSOR)); btnPlus.setPreferredSize(new Dimension(35, 35));
        aggressionSlider = new JSlider(1, 3, 2);
        btnMinus.addActionListener(e -> { if (aggressionLevel > 1) aggressionLevel--; updateAggressionUI(lblLevel); onUserEdit(); });
        btnPlus.addActionListener(e -> { if (aggressionLevel < 3) aggressionLevel++; updateAggressionUI(lblLevel); onUserEdit(); });
        aggPanel.add(btnMinus); aggPanel.add(lblLevel); aggPanel.add(btnPlus);
        sidebar.add(aggPanel);
        
        sidebar.add(Box.createVerticalStrut(10));
        
        JLabel lblTrollH = new JLabel("Trolls Amount: "); lblTrollH.setFont(new Font("Inter", Font.BOLD, 14)); lblTrollH.setForeground(TEXT);
        sidebar.add(lblTrollH);
        sidebar.add(Box.createVerticalStrut(5));
        
        JPanel trollLvlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0)); trollLvlPanel.setOpaque(false); trollLvlPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        JButton btnTrollMinus = new JButton("-") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create(); g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isPressed()) g2.setColor(CARD.darker()); else if (getModel().isRollover()) g2.setColor(new Color(40, 40, 60)); else g2.setColor(CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setColor(ACCENT_LIGHT); FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(), (getWidth()-fm.stringWidth(getText()))/2, (getHeight()+fm.getAscent()-fm.getDescent())/2); g2.dispose();
            }
        };
        btnTrollMinus.setFont(new Font("Inter", Font.BOLD, 20)); btnTrollMinus.setContentAreaFilled(false); btnTrollMinus.setBorderPainted(false); btnTrollMinus.setFocusPainted(false);
        btnTrollMinus.setCursor(new Cursor(Cursor.HAND_CURSOR)); btnTrollMinus.setPreferredSize(new Dimension(35, 35));
        lblTrollLevel = new JLabel("Low (1)", SwingConstants.CENTER); lblTrollLevel.setFont(new Font("Inter", Font.BOLD, 14)); lblTrollLevel.setForeground(new Color(100, 200, 100)); lblTrollLevel.setPreferredSize(new Dimension(100, 35));
        updateTrollUI(lblTrollLevel);
        JButton btnTrollPlus = new JButton("+") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create(); g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isPressed()) g2.setColor(CARD.darker()); else if (getModel().isRollover()) g2.setColor(new Color(40, 40, 60)); else g2.setColor(CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setColor(ACCENT_LIGHT); FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(), (getWidth()-fm.stringWidth(getText()))/2, (getHeight()+fm.getAscent()-fm.getDescent())/2); g2.dispose();
            }
        };
        btnTrollPlus.setFont(new Font("Inter", Font.BOLD, 20)); btnTrollPlus.setContentAreaFilled(false); btnTrollPlus.setBorderPainted(false); btnTrollPlus.setFocusPainted(false);
        btnTrollPlus.setCursor(new Cursor(Cursor.HAND_CURSOR)); btnTrollPlus.setPreferredSize(new Dimension(35, 35));
        btnTrollMinus.addActionListener(e -> { if (trollLevel > 1) trollLevel--; updateTrollUI(lblTrollLevel); onUserEdit(); });
        btnTrollPlus.addActionListener(e -> { if (trollLevel < 3) trollLevel++; updateTrollUI(lblTrollLevel); onUserEdit(); });
        trollLvlPanel.add(btnTrollMinus); trollLvlPanel.add(lblTrollLevel); trollLvlPanel.add(btnTrollPlus);
        sidebar.add(trollLvlPanel);
        
        sidebar.add(Box.createVerticalStrut(30));
        
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(BG);
        
        JButton btnHome = createSidebarBtn("🏠  Dashboard");
        JButton btnSettings = createSidebarBtn("⚙  Settings");
        JButton btnPreviews = createSidebarBtn("👁  Previews");
        JButton btnTrolls = createSidebarBtn("🎭  Trolls");
        JButton btnOutputs = createSidebarBtn("📂  Outputs");
        JButton btnEncryptor = createSidebarBtn("🔒  Encryptor");
        
        btnHome.addActionListener(e -> cardLayout.show(contentPanel, "HOME"));
        btnSettings.addActionListener(e -> cardLayout.show(contentPanel, "SETTINGS"));
        btnPreviews.addActionListener(e -> cardLayout.show(contentPanel, "PREVIEWS"));
        btnTrolls.addActionListener(e -> cardLayout.show(contentPanel, "TROLLS"));
        btnOutputs.addActionListener(e -> {
            cardLayout.show(contentPanel, "OUTPUTS");
            refreshOutputsTab();
        });
        btnEncryptor.addActionListener(e -> cardLayout.show(contentPanel, "ENCRYPTOR"));
        
        sidebar.add(btnHome);
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(btnSettings);
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(btnPreviews);
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(btnTrolls);
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(btnOutputs);
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(btnEncryptor);
        
        sidebar.add(Box.createVerticalGlue());
        
        root.add(sidebar, BorderLayout.WEST);
        
        JPanel homeTab = buildHomeTab();
        JPanel settingsTab = buildSettingsTab();
        JPanel previewsTab = buildPreviewsTab();
        JPanel trollsTab = buildTrollsTab();
        JPanel outputsTab = buildOutputsTab();
        JPanel encryptorTab = buildEncryptorTab();
        
        java.awt.dnd.DropTargetAdapter redirectAdapter = new java.awt.dnd.DropTargetAdapter() {
            public void dragEnter(java.awt.dnd.DropTargetDragEvent e) {
                if (cardLayout != null && contentPanel != null) {
                    cardLayout.show(contentPanel, "HOME");
                }
            }
            public void drop(java.awt.dnd.DropTargetDropEvent e) { e.rejectDrop(); }
        };
        
        new java.awt.dnd.DropTarget(settingsTab, redirectAdapter);
        new java.awt.dnd.DropTarget(previewsTab, redirectAdapter);
        new java.awt.dnd.DropTarget(trollsTab, redirectAdapter);
        new java.awt.dnd.DropTarget(outputsTab, redirectAdapter);
        new java.awt.dnd.DropTarget(encryptorTab, redirectAdapter);

        contentPanel.add(homeTab, "HOME");
        contentPanel.add(settingsTab, "SETTINGS");
        contentPanel.add(previewsTab, "PREVIEWS");
        contentPanel.add(trollsTab, "TROLLS");
        contentPanel.add(outputsTab, "OUTPUTS");
        contentPanel.add(encryptorTab, "ENCRYPTOR");
        
        root.add(contentPanel, BorderLayout.CENTER);
        
        new java.awt.dnd.DropTarget(this, new java.awt.dnd.DropTargetAdapter() {
            @Override
            public void dragEnter(java.awt.dnd.DropTargetDragEvent e) {
                if (cardLayout != null && contentPanel != null) {
                    cardLayout.show(contentPanel, "HOME");
                }
            }
            @Override
            public void drop(java.awt.dnd.DropTargetDropEvent e) {
                e.rejectDrop();
            }
        });
        
        String savedProfile = prefs.get("saved_profile", "AGGRESSIVE");
        if (savedProfile.startsWith("Mode: ")) savedProfile = savedProfile.replace("Mode: ", "");
        profileCombo.setSelectedItem(savedProfile);
        
        setVisible(true);
    }

    private JButton createSidebarBtn(String text) {
        JButton btn = new JButton(text);
        btn.setForeground(TEXT);
        btn.setFont(new Font("Inter", Font.BOLD, 14));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(200, 40));
        return btn;
    }

    private JPanel buildHomeTab() {
        JPanel root = new JPanel(new BorderLayout(20, 20));
        root.setOpaque(false); root.setBorder(new EmptyBorder(30, 30, 30, 30));
        JPanel header = new JPanel(new BorderLayout()); header.setOpaque(false);
        JLabel title = new JLabel("DASHBOARD"); title.setFont(new Font("Inter", Font.BOLD, 30)); title.setForeground(TEXT);
        header.add(title, BorderLayout.WEST);
        JPanel headerBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0)); headerBtns.setOpaque(false);
        headerBtns.add(createSmallBtn("🗑 Clear Queue", e -> { files.clear(); statusLabel.setText("Queue Cleared"); }));
        headerBtns.add(createSmallBtn("📄 Clear Logs", e -> logArea.setText("")));
        headerBtns.add(createSmallBtn("💾 Save Logs", e -> {
            try {
                java.io.File saved = new java.io.File(workspaceDir, "saved_logs_" + System.currentTimeMillis() + ".txt");
                java.nio.file.Files.writeString(saved.toPath(), logArea.getText());
                JOptionPane.showMessageDialog(this, "Logs saved to " + saved.getAbsolutePath());
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }));
        header.add(headerBtns, BorderLayout.EAST); root.add(header, BorderLayout.NORTH);
        JPanel center = new JPanel(new BorderLayout(0, 20)); center.setOpaque(false);
        center.add(createDropZone(), BorderLayout.NORTH);
        logArea = new JTextArea(); logArea.setEditable(false); logArea.setBackground(new Color(5, 5, 8, 200)); logArea.setForeground(new Color(130, 130, 170));
        logArea.setOpaque(false); // semi-transparent
        logArea.setFont(new Font("Consolas", Font.PLAIN, 12)); logArea.setMargin(new Insets(15, 15, 15, 15));
        JScrollPane scroll = new JScrollPane(logArea); scroll.setBorder(BorderFactory.createLineBorder(new Color(40, 40, 70), 1));
        scroll.getVerticalScrollBar().setUI(new ModernScrollBarUI());
        scroll.setOpaque(false); scroll.getViewport().setOpaque(false);
        center.add(scroll, BorderLayout.CENTER); root.add(center, BorderLayout.CENTER);
        JPanel footer = new JPanel(new BorderLayout(0, 15)); footer.setOpaque(false);
        
        JPanel footerTop = new JPanel(new BorderLayout());
        footerTop.setOpaque(false);
        
        statusLabel = new JLabel("READY TO PROTECT"); statusLabel.setForeground(DIM); 
        footerTop.add(statusLabel, BorderLayout.WEST);
        
        JPanel versionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        versionPanel.setOpaque(false);
        JLabel vFind = new JLabel("Find Version:");
        vFind.setForeground(TEXT);
        findVersionField = new JTextField(5);
        findVersionField.setBackground(new Color(25, 25, 35));
        findVersionField.setForeground(TEXT);
        findVersionField.setBorder(BorderFactory.createLineBorder(DIM));
        
        JLabel vRep = new JLabel("Replace With:");
        vRep.setForeground(TEXT);
        replaceVersionField = new JTextField(5);
        replaceVersionField.setBackground(new Color(25, 25, 35));
        replaceVersionField.setForeground(TEXT);
        replaceVersionField.setBorder(BorderFactory.createLineBorder(DIM));
        
        versionPanel.add(vFind);
        versionPanel.add(findVersionField);
        versionPanel.add(vRep);
        versionPanel.add(replaceVersionField);
        
        footerTop.add(versionPanel, BorderLayout.EAST);
        
        footer.add(footerTop, BorderLayout.NORTH);
        
        progressBar = new JProgressBar();
        progressBar.setPreferredSize(new Dimension(0, 22));
        progressBar.setBackground(new Color(25, 25, 35));
        progressBar.setBorder(BorderFactory.createLineBorder(new Color(40, 40, 60), 1));
        progressBar.setUI(new BasicProgressBarUI() {
            @Override
            protected void paintDeterminate(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int width = c.getWidth(); int height = c.getHeight();
                int progressWidth = (int) (width * progressBar.getPercentComplete());
                g2.setColor(c.getBackground());
                g2.fillRoundRect(0, 0, width, height, 12, 12);
                if (progressWidth > 0) {
                    GradientPaint grad = new GradientPaint(0, 0, ACCENT, progressWidth, 0, ACCENT_LIGHT);
                    g2.setPaint(grad); g2.fillRoundRect(0, 0, progressWidth, height, 12, 12);
                    g2.setColor(new Color(25, 25, 25, 40)); g2.fillRect(0, 0, progressWidth, height / 2);
                }
                g2.dispose();
            }

            @Override
            protected void paintIndeterminate(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int width = c.getWidth(); int height = c.getHeight();
                g2.setColor(new Color(15, 15, 25)); g2.fillRoundRect(0, 0, width, height, 12, 12);
                
                long time = System.currentTimeMillis();
                float pos = (time % 1200) / 1200.0f;
                float pulse = (float) (Math.sin(time / 150.0) + 1) / 2.0f;
                
                int glowWidth = Math.max(100, width / 3);
                int x = (int) ((width + glowWidth) * pos) - glowWidth;
                
                Color pulseColor = new Color(
                    Math.min(255, 100 + (int)(pulse * 100)),
                    Math.min(255, 50 + (int)(pulse * 150)),
                    255,
                    180 + (int)(pulse * 75)
                );
                
                float x1 = x;
                float x2 = x + glowWidth;
                if (x1 == x2) x2 += 0.1f;
                
                LinearGradientPaint grad = new LinearGradientPaint(
                    x1, 0, x2, 0,
                    new float[]{0.0f, 0.5f, 1.0f},
                    new Color[]{new Color(0, 0, 0, 0), pulseColor, new Color(0, 0, 0, 0)}
                );
                g2.setPaint(grad); g2.fillRoundRect(x, 0, glowWidth, height, 12, 12);
                
                g2.setColor(Color.WHITE);
                g2.fillRect(x + glowWidth / 2, 0, 2, height);
                
                c.repaint(); g2.dispose();
            }
        });
        footer.add(progressBar, BorderLayout.CENTER);

        actionBtn = new JButton("START OBFUSCATION") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create(); g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isPressed()) g2.setColor(ACCENT.darker()); else if (getModel().isRollover()) g2.setColor(ACCENT_LIGHT); else g2.setColor(ACCENT);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15); g2.setColor(Color.WHITE); g2.setFont(new Font("Inter", Font.BOLD, 18));
                FontMetrics fm = g2.getFontMetrics(); g2.drawString(getText(), (getWidth()-fm.stringWidth(getText()))/2, (getHeight()+fm.getAscent()-fm.getDescent())/2); g2.dispose();
            }
        };
        actionBtn.setPreferredSize(new Dimension(0, 70)); actionBtn.setContentAreaFilled(false); actionBtn.setBorderPainted(false);
        actionBtn.setFocusPainted(false); actionBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        actionBtn.addActionListener(e -> runObfuscation());
        footer.add(actionBtn, BorderLayout.SOUTH); root.add(footer, BorderLayout.SOUTH);
        return root;
    }

    private JPanel buildSettingsTab() {
        JPanel root = new JPanel(new BorderLayout(20, 20));
        root.setOpaque(false); root.setBorder(new EmptyBorder(30, 30, 30, 30));
        JLabel title = new JLabel("ADVANCED SETTINGS"); title.setFont(new Font("Inter", Font.BOLD, 30)); title.setForeground(TEXT);
        root.add(title, BorderLayout.NORTH);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setOpaque(false);

        // --- NAME OBFUSCATION SECTION ---
        JPanel namePanel = new JPanel(new GridLayout(0, 1, 5, 5));
        namePanel.setOpaque(false);
        namePanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(DIM), "Name Obfuscation (Classes, Methods, Variables)", javax.swing.border.TitledBorder.LEFT, javax.swing.border.TitledBorder.TOP, new Font("Inter", Font.BOLD, 14), ACCENT_LIGHT));

        nameObfToggle = new JCheckBox("Enable Custom Name Obfuscation (Classes/Methods/Fields)", true); nameObfToggle.setForeground(TEXT); nameObfToggle.setOpaque(false); nameObfToggle.addActionListener(e -> onUserEdit()); namePanel.add(nameObfToggle);
        localVariablesBarcodeToggle = new JCheckBox("Force Fake Local Variable Names (Replaces var1, var2 with Barcode)", true); localVariablesBarcodeToggle.setForeground(TEXT); localVariablesBarcodeToggle.setOpaque(false); localVariablesBarcodeToggle.addActionListener(e -> onUserEdit()); namePanel.add(localVariablesBarcodeToggle);
        
        JPanel waterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT)); waterPanel.setOpaque(false);
        JLabel wl = new JLabel("Watermark Text (optional): "); wl.setForeground(TEXT); waterPanel.add(wl);
        watermarkField = new JTextField(20); 
        watermarkField.setBackground(CARD); 
        watermarkField.setForeground(TEXT); 
        watermarkField.setCaretColor(TEXT); 
        watermarkField.setFont(new Font("Monospaced", Font.BOLD, 14));
        watermarkField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(40, 40, 70), 1),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)));
        waterPanel.add(watermarkField);
        namePanel.add(waterPanel);

        mainPanel.add(namePanel);
        mainPanel.add(Box.createVerticalStrut(20));

        // --- CODE OBFUSCATION SECTION ---
        JPanel codePanel = new JPanel(new GridLayout(0, 1, 5, 5));
        codePanel.setOpaque(false);
        codePanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(DIM), "Code Obfuscation (Math, Logic, Flow)", javax.swing.border.TitledBorder.LEFT, javax.swing.border.TitledBorder.TOP, new Font("Inter", Font.BOLD, 14), ACCENT_LIGHT));

        JLabel warnLbl = new JLabel("⚠️ WARNING: If you don't know what you're doing, DO NOT touch these settings!");
        warnLbl.setForeground(new Color(255, 80, 80));
        warnLbl.setFont(new Font("Inter", Font.BOLD, 12));
        codePanel.add(warnLbl);

        flowToggle = new JCheckBox("Control Flow Obfuscation (Scrambles IF/ELSE statements)", true); flowToggle.setForeground(TEXT); flowToggle.setOpaque(false); flowToggle.addActionListener(e -> onUserEdit()); codePanel.add(flowToggle);
        numToggle = new JCheckBox("Number Obfuscation (Replaces numbers with math, e.g. 100 ^ 53)", true); numToggle.setForeground(TEXT); numToggle.setOpaque(false); numToggle.addActionListener(e -> onUserEdit()); codePanel.add(numToggle);
        stringToggle = new JCheckBox("String Encryption (Hides plain text)", true); stringToggle.setForeground(TEXT); stringToggle.setOpaque(false); stringToggle.addActionListener(e -> onUserEdit()); codePanel.add(stringToggle);
        linkToggle = new JCheckBox("Link Obfuscation (Obfuscates static URLs/URLs starting with http://)", true); linkToggle.setForeground(TEXT); linkToggle.setOpaque(false); linkToggle.addActionListener(e -> onUserEdit()); codePanel.add(linkToggle);
        excToggle = new JCheckBox("Exception Obfuscation", true); excToggle.setForeground(TEXT); excToggle.setOpaque(false); excToggle.addActionListener(e -> onUserEdit()); codePanel.add(excToggle);
        crasherToggle = new JCheckBox("Anti-Decompiler (Injects Crashers)", true); crasherToggle.setForeground(TEXT); crasherToggle.setOpaque(false); crasherToggle.addActionListener(e -> onUserEdit()); codePanel.add(crasherToggle);

        mainPanel.add(codePanel);

        JScrollPane mainScroll = new JScrollPane(mainPanel);
        mainScroll.setBorder(BorderFactory.createEmptyBorder());
        mainScroll.setOpaque(false); mainScroll.getViewport().setOpaque(false);
        mainScroll.getVerticalScrollBar().setUI(new ModernScrollBarUI());
        root.add(mainScroll, BorderLayout.CENTER);
        return root;
    }

    private void updateTrollUI(JLabel lbl) {
        switch(trollLevel) {
            case 1: lbl.setText("Low (1)"); lbl.setForeground(new Color(100, 200, 100)); break;
            case 2: lbl.setText("Medium (2)"); lbl.setForeground(ACCENT); break;
            case 3: lbl.setText("Maximum (3)"); lbl.setForeground(new Color(255, 100, 100)); break;
        }
    }

    private void updateAggressionUI(JLabel lbl) {
        if (aggressionSlider != null) {
            aggressionSlider.setValue(aggressionLevel);
        }
        switch(aggressionLevel) {
            case 1: lbl.setText("Low (1)"); lbl.setForeground(new Color(100, 200, 100)); break;
            case 2: lbl.setText("Medium (2)"); lbl.setForeground(ACCENT); break;
            case 3: lbl.setText("Maximum (3)"); lbl.setForeground(new Color(255, 100, 100)); break;
        }
    }

    private void applyProfile(String profile) {
        if (profile == null) return;
        if (isApplyingProfile) return;
        isApplyingProfile = true;
        
        if (profile.startsWith("Mode: ")) profile = profile.replace("Mode: ", "");
        boolean isCustom = profile.equals("CUSTOM");
        if (isCustom) {
            if (prefs != null) {
                aggressionLevel = prefs.getInt("aggressionLevel", 2);
                trollLevel = prefs.getInt("trollLevel", 1);
                if (styleCombo != null) styleCombo.setSelectedIndex(prefs.getInt("styleCombo", 0));
                if (nameObfToggle != null) nameObfToggle.setSelected(prefs.getBoolean("nameObfToggle", true));
                if (localVariablesBarcodeToggle != null) localVariablesBarcodeToggle.setSelected(prefs.getBoolean("localVariablesBarcodeToggle", true));
                if (flowToggle != null) flowToggle.setSelected(prefs.getBoolean("flowToggle", true));
                if (numToggle != null) numToggle.setSelected(prefs.getBoolean("numToggle", true));
                if (stringToggle != null) stringToggle.setSelected(prefs.getBoolean("stringToggle", true));
                if (linkToggle != null) linkToggle.setSelected(prefs.getBoolean("linkToggle", true));
                if (excToggle != null) excToggle.setSelected(prefs.getBoolean("excToggle", true));
                if (crasherToggle != null) crasherToggle.setSelected(prefs.getBoolean("crasherToggle", true));
                if (hackFakeDeps != null) hackFakeDeps.setSelected(prefs.getBoolean("hackFakeDeps", false));
                if (hackZipCorrupt != null) hackZipCorrupt.setSelected(prefs.getBoolean("hackZipCorrupt", false));
                if (pickRandomTrollsToggle != null) pickRandomTrollsToggle.setSelected(prefs.getBoolean("pickRandomTrollsToggle", true));
                
                if (aggressionSlider != null) aggressionSlider.setValue(aggressionLevel);
                if (lblLevel != null) updateAggressionUI(lblLevel);
                if (lblTrollLevel != null) updateTrollUI(lblTrollLevel);
            }
            
            isApplyingProfile = false;
            return;
        }

        // Apply specific profiles
        switch (profile) {
            case "LIGHT":
                styleCombo.setSelectedIndex(0); // ALPHABET
                nameObfToggle.setSelected(true);
                localVariablesBarcodeToggle.setSelected(false);
                flowToggle.setSelected(false);
                numToggle.setSelected(false);
                stringToggle.setSelected(false);
                linkToggle.setSelected(true);
                excToggle.setSelected(false);
                crasherToggle.setSelected(false);
                aggressionLevel = 1;
                if (pickRandomTrollsToggle != null) pickRandomTrollsToggle.setSelected(false);
                for (JCheckBox cb : dynamicTrolls) {
                    cb.setSelected(trollMap.get(cb).startsWith("WARNING"));
                    cb.setEnabled(true);
                }
                break;
            case "NORMAL":
                styleCombo.setSelectedIndex(1); // BARCODE
                nameObfToggle.setSelected(true);
                localVariablesBarcodeToggle.setSelected(true);
                flowToggle.setSelected(true);
                numToggle.setSelected(true);
                stringToggle.setSelected(true);
                linkToggle.setSelected(true);
                excToggle.setSelected(false);
                crasherToggle.setSelected(false);
                aggressionLevel = 2;
                if (pickRandomTrollsToggle != null) pickRandomTrollsToggle.setSelected(false);
                for (JCheckBox cb : dynamicTrolls) {
                    cb.setSelected(!cb.getText().contains("Hackerman"));
                    cb.setEnabled(true);
                }
                break;
            case "AGGRESSIVE":
                styleCombo.setSelectedIndex(3); // CHINESE
                nameObfToggle.setSelected(true);
                localVariablesBarcodeToggle.setSelected(true);
                flowToggle.setSelected(true);
                numToggle.setSelected(true);
                stringToggle.setSelected(true);
                linkToggle.setSelected(true);
                excToggle.setSelected(true);
                crasherToggle.setSelected(false);
                aggressionLevel = 3;
                if (pickRandomTrollsToggle != null) {
                    pickRandomTrollsToggle.setSelected(true);
                    for (JCheckBox cb : dynamicTrolls) cb.setEnabled(false);
                }
                for (JCheckBox cb : dynamicTrolls) cb.setSelected(true);
                break;
            case "PSYCHOPATH":
                styleCombo.setSelectedIndex(17); // INVISIBLE
                nameObfToggle.setSelected(true);
                localVariablesBarcodeToggle.setSelected(true);
                flowToggle.setSelected(true);
                numToggle.setSelected(true);
                stringToggle.setSelected(true);
                linkToggle.setSelected(true);
                excToggle.setSelected(true);
                crasherToggle.setSelected(true);
                aggressionLevel = 3;
                if (pickRandomTrollsToggle != null) {
                    pickRandomTrollsToggle.setSelected(true);
                    for (JCheckBox cb : dynamicTrolls) cb.setEnabled(false);
                }
                for (JCheckBox cb : dynamicTrolls) cb.setSelected(true);
                break;
        }
        
        isApplyingProfile = false;
    }

    private JPanel buildPreviewsTab() {
        JPanel root = new JPanel(new BorderLayout(20, 20));
        root.setOpaque(false); root.setBorder(new EmptyBorder(30, 30, 30, 30));
        JLabel title = new JLabel("STYLE PREVIEWS"); title.setFont(new Font("Inter", Font.BOLD, 30)); title.setForeground(TEXT);
        root.add(title, BorderLayout.NORTH);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setOpaque(false);

        JComboBox<String> previewCombo = new JComboBox<>(new String[]{
            "ALPHABET", "BARCODE", "KEYWORDS", "CHINESE", "ZERO_O", "GIBBERISH",
            "HEBREW", "RUSSIAN", "GREEK", "ARABIC", "JAPANESE", "KOREAN", "THAI",
            "HINDI", "GEORGIAN", "ARMENIAN", "RUNIC", "INVISIBLE",
            "MIXED_ASIAN", "MIXED_EURO", "MATH_LIKE"
        });
        previewCombo.setUI(new DarkComboBoxUI());
        previewCombo.setRenderer(new DarkComboBoxRenderer());
        previewCombo.setBackground(CARD); previewCombo.setForeground(ACCENT_LIGHT);
        previewCombo.setFont(new Font("Inter", Font.BOLD, 15));
        previewCombo.setBorder(BorderFactory.createLineBorder(new Color(40, 40, 70), 2));
        previewCombo.setFocusable(false);
        
        mainPanel.add(previewCombo, BorderLayout.NORTH);

        JTextArea previewArea = new JTextArea();
        previewArea.setBackground(CARD); previewArea.setForeground(ACCENT_LIGHT); previewArea.setEditable(false);
        previewArea.setFont(new Font("Monospaced", Font.BOLD, 20));
        previewArea.setMargin(new Insets(20, 20, 20, 20));
        mainPanel.add(new JScrollPane(previewArea), BorderLayout.CENTER);
        
        previewCombo.addActionListener(e -> {
            String sel = (String) previewCombo.getSelectedItem();
            String code = "public void {M}(int {A}) {\n    String {B} = \"text\";\n}";
            switch (sel) {
                case "ALPHABET": code = code.replace("{M}", "A").replace("{A}", "B").replace("{B}", "C"); break;
                case "BARCODE": code = code.replace("{M}", "lIlI1").replace("{A}", "ll11I").replace("{B}", "Il1Il"); break;
                case "KEYWORDS": code = code.replace("{M}", "int").replace("{A}", "try").replace("{B}", "void"); break;
                case "CHINESE": code = code.replace("{M}", "方法").replace("{A}", "变量一").replace("{B}", "字符串"); break;
                case "ZERO_O": code = code.replace("{M}", "O0O0").replace("{A}", "0OO0").replace("{B}", "OO00"); break;
                case "GIBBERISH": code = code.replace("{M}", "aBcXz").replace("{A}", "xYzAb").replace("{B}", "qWeRt"); break;
                case "HEBREW": code = code.replace("{M}", "שיטה").replace("{A}", "משתנה").replace("{B}", "טקסט"); break;
                case "RUSSIAN": code = code.replace("{M}", "метод").replace("{A}", "переменная").replace("{B}", "строка"); break;
                case "GREEK": code = code.replace("{M}", "μέθοδος").replace("{A}", "μεταβλητή").replace("{B}", "κείμενο"); break;
                case "ARABIC": code = code.replace("{M}", "طريقة").replace("{A}", "متغير").replace("{B}", "نص"); break;
                case "JAPANESE": code = code.replace("{M}", "メソッド").replace("{A}", "変数").replace("{B}", "文字列"); break;
                case "KOREAN": code = code.replace("{M}", "메서드").replace("{A}", "변수").replace("{B}", "문자열"); break;
                case "THAI": code = code.replace("{M}", "วิธี").replace("{A}", "ตัวแปร").replace("{B}", "ข้อความ"); break;
                case "HINDI": code = code.replace("{M}", "तरीका").replace("{A}", "परिवर्तनशील").replace("{B}", "मूलपाठ"); break;
                case "GEORGIAN": code = code.replace("{M}", "მეთოდი").replace("{A}", "ცვლადი").replace("{B}", "ტექსტი"); break;
                case "ARMENIAN": code = code.replace("{M}", "մեթոդ").replace("{A}", "փոփոխական").replace("{B}", "տեքստ"); break;
                case "RUNIC": code = code.replace("{M}", "ᛗᛖᛏᚻᚩᛞ").replace("{A}", "ᚠᚪᚱᛁᚪᛒᛚᛖ").replace("{B}", "ᛏᛖᛉᛏ"); break;
                case "INVISIBLE": code = code.replace("{M}", "ıƖӏ").replace("{A}", "ӏƖı").replace("{B}", "Ɩıӏ"); break;
                case "MIXED_ASIAN": code = code.replace("{M}", "あ汉가").replace("{A}", "い字나").replace("{B}", "う符다"); break;
                case "MIXED_EURO": code = code.replace("{M}", "ΑАA").replace("{A}", "ΒБB").replace("{B}", "ΓВC"); break;
                case "MATH_LIKE": code = code.replace("{M}", "Ʃ∆Π").replace("{A}", "Ω∞µ").replace("{B}", "∫≈√"); break;
                default: code = code.replace("{M}", "A").replace("{A}", "B").replace("{B}", "C"); break;
            }
            previewArea.setText(sel + " Style Preview:\n\n" + code);
        });
        previewCombo.setSelectedIndex(0);

        root.add(mainPanel, BorderLayout.CENTER);
        return root;
    }

    private JPanel buildTrollsTab() {
        JPanel root = new JPanel(new BorderLayout(20, 20));
        root.setOpaque(false); root.setBorder(new EmptyBorder(30, 30, 30, 30));
        JLabel title = new JLabel("TROLL SIGNATURES & HACKS"); title.setFont(new Font("Inter", Font.BOLD, 30)); title.setForeground(TEXT);
        root.add(title, BorderLayout.NORTH);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setOpaque(false);

        JPanel hacksPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        hacksPanel.setOpaque(false);
        hackFakeDeps = new JCheckBox("Inject Fake Dependencies (e.g. com.google.secret)", false); hackFakeDeps.setForeground(TEXT); hackFakeDeps.setOpaque(false); hackFakeDeps.addActionListener(e -> onUserEdit()); hacksPanel.add(hackFakeDeps);
        hackZipCorrupt = new JCheckBox("Corrupt ZIP Headers (Crashes archivers, runs in Java)", false); hackZipCorrupt.setForeground(TEXT); hackZipCorrupt.setOpaque(false); hackZipCorrupt.addActionListener(e -> onUserEdit()); hacksPanel.add(hackZipCorrupt);
        pickRandomTrollsToggle = new JCheckBox("Pick Random Signatures (1 per class) - Recommended", true); pickRandomTrollsToggle.setForeground(ACCENT_LIGHT); pickRandomTrollsToggle.setOpaque(false); pickRandomTrollsToggle.addActionListener(e -> onUserEdit()); hacksPanel.add(pickRandomTrollsToggle);
        
        mainPanel.add(hacksPanel, BorderLayout.NORTH);

        Map<String, String[]> trollsData = new LinkedHashMap<>(); // name -> [type, value]

        // --- ASCII Art (Logos / Pictures) ---
        trollsData.put("Custom Art 1", new String[]{"ASCII", TrollConstants.CUSTOM_ART_1});
        trollsData.put("Custom Art 2", new String[]{"ASCII", TrollConstants.CUSTOM_ART_2});
        trollsData.put("Custom Art 3", new String[]{"ASCII", TrollConstants.CUSTOM_ART_3});
        trollsData.put("Custom Art 4", new String[]{"ASCII", TrollConstants.CUSTOM_ART_4});
        trollsData.put("Custom Art 5", new String[]{"ASCII", TrollConstants.CUSTOM_ART_5});
        trollsData.put("Custom Art 6", new String[]{"ASCII", TrollConstants.CUSTOM_ART_6});
        trollsData.put("Custom Art 7", new String[]{"ASCII", TrollConstants.CUSTOM_ART_7});
        trollsData.put("Custom Art 8", new String[]{"ASCII", TrollConstants.CUSTOM_ART_8});
        trollsData.put("Custom Art 9", new String[]{"ASCII", TrollConstants.CUSTOM_ART_9});
        trollsData.put("Custom Art 10", new String[]{"ASCII", TrollConstants.CUSTOM_ART_10});
        trollsData.put("Custom Art 11", new String[]{"ASCII", TrollConstants.CUSTOM_ART_11});
        trollsData.put("Custom Art 12", new String[]{"ASCII", TrollConstants.CUSTOM_ART_12});
        trollsData.put("Custom Art 13", new String[]{"ASCII", TrollConstants.CUSTOM_ART_13});
        trollsData.put("Custom Art 14", new String[]{"ASCII", TrollConstants.CUSTOM_ART_14});
        trollsData.put("Custom Art 15", new String[]{"ASCII", TrollConstants.CUSTOM_ART_15});
        trollsData.put("Custom Art 16", new String[]{"ASCII", TrollConstants.CUSTOM_ART_16});
        trollsData.put("Custom Art 17", new String[]{"ASCII", TrollConstants.CUSTOM_ART_17});
        trollsData.put("Custom Art 18", new String[]{"ASCII", TrollConstants.CUSTOM_ART_18});
        trollsData.put("Custom Art 19", new String[]{"ASCII", TrollConstants.CUSTOM_ART_19});
        trollsData.put("Custom Art 20", new String[]{"ASCII", TrollConstants.CUSTOM_ART_20});
        trollsData.put("Custom Art 21", new String[]{"ASCII", TrollConstants.CUSTOM_ART_21});
        trollsData.put("Custom Art 22", new String[]{"ASCII", TrollConstants.CUSTOM_ART_22});
        trollsData.put("Custom Art 23", new String[]{"ASCII", TrollConstants.CUSTOM_ART_23});
        trollsData.put("Custom Art 24", new String[]{"ASCII", TrollConstants.CUSTOM_ART_24});
        trollsData.put("Custom Art 25", new String[]{"ASCII", TrollConstants.CUSTOM_ART_25});
        trollsData.put("Custom Art 26", new String[]{"ASCII", TrollConstants.CUSTOM_ART_26});
        trollsData.put("Custom Art 27", new String[]{"ASCII", TrollConstants.CUSTOM_ART_27});
        trollsData.put("Custom Art 28", new String[]{"ASCII", TrollConstants.CUSTOM_ART_28});
        trollsData.put("Custom Art 29", new String[]{"ASCII", TrollConstants.CUSTOM_ART_29});
        trollsData.put("Custom Art 30", new String[]{"ASCII", TrollConstants.CUSTOM_ART_30});
        trollsData.put("Custom Art 31", new String[]{"ASCII", TrollConstants.CUSTOM_ART_31});
        trollsData.put("Custom Art 32", new String[]{"ASCII", TrollConstants.CUSTOM_ART_32});
        trollsData.put("Custom Art 33", new String[]{"ASCII", TrollConstants.CUSTOM_ART_33});

        JPanel listPanel = new JPanel(new GridLayout(trollsData.size(), 1, 5, 5));
        listPanel.setBackground(new Color(20, 20, 25));
        
        JTextArea previewArea = new JTextArea("Select a signature to preview its injected string...");
        previewArea.setFont(new Font("Monospaced", Font.BOLD, 16));
        previewArea.setBackground(CARD);
        previewArea.setForeground(ACCENT_LIGHT);
        previewArea.setEditable(false);
        previewArea.setLineWrap(true);
        previewArea.setWrapStyleWord(true);
        previewArea.setBorder(new EmptyBorder(15, 15, 15, 15));

        Map<JCheckBox, String> cbTypes = new HashMap<>();

        for (Map.Entry<String, String[]> entry : trollsData.entrySet()) {
            JCheckBox cb = new JCheckBox("Inject: " + entry.getKey(), false);
            cb.setForeground(TEXT); cb.setOpaque(false);
            trollMap.put(cb, entry.getValue()[1]);
            cbTypes.put(cb, entry.getValue()[0]);
            dynamicTrolls.add(cb);
            listPanel.add(cb);
            
            cb.addActionListener(ev -> onUserEdit());
            cb.addItemListener(e -> {
                if (e.getStateChange() == java.awt.event.ItemEvent.SELECTED) {
                    previewArea.setText("Preview for " + entry.getKey() + " (" + entry.getValue()[0] + "):\n\n" + entry.getValue()[1]);
                }
            });
        }

        pickRandomTrollsToggle.addActionListener(e -> {
            boolean enable = !pickRandomTrollsToggle.isSelected();
            for (JCheckBox cb : dynamicTrolls) {
                cb.setEnabled(enable);
            }
        });
        
        // Initialize state
        boolean enable = !pickRandomTrollsToggle.isSelected();
        for (JCheckBox cb : dynamicTrolls) {
            cb.setEnabled(enable);
        }

        JPanel filterPanel = new JPanel(new GridLayout(2, 3, 5, 5));
        filterPanel.setOpaque(false);
        filterPanel.add(createSmallBtn("Select All", e -> dynamicTrolls.forEach(c -> c.setSelected(true))));
        filterPanel.add(createSmallBtn("Deselect All", e -> dynamicTrolls.forEach(c -> c.setSelected(false))));
        filterPanel.add(createSmallBtn("Logos Only", e -> dynamicTrolls.forEach(c -> c.setSelected(cbTypes.get(c).equals("ASCII")))));
        filterPanel.add(createSmallBtn("Links Only", e -> dynamicTrolls.forEach(c -> c.setSelected(cbTypes.get(c).equals("URL")))));
        filterPanel.add(createSmallBtn("Text Only", e -> dynamicTrolls.forEach(c -> c.setSelected(cbTypes.get(c).equals("TEXT")))));
        
        JPanel leftPanel = new JPanel(new BorderLayout(5, 5));
        leftPanel.setOpaque(false);
        leftPanel.add(filterPanel, BorderLayout.NORTH);

        JScrollPane scrollPane = new JScrollPane(listPanel);
        scrollPane.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(DIM), "Select Signatures", javax.swing.border.TitledBorder.LEFT, javax.swing.border.TitledBorder.TOP, new Font("Inter", Font.BOLD, 14), DIM));
        scrollPane.setOpaque(false); scrollPane.getViewport().setOpaque(false);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.getVerticalScrollBar().setUI(new ModernScrollBarUI());
        leftPanel.add(scrollPane, BorderLayout.CENTER);
        
        leftPanel.setPreferredSize(new Dimension(350, 0));
        
        mainPanel.add(leftPanel, BorderLayout.WEST);
        
        JScrollPane previewScroll = new JScrollPane(previewArea);
        previewScroll.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(DIM), "Live Preview", javax.swing.border.TitledBorder.LEFT, javax.swing.border.TitledBorder.TOP, new Font("Inter", Font.BOLD, 14), DIM));
        previewScroll.getVerticalScrollBar().setUI(new ModernScrollBarUI());
        previewScroll.setOpaque(false); previewScroll.getViewport().setOpaque(false);
        mainPanel.add(previewScroll, BorderLayout.CENTER);
        
        root.add(mainPanel, BorderLayout.CENTER);
        return root;
    }

    private JPanel buildOutputsTab() {
        JPanel root = new JPanel(new BorderLayout());
        root.setOpaque(false);
        
        JLabel title = new JLabel("OUTPUT HISTORY", SwingConstants.LEFT);
        title.setFont(new Font("Inter", Font.BOLD, 28));
        title.setForeground(ACCENT_LIGHT);
        title.setBorder(new EmptyBorder(20, 30, 20, 30));
        root.add(title, BorderLayout.NORTH);
        
        JPanel mainSplit = new JPanel(new BorderLayout(20, 0));
        mainSplit.setOpaque(false);
        mainSplit.setBorder(new EmptyBorder(0, 30, 30, 30));
        
        JPanel catPanel = new JPanel();
        catPanel.setLayout(new BoxLayout(catPanel, BoxLayout.Y_AXIS));
        catPanel.setOpaque(false);
        catPanel.setPreferredSize(new Dimension(150, 0));
        
        String[] cats = {"All", "Plugins", "Projects"};
        for (String c : cats) {
            JButton cb = new JButton("📁 " + c);
            cb.setFont(new Font("Inter", Font.BOLD, 14));
            cb.setForeground(TEXT);
            cb.setContentAreaFilled(false);
            cb.setBorderPainted(false);
            cb.setFocusPainted(false);
            cb.setCursor(new Cursor(Cursor.HAND_CURSOR));
            cb.setAlignmentX(Component.LEFT_ALIGNMENT);
            cb.addActionListener(e -> {
                currentOutputCategory = c;
                refreshOutputsTab();
            });
            catPanel.add(cb);
            catPanel.add(Box.createVerticalStrut(10));
        }
        mainSplit.add(catPanel, BorderLayout.WEST);
        
        outputsContainer = new JPanel();
        outputsContainer.setLayout(new BoxLayout(outputsContainer, BoxLayout.Y_AXIS));
        outputsContainer.setBackground(CARD);
        
        JScrollPane scroll = new JScrollPane(outputsContainer);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(40, 40, 70), 2));
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.getVerticalScrollBar().setUI(new ModernScrollBarUI());
        scroll.setOpaque(false); scroll.getViewport().setOpaque(false);
        mainSplit.add(scroll, BorderLayout.CENTER);
        
        root.add(mainSplit, BorderLayout.CENTER);
        
        refreshOutputsTab();
        return root;
    }

    private void refreshOutputsTab() {
        if (outputsContainer == null) return;
        outputsContainer.removeAll();
        File outDir = new File(workspaceDir, "output");
        if (!outDir.exists()) outDir.mkdirs();
        
        List<File> allJars = new ArrayList<>();
        try {
            java.nio.file.Files.walk(outDir.toPath())
                .filter(p -> p.toString().toLowerCase().endsWith(".jar"))
                .forEach(p -> allJars.add(p.toFile()));
        } catch (Exception e) {}
        
        File[] files = allJars.toArray(new File[0]);
        if (files != null) {
            Arrays.sort(files, (a, b) -> Long.compare(b.lastModified(), a.lastModified()));
            
            for (File f : files) {
                String type = identifyJar(f);
                boolean isPlugin = type.contains("Minecraft Plugin");
                
                if (currentOutputCategory.equals("Plugins") && !isPlugin) continue;
                if (currentOutputCategory.equals("Projects") && isPlugin) continue;
                
                JPanel item = new JPanel(new BorderLayout(15, 15));
                item.setBackground(new Color(25, 25, 30));
                item.setBorder(BorderFactory.createCompoundBorder(
                    new EmptyBorder(10, 10, 10, 10),
                    BorderFactory.createLineBorder(new Color(40, 40, 60), 1)
                ));
                item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
                
                JLabel icon = new JLabel("📦");
                icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 32));
                item.add(icon, BorderLayout.WEST);
                
                JPanel textPanel = new JPanel(new GridLayout(2, 1));
                textPanel.setOpaque(false);
                JLabel nameL = new JLabel(f.getName());
                nameL.setFont(new Font("Inter", Font.BOLD, 16));
                nameL.setForeground(TEXT);
                
                long kb = f.length() / 1024;
                String dateStr = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm").format(new java.util.Date(f.lastModified()));
                JLabel sizeL = new JLabel((isPlugin ? "Minecraft Plugin" : "Java Project") + " • " + kb + " KB • " + dateStr);
                sizeL.setFont(new Font("Inter", Font.PLAIN, 12));
                sizeL.setForeground(DIM);
                
                textPanel.add(nameL);
                textPanel.add(sizeL);
                item.add(textPanel, BorderLayout.CENTER);
                
                JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
                actions.setOpaque(false);
                
                JLabel dragLbl = new JLabel("✋ Drag");
                dragLbl.setForeground(ACCENT_LIGHT);
                dragLbl.setFont(new Font("Inter", Font.BOLD, 12));
                dragLbl.setCursor(new Cursor(Cursor.HAND_CURSOR));
                dragLbl.setToolTipText("Drag this file out");
                dragLbl.setTransferHandler(new TransferHandler("text") {
                    @Override public int getSourceActions(JComponent c) { return COPY; }
                    @Override protected java.awt.datatransfer.Transferable createTransferable(JComponent c) {
                        return new java.awt.datatransfer.Transferable() {
                            @Override public java.awt.datatransfer.DataFlavor[] getTransferDataFlavors() { return new java.awt.datatransfer.DataFlavor[]{java.awt.datatransfer.DataFlavor.javaFileListFlavor}; }
                            @Override public boolean isDataFlavorSupported(java.awt.datatransfer.DataFlavor flavor) { return flavor.equals(java.awt.datatransfer.DataFlavor.javaFileListFlavor); }
                            @Override public Object getTransferData(java.awt.datatransfer.DataFlavor flavor) { return Collections.singletonList(f); }
                        };
                    }
                });
                dragLbl.addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
                    @Override public void mouseDragged(java.awt.event.MouseEvent e) {
                        JComponent jc = (JComponent) e.getSource();
                        jc.getTransferHandler().exportAsDrag(jc, e, TransferHandler.COPY);
                    }
                });
                
                JButton delBtn = new JButton("🗑 Delete");
                delBtn.setForeground(new Color(255, 100, 100));
                delBtn.setContentAreaFilled(false);
                delBtn.setBorderPainted(false);
                delBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
                delBtn.addActionListener(e -> {
                    f.delete();
                    refreshOutputsTab();
                });
                
                actions.add(dragLbl);
                actions.add(delBtn);
                item.add(actions, BorderLayout.EAST);
                
                outputsContainer.add(item);
                outputsContainer.add(Box.createVerticalStrut(5));
            }
        }
        outputsContainer.revalidate();
        outputsContainer.repaint();
    }

    private void cleanOlderVersions() {
        File outDir = new File(workspaceDir, "output");
        List<File> allJars = new ArrayList<>();
        try {
            java.nio.file.Files.walk(outDir.toPath())
                .filter(p -> p.toString().toLowerCase().endsWith(".jar"))
                .forEach(p -> allJars.add(p.toFile()));
        } catch (Exception e) {}
        
        File[] files = allJars.toArray(new File[0]);
        if (files != null && files.length > 10) {
            Arrays.sort(files, (a, b) -> Long.compare(b.lastModified(), a.lastModified()));
            for (int i = 10; i < files.length; i++) files[i].delete();
        }
    }

    private JButton createSmallBtn(String t, java.awt.event.ActionListener al) {
        JButton btn = new JButton(t); btn.setForeground(DIM); btn.setFont(new Font("Inter", Font.PLAIN, 12));
        btn.setContentAreaFilled(false); btn.setBorderPainted(false); btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR)); btn.addActionListener(al); return btn;
    }

    private JPanel buildExportTab() {
        JPanel root = new JPanel(new BorderLayout());
        root.setOpaque(false); root.setBorder(new EmptyBorder(50, 50, 50, 50));
        
        JLabel title = new JLabel("OBFUSCATION COMPLETE", SwingConstants.CENTER);
        title.setFont(new Font("Inter", Font.BOLD, 36));
        title.setForeground(new Color(100, 255, 100));
        root.add(title, BorderLayout.NORTH);
        
        JLabel dragIcon = new JLabel("📦", SwingConstants.CENTER);
        dragIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 120));
        dragIcon.setToolTipText("Drag me to your Desktop!");
        dragIcon.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        dragIcon.setTransferHandler(new TransferHandler("text") {
            @Override
            public int getSourceActions(JComponent c) {
                return COPY;
            }
            @Override
            protected java.awt.datatransfer.Transferable createTransferable(JComponent c) {
                return new java.awt.datatransfer.Transferable() {
                    @Override
                    public java.awt.datatransfer.DataFlavor[] getTransferDataFlavors() {
                        return new java.awt.datatransfer.DataFlavor[]{java.awt.datatransfer.DataFlavor.javaFileListFlavor};
                    }
                    @Override
                    public boolean isDataFlavorSupported(java.awt.datatransfer.DataFlavor flavor) {
                        return flavor.equals(java.awt.datatransfer.DataFlavor.javaFileListFlavor);
                    }
                    @Override
                    public Object getTransferData(java.awt.datatransfer.DataFlavor flavor) throws java.awt.datatransfer.UnsupportedFlavorException, java.io.IOException {
                        if (!isDataFlavorSupported(flavor)) throw new java.awt.datatransfer.UnsupportedFlavorException(flavor);
                        return exportedFiles;
                    }
                };
            }
        });
        
        dragIcon.addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            @Override
            public void mouseDragged(java.awt.event.MouseEvent e) {
                JComponent jc = (JComponent) e.getSource();
                jc.getTransferHandler().exportAsDrag(jc, e, TransferHandler.COPY);
            }
        });
        
        root.add(dragIcon, BorderLayout.CENTER);
        
        JLabel subtitle = new JLabel("Drag the box to your Desktop or Folder", SwingConstants.CENTER);
        subtitle.setFont(new Font("Inter", Font.PLAIN, 20));
        subtitle.setForeground(TEXT);
        root.add(subtitle, BorderLayout.SOUTH);
        
        return root;
    }


    private static File runFirstTimeSetup() {
        JFileChooser fc = new JFileChooser(); fc.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        if (fc.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
            File ws = new File(fc.getSelectedFile(), "SmartObfuscator_Data");
            ws.mkdirs(); new File(ws, "output").mkdirs(); new File(ws, "logs").mkdirs();
            return ws;
        }
        return null;
    }

    private JPanel buildEncryptorTab() {
        JPanel root = new JPanel(new BorderLayout(20, 20));
        root.setOpaque(false); root.setBorder(new EmptyBorder(30, 30, 30, 30));
        
        JLabel title = new JLabel("STRING ENCRYPTOR"); title.setFont(new Font("Inter", Font.BOLD, 30)); title.setForeground(TEXT);
        root.add(title, BorderLayout.NORTH);
        
        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setOpaque(false);
        
        JLabel hint = new JLabel("<html>Hide sensitive strings (URLs, API keys) directly in your code without extra libraries.<br>Enter your string below, choose a method, and copy the obfuscated Java code.</html>");
        hint.setForeground(DIM);
        hint.setFont(new Font("Inter", Font.PLAIN, 14));
        hint.setAlignmentX(Component.LEFT_ALIGNMENT);
        center.add(hint);
        center.add(Box.createVerticalStrut(20));
        
        JTextField inputField = new JTextField();
        inputField.setBackground(CARD); inputField.setForeground(TEXT); inputField.setCaretColor(TEXT);
        inputField.setFont(new Font("Consolas", Font.PLAIN, 16));
        inputField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(40, 40, 70), 2),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        inputField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        inputField.setAlignmentX(Component.LEFT_ALIGNMENT);
        center.add(inputField);
        center.add(Box.createVerticalStrut(20));
        
        JPanel methodPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        methodPanel.setOpaque(false);
        methodPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel mLabel = new JLabel("Method: "); mLabel.setForeground(TEXT); mLabel.setFont(new Font("Inter", Font.BOLD, 14));
        methodPanel.add(mLabel);
        
        JComboBox<String> methodCombo = new JComboBox<>(new String[]{
            "Byte Array (Best, Inline)", "Base64 Decoding (Inline)", "String Reversal (Inline)", "Character Array (Inline)", "XOR + Helper Method (Advanced)"
        });
        methodCombo.setUI(new DarkComboBoxUI()); methodCombo.setRenderer(new DarkComboBoxRenderer());
        methodCombo.setBackground(CARD); methodCombo.setForeground(ACCENT_LIGHT); methodCombo.setFont(new Font("Inter", Font.BOLD, 14));
        methodPanel.add(methodCombo);
        center.add(methodPanel);
        center.add(Box.createVerticalStrut(20));
        
        JTextArea outputArea = new JTextArea("Your obfuscated code will appear here...");
        outputArea.setEditable(false); outputArea.setBackground(new Color(5, 5, 8, 200)); outputArea.setForeground(new Color(130, 200, 130));
        outputArea.setOpaque(false); outputArea.setFont(new Font("Consolas", Font.PLAIN, 14)); outputArea.setLineWrap(true); outputArea.setWrapStyleWord(true);
        outputArea.setMargin(new Insets(15, 15, 15, 15));
        
        JScrollPane scroll = new JScrollPane(outputArea);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(40, 40, 70), 2));
        scroll.getVerticalScrollBar().setUI(new ModernScrollBarUI());
        scroll.setOpaque(false); scroll.getViewport().setOpaque(false);
        scroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        center.add(scroll);
        
        root.add(center, BorderLayout.CENTER);
        
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.setOpaque(false);
        
        JButton btnGenerate = new JButton("Generate Code") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create(); g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isPressed()) g2.setColor(ACCENT.darker()); else if (getModel().isRollover()) g2.setColor(ACCENT_LIGHT); else g2.setColor(ACCENT);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10); g2.setColor(Color.WHITE);
                FontMetrics fm = g2.getFontMetrics(); g2.drawString(getText(), (getWidth()-fm.stringWidth(getText()))/2, (getHeight()+fm.getAscent()-fm.getDescent())/2); g2.dispose();
            }
        };
        btnGenerate.setPreferredSize(new Dimension(150, 40)); btnGenerate.setFont(new Font("Inter", Font.BOLD, 14));
        btnGenerate.setContentAreaFilled(false); btnGenerate.setBorderPainted(false); btnGenerate.setFocusPainted(false); btnGenerate.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        JButton btnCopy = new JButton("Copy to Clipboard") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create(); g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color base = new Color(40, 100, 60);
                if (getModel().isPressed()) g2.setColor(base.darker()); else if (getModel().isRollover()) g2.setColor(base.brighter()); else g2.setColor(base);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10); g2.setColor(Color.WHITE);
                FontMetrics fm = g2.getFontMetrics(); g2.drawString(getText(), (getWidth()-fm.stringWidth(getText()))/2, (getHeight()+fm.getAscent()-fm.getDescent())/2); g2.dispose();
            }
        };
        btnCopy.setPreferredSize(new Dimension(180, 40)); btnCopy.setFont(new Font("Inter", Font.BOLD, 14));
        btnCopy.setContentAreaFilled(false); btnCopy.setBorderPainted(false); btnCopy.setFocusPainted(false); btnCopy.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        btnGenerate.addActionListener(e -> {
            String in = inputField.getText();
            if (in.isEmpty()) { outputArea.setText("// Please enter a string first."); return; }
            int sel = methodCombo.getSelectedIndex();
            StringBuilder sb = new StringBuilder();
            if (sel == 0) {
                sb.append("new String(new byte[]{");
                byte[] b = in.getBytes(StandardCharsets.UTF_8);
                for (int i=0; i<b.length; i++) {
                    sb.append(b[i]);
                    if (i < b.length - 1) sb.append(", ");
                }
                sb.append("}, java.nio.charset.StandardCharsets.UTF_8)");
            } else if (sel == 1) {
                String b64 = Base64.getEncoder().encodeToString(in.getBytes(StandardCharsets.UTF_8));
                sb.append("new String(java.util.Base64.getDecoder().decode(\"").append(b64).append("\"), java.nio.charset.StandardCharsets.UTF_8)");
            } else if (sel == 2) {
                String rev = new StringBuilder(in).reverse().toString();
                sb.append("new StringBuilder(\"").append(rev.replace("\"", "\\\"")).append("\").reverse().toString()");
            } else if (sel == 3) {
                sb.append("new String(new char[]{");
                char[] c = in.toCharArray();
                for (int i=0; i<c.length; i++) {
                    sb.append("'").append(c[i] == '\\' ? "\\\\" : c[i] == '\'' ? "\\'" : c[i]).append("'");
                    if (i < c.length - 1) sb.append(", ");
                }
                sb.append("})");
            } else if (sel == 4) {
                sb.append("// 1. Paste this method somewhere in your class:\n");
                sb.append("private static String dec(int[] b) {\n");
                sb.append("    byte[] r = new byte[b.length];\n");
                sb.append("    for(int i=0; i<b.length; i++) r[i] = (byte)(b[i] ^ 13);\n");
                sb.append("    return new String(r, java.nio.charset.StandardCharsets.UTF_8);\n");
                sb.append("}\n\n");
                sb.append("// 2. Use this where you need the string:\n");
                sb.append("dec(new int[]{");
                byte[] b = in.getBytes(StandardCharsets.UTF_8);
                for (int i=0; i<b.length; i++) {
                    sb.append(b[i] ^ 13);
                    if (i < b.length - 1) sb.append(", ");
                }
                sb.append("})");
            }
            outputArea.setText(sb.toString());
        });
        
        btnCopy.addActionListener(e -> {
            String txt = outputArea.getText();
            if (txt.isEmpty() || txt.startsWith("// Please")) return;
            StringSelection selection = new StringSelection(txt);
            Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
            clipboard.setContents(selection, selection);
            btnCopy.setText("Copied!");
            new javax.swing.Timer(2000, ev -> btnCopy.setText("Copy to Clipboard")).start();
        });
        
        footer.add(btnGenerate);
        footer.add(btnCopy);
        root.add(footer, BorderLayout.SOUTH);
        
        return root;
    }

    private JPanel createDropZone() {
        JPanel p = new JPanel(new BorderLayout()) {
            private boolean isHovering = false;
            {
                new DropTarget(this, new DropTargetAdapter() {
                    public void dragEnter(DropTargetDragEvent e) { isHovering = true; repaint(); }
                    public void dragExit(DropTargetEvent e) { isHovering = false; repaint(); }
                    public void drop(DropTargetDropEvent e) {
                        isHovering = false; repaint();
                        try {
                            e.acceptDrop(DnDConstants.ACTION_COPY);
                            @SuppressWarnings("unchecked")
                            List<File> dropped = (List<File>) e.getTransferable().getTransferData(DataFlavor.javaFileListFlavor);
                            for (File f : dropped) addFilesRecursively(f);
                            statusLabel.setText(files.size() + " jars loaded.");
                        } catch (Exception ex) { ex.printStackTrace(); }
                    }
                });
            }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create(); g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (isHovering) g2.setColor(new Color(30, 30, 50)); else g2.setColor(new Color(18, 18, 25, 200));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2.setColor(isHovering ? Color.WHITE : ACCENT_LIGHT);
                g2.setStroke(new BasicStroke(isHovering ? 3 : 2, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 0, new float[]{15, 12}, 0));
                g2.drawRoundRect(2, 2, getWidth()-4, getHeight()-4, 20, 20); g2.dispose();
            }
        };
        p.setOpaque(false); p.setPreferredSize(new Dimension(0, 140));
        JLabel l = new JLabel("DRAG & DROP JARS HERE", SwingConstants.CENTER);
        l.setForeground(TEXT); l.setFont(new Font("Inter", Font.BOLD, 16)); p.add(l, BorderLayout.CENTER);
        return p;
    }

    private void addFilesRecursively(File f) {
        if (f.isDirectory()) {
            File[] subs = f.listFiles();
            if (subs != null) for (File sub : subs) addFilesRecursively(sub);
        } else if (f.getName().toLowerCase().endsWith(".jar") && !files.contains(f)) {
            files.add(f); log("[+] Added: " + f.getName());
        }
    }

    private void log(String m) {
        String time = new java.text.SimpleDateFormat("[HH:mm:ss] ").format(new java.util.Date());
        String formatted = m.startsWith("\n") ? "\n" + time + m.substring(1) : time + m;
        SwingUtilities.invokeLater(() -> { logArea.append(formatted + "\n"); 
logArea.setCaretPosition(logArea.getDocument().getLength()); });
    }

    private String findMainClass(File jarFile) {
        try (ZipFile zip = new ZipFile(jarFile)) {
            String[] descriptors = {"plugin.yml", "bungee.yml"};
            for (String desc : descriptors) {
                ZipEntry entry = zip.getEntry(desc);
                if (entry != null) {
                    try (BufferedReader reader = new BufferedReader(new InputStreamReader(zip.getInputStream(entry)))) {
                        String line; while ((line = reader.readLine()) != null) {
                            if (line.trim().startsWith("main:")) return line.split(":", 2)[1].trim().replace(".", "/");
                        }
                    }
                }
            }
            ZipEntry mf = zip.getEntry("META-INF/MANIFEST.MF");
            if (mf != null) {
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(zip.getInputStream(mf)))) {
                    String line; while ((line = reader.readLine()) != null) {
                        if (line.trim().startsWith("Main-Class:")) return line.split(":", 2)[1].trim().replace(".", "/");
                    }
                }
            }
        } catch (Exception ignored) {}
        return null;
    }

    private String identifyJar(File jarFile) {
        try (ZipFile zip = new ZipFile(jarFile)) {
            if (zip.getEntry("plugin.yml") != null) return "Minecraft Plugin (Spigot/Bukkit/Paper)";
            if (zip.getEntry("bungee.yml") != null) return "Minecraft Plugin (BungeeCord/Waterfall)";
            if (zip.getEntry("velocity-plugin.json") != null) return "Minecraft Plugin (Velocity)";
            if (zip.getEntry("META-INF/MANIFEST.MF") != null) return "Standard Java Application";
        } catch (Exception ignored) {}
        return "Unknown JAR / Library";
    }

    private void runObfuscation() {
        if (files.isEmpty()) return;
        actionBtn.setEnabled(false); progressBar.setIndeterminate(true); logArea.setText("");
        new Thread(() -> {
            try {
                String timestampStr = new java.text.SimpleDateFormat("yyyy-MM-dd_HH-mm-ss").format(new java.util.Date());
                File outDir = new File(workspaceDir, "output" + File.separator + timestampStr);
                File logDir = new File(workspaceDir, "logs");
                File tempDir = new File(workspaceDir, "temp");
                outDir.mkdirs(); logDir.mkdirs(); tempDir.mkdirs();

                String fVer = findVersionField.getText().trim();
                String rVer = replaceVersionField.getText().trim();

                for (File f : files) {
                    log("\n[>] OBFUSCATING: " + f.getName());
                    String outName = f.getName();
                    if (!fVer.isEmpty() && !rVer.isEmpty()) {
                        outName = outName.replace(fVer, rVer);
                    }
                    File output = new File(outDir, outName);
                    File tempFile = new File(tempDir, f.getName());
                    
                    String mainClass = findMainClass(f);
                    String jarType = identifyJar(f);
                    
                    log("[i] Detected Jar Type: " + jarType);
                    if (jarType.contains("Minecraft Plugin")) {
                        log("    [+] Applying specific heavy protections while safely exempting the Main Class.");
                    }

                    
                    List<String> targetPackages = null;
                    if (mainClass == null) {
                        String input = JOptionPane.showInputDialog(null,
                                "Could not find plugin.yml or Main-Class in " + f.getName() + ".\n" +
                                "Enter the main packages you want to obfuscate (comma separated):\n" +
                                "(e.g. dev/skidgui, dev/skidfuscator, org/mapleir)\n" +
                                "Leave empty to attempt obfuscating everything.",
                                "dev/skidgui, dev/skidfuscator, org/mapleir");
                        
                        if (input == null) {
                            log("[-] Obfuscation cancelled for " + f.getName());
                            continue;
                        }
                        if (!input.trim().isEmpty()) {
                            targetPackages = Arrays.stream(input.split(","))
                                    .map(String::trim)
                                    .collect(java.util.stream.Collectors.toList());
                        }
                    } else if (mainClass.contains("/")) {
                        String mainPkg = mainClass.substring(0, mainClass.lastIndexOf('/'));
                        targetPackages = Collections.singletonList(mainPkg);
                    }
                    
                    List<String> trollsToInject = new ArrayList<>();
                    String watermark = watermarkField.getText().trim();
                    if (!watermark.isEmpty()) trollsToInject.add(watermark);
                    if (pickRandomTrollsToggle != null && pickRandomTrollsToggle.isSelected()) {
                        for (JCheckBox cb : dynamicTrolls) {
                            trollsToInject.add(trollMap.get(cb));
                        }
                    } else {
                        for (JCheckBox cb : dynamicTrolls) {
                            if (cb.isSelected()) trollsToInject.add(trollMap.get(cb));
                        }
                    }
                    
                    boolean renameNames = nameObfToggle.isSelected();
                    log("[>] Step 1: Processing Jar (Name Obfuscation=" + renameNames + ", Trolls=" + trollsToInject.size() + ")...");
                    String selectedStyle = ((String) styleCombo.getSelectedItem()).split(" ")[0];
                    if (renameNames) log("    Style selected: " + selectedStyle);
                    
                    NameObfuscator.obfuscate(f, tempFile, renameNames, selectedStyle, targetPackages, new ArrayList<>(), linkToggle.isSelected());
                    
                    if (hackFakeDeps.isSelected()) {
                        log("    Injecting Fake Dependencies...");
                        NameObfuscator.injectFakeDeps(tempFile);
                    }
                    log("[+] Jar processing complete.");

                    List<String> exempts = new ArrayList<>(Arrays.asList("org/bukkit/**", "org/spigotmc/**", "com/destroystokyo/paper/**", "net/md_5/bungee/**", "com/velocitypowered/api/**"));
                    if (mainClass != null) {
                        if (jarType.contains("Minecraft Plugin")) {
                            exempts.add(mainClass);
                            exempts.add(mainClass + "/**"); // Prevent methods from being renamed for plugins
                        } else {
                            log("    [i] Standard App detected. Allowing heavy obfuscation on main class: " + mainClass);
                        }
                    }
                    if (targetPackages != null && !targetPackages.isEmpty()) {
                        try (java.util.zip.ZipFile zip = new java.util.zip.ZipFile(f)) {
                            Enumeration<? extends java.util.zip.ZipEntry> entries = zip.entries();
                            Set<String> allPkgs = new HashSet<>();
                            while (entries.hasMoreElements()) {
                                java.util.zip.ZipEntry entry = entries.nextElement();
                                if (entry.getName().endsWith(".class")) {
                                    String pkg = entry.getName().substring(0, entry.getName().lastIndexOf('/'));
                                    allPkgs.add(pkg);
                                }
                            }
                            for (String pkg : allPkgs) {
                                boolean isTarget = false;
                                for (String tp : targetPackages) {
                                    if (pkg.startsWith(tp)) {
                                        isTarget = true;
                                        break;
                                    }
                                }
                                if (!isTarget) {
                                    exempts.add(pkg + "/**");
                                }
                            }
                        } catch (Exception ignored) {}
                    }

                    String exemptStr = String.join("\", \"", exempts);
                    File hoconFile = new File(logDir, "config.hocon");
                    
                    // Base dictionary on style selection
                    String dictStyle = ((String) styleCombo.getSelectedItem()).split(" ")[0];
                    if (dictStyle.equals("BARCODE")) dictStyle = "Il";
                    else if (dictStyle.equals("ALPHABET")) dictStyle = "Alphabet";
                    else dictStyle = "Alphabet";
                    
                    String hocon = "skidfuscator {\n" +
                                   "  phantom = true\n" +
                                   "  transformers {\n" +
                                   "    string-obfuscation { enabled = " + stringToggle.isSelected() + " }\n" +
                                   "    flow-obfuscation { enabled = " + (flowToggle != null ? flowToggle.isSelected() : true) + " }\n" +
                                   "    number-obfuscation { enabled = " + numToggle.isSelected() + " }\n" +
                                   "    reference-obfuscation { enabled = true }\n" + // References are essential for linking
                                   "    exception-obfuscation { enabled = " + (excToggle != null ? excToggle.isSelected() : true) + " }\n" +
                                   "    crasher { enabled = " + crasherToggle.isSelected() + " }\n" +
                                   "    renamer {\n" +
                                   "      enabled = true\n" +
                                   "      dictionary = " + dictStyle + "\n" +
                                   "      force-obfuscation = true\n" +
                                   "      repackage-classes = \"\"\n" +
                                   "    }\n" +
                                   "  }\n" +
                                   "  exempt = [\"" + exemptStr + "\"]\n" +
                                   "}\n";
                    Files.writeString(hoconFile.toPath(), hocon);

                    log("[>] Step 2: Running Skidfuscator engine...");
                    File skLog = new File(logDir, "skidfuscator_error.log");
                    try {
                        String javaHome = System.getProperty("java.home");
                        String javaBin = javaHome + File.separator + "bin" + File.separator + "java";
                        String classPath = System.getProperty("java.class.path");
                        
                        File trollFile = new File(logDir, "trolls.txt");
                        if (trollsToInject != null && !trollsToInject.isEmpty()) {
                            Files.writeString(trollFile.toPath(), String.join("===TROLL===\n", trollsToInject));
                        } else if (trollFile.exists()) {
                            trollFile.delete();
                        }

                        ProcessBuilder pb = new ProcessBuilder(
                                javaBin,
                                "-cp", classPath,
                                "-Dsmartob.style=" + styleCombo.getSelectedItem().toString(),
                                "-Dsmartob.trollFile=" + trollFile.getAbsolutePath(),
                                "-Dsmartob.trollAmount=" + trollLevel,
                                "dev.skidfuscator.obfuscator.SkidfuscatorMain",
                                "obfuscate", tempFile.getAbsolutePath(),
                                "-o", output.getAbsolutePath(),
                                "--config", hoconFile.getAbsolutePath(),
                                "--debug"
                        );
                        pb.directory(logDir);
                        pb.redirectErrorStream(true);
                        
                        Process process = pb.start();
                        
                        try (java.io.BufferedReader reader = new java.io.BufferedReader(new java.io.InputStreamReader(process.getInputStream()))) {
                            String line;
                            while ((line = reader.readLine()) != null) {
                                log(line);
                            }
                        }
                        
                        int exitCode = process.waitFor();
                        
                        if (exitCode == 0) {
                            if (localVariablesBarcodeToggle.isSelected()) {
                                log("[>] Step 3: Injecting Fake Local Variables (" + dictStyle + ")...");
                                NameObfuscator.injectFakeLocalVariables(output, dictStyle);
                            }
                            
                            if (hackZipCorrupt.isSelected()) {
                                log("[>] Step 4: Corrupting ZIP headers to break archivers...");
                                NameObfuscator.corruptZipHeaders(output);
                                log("    ZIP Corruption successful.");
                            }
                        } else {
                            log("[!] Skidfuscator failed with code " + exitCode + ". Check logs for details.");
                        }
                    } catch (Exception ex) {
                        log("[!] Skidfuscator execution error: " + ex.getMessage());
                        ex.printStackTrace();
                    } finally {
                        
                        try {
                            // Don't delete skidfuscator.log so the user can view the full raw logs
                            File mapDir = new File(logDir, "mappings");
                            if (mapDir.exists() && mapDir.isDirectory()) {
                                for (File mf : mapDir.listFiles()) mf.delete();
                                mapDir.delete();
                            }
                        } catch (Exception ignored) {}
                    }
                    
                    if (output.exists() && output.length() > 0) {
                        log("[+] Skidfuscator complete. Output saved!");
                        cleanOlderVersions(output, outDir);
                        exportedFiles.add(output);
                    } else {
                        log("[-] FAILED: Skidfuscator failed to generate output.");
                        log("[>] Copying Name-Obfuscator only result to output as fallback...");
                        try {
                            Files.copy(tempFile.toPath(), output.toPath(), StandardCopyOption.REPLACE_EXISTING);
                            log("[+] Fallback output saved successfully.");
                            cleanOlderVersions(output, outDir);
                            exportedFiles.add(output);
                        } catch (Exception copyEx) {
                            log("[-] Fallback copy failed: " + copyEx.getMessage());
                        }
                    }
                }
                SwingUtilities.invokeLater(() -> {
                    statusLabel.setText("FINISHED!"); progressBar.setIndeterminate(false); progressBar.setValue(100);
                    actionBtn.setEnabled(true); 
                    if (!exportedFiles.isEmpty()) {
                        cardLayout.show(contentPanel, "OUTPUTS");
                        refreshOutputsTab();
                    } else {
                        try { Desktop.getDesktop().open(outDir); } catch (Exception ignored) {}
                    }
                    files.clear();
                });
            } catch (Throwable ex) {
                java.io.StringWriter sw = new java.io.StringWriter();
                ex.printStackTrace(new java.io.PrintWriter(sw));
                log("[!] FATAL ERROR: " + ex.getMessage() + "\n" + sw.toString());
                SwingUtilities.invokeLater(() -> {
                    statusLabel.setText("ERROR"); progressBar.setIndeterminate(false);
                    actionBtn.setEnabled(true);
                });
            }
        }).start();
    }

    private void cleanOlderVersions(File newFile, File outDir) {
        String newName = newFile.getName();
        String baseName = newName.replaceAll("[-_\\\\. ]v?[0-9]+[0-9\\\\.]*(-.*)?\\\\.jar$", "");
        if (baseName.isEmpty() || baseName.equals(newName)) return;
        
        File[] dirFiles = outDir.listFiles();
        if (dirFiles == null) return;
        for (File f : dirFiles) {
            if (f.getName().equals(newName)) continue;
            String fBase = f.getName().replaceAll("[-_\\\\. ]v?[0-9]+[0-9\\\\.]*(-.*)?\\\\.jar$", "");
            if (baseName.equals(fBase)) {
                log("[>] Found older version: " + f.getName() + " - Deleting it to keep output clean.");
                f.delete();
            }
        }
    }

    private File findSkidJar() {
        File libs = new File(workspaceDir, "libs");
        if (!libs.exists()) return null;
        File[] matches = libs.listFiles((dir, name) -> name.toLowerCase().endsWith(".jar") && name.toLowerCase().contains("skidfuscator"));
        return (matches != null && matches.length > 0) ? matches[0] : null;
    }

    private void setupWindow() {
        setTitle("Smart-OB — Premium Obfuscator"); setDefaultCloseOperation(EXIT_ON_CLOSE); setSize(850, 850); setLocationRelativeTo(null);
    }

    private static class DarkComboBoxUI extends javax.swing.plaf.basic.BasicComboBoxUI {
        @Override
        public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
            g.setColor(CARD);
            g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
        }

        @Override
        protected JButton createArrowButton() {
            JButton button = new JButton() {
                @Override
                public void paint(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    if (getModel().isRollover() || getModel().isPressed()) g2.setColor(new Color(40, 40, 60));
                    else g2.setColor(CARD);
                    g2.fillRect(0, 0, getWidth(), getHeight());
                    
                    int size = 10;
                    int x = (getWidth() - size) / 2;
                    int y = (getHeight() - (size / 2)) / 2;
                    
                    g2.setColor(ACCENT);
                    int[] xPoints = {x, x + size, x + size / 2};
                    int[] yPoints = {y, y, y + size / 2};
                    g2.fillPolygon(xPoints, yPoints, 3);
                    g2.dispose();
                }
            };
            button.setPreferredSize(new Dimension(30, 0));
            button.setBorder(BorderFactory.createEmptyBorder());
            button.setContentAreaFilled(false);
            button.setCursor(new Cursor(Cursor.HAND_CURSOR));
            return button;
        }
    }

    private static class DarkComboBoxRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            if (index == -1) {
                setBackground(CARD);
                setForeground(ACCENT_LIGHT);
            } else if (isSelected) {
                setBackground(ACCENT);
                setForeground(Color.WHITE);
            } else {
                setBackground(new Color(25, 25, 30));
                setForeground(ACCENT_LIGHT);
            }
            setOpaque(true);
            setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
            return this;
        }
    }

    private static class ModernScrollBarUI extends javax.swing.plaf.basic.BasicScrollBarUI {
        @Override protected void configureScrollBarColors() {
            this.thumbColor = ACCENT;
            this.trackColor = new Color(0, 0, 0, 0);
        }
        @Override protected JButton createDecreaseButton(int orientation) { return createZeroButton(); }
        @Override protected JButton createIncreaseButton(int orientation) { return createZeroButton(); }
        private JButton createZeroButton() {
            JButton button = new JButton();
            Dimension zeroDim = new Dimension(0, 0);
            button.setPreferredSize(zeroDim);
            button.setMinimumSize(zeroDim);
            button.setMaximumSize(zeroDim);
            return button;
        }
        @Override protected void paintTrack(Graphics g, JComponent c, Rectangle trackBounds) {}
        @Override protected void paintThumb(Graphics g, JComponent c, Rectangle thumbBounds) {
            if(thumbBounds.isEmpty() || !scrollbar.isEnabled()) return;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(isDragging ? ACCENT_LIGHT : ACCENT);
            g2.fillRoundRect(thumbBounds.x + 2, thumbBounds.y + 2, thumbBounds.width - 4, thumbBounds.height - 4, 8, 8);
            g2.dispose();
        }
    }
}
