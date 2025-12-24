package com.fileencryption.ui;

import com.fileencryption.core.FileManager;
import com.fileencryption.core.ProgressCallback;
import com.fileencryption.exception.InvalidPasswordException;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;

public class FileEncryptionTool extends JFrame implements ProgressCallback {
    // UI Components
    private JTextField filePathField;
    private JPasswordField passwordField;
    private JButton browseButton, encryptButton, decryptButton, clearButton;
    private JProgressBar progressBar;
    private JTextArea statusArea;
    private JLabel statusLabel;
    private JCheckBox showPasswordCheck;
    
    // File manager
    private FileManager fileManager;
    private File selectedFile;
    
    public FileEncryptionTool() {
        fileManager = new FileManager();
        fileManager.setProgressCallback(this);
        initComponents();
        setupLayout();
        setupListeners();
        setVisible(true);
    }
    
    private void initComponents() {
        setTitle("Secure File Vault - Encryption Tool");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(700, 600);
        setLocationRelativeTo(null);
        
        // File path field
        filePathField = new JTextField(30);
        filePathField.setEditable(false);
        filePathField.setFont(new Font("Arial", Font.PLAIN, 14));
        
        // Browse button
        browseButton = new JButton("Browse Files");
        browseButton.setFont(new Font("Arial", Font.BOLD, 14));
        browseButton.setBackground(new Color(70, 130, 180));
        browseButton.setForeground(Color.WHITE);
        browseButton.setFocusPainted(false);
        
        // Password field
        passwordField = new JPasswordField(20);
        passwordField.setFont(new Font("Arial", Font.PLAIN, 14));
        
        // Show password checkbox
        showPasswordCheck = new JCheckBox("Show Password");
        showPasswordCheck.setFont(new Font("Arial", Font.PLAIN, 12));
        
        // Action buttons
        encryptButton = createActionButton("ENCRYPT", new Color(34, 139, 34));
        decryptButton = createActionButton("DECRYPT", new Color(30, 144, 255));
        clearButton = createActionButton("CLEAR", new Color(220, 20, 60));
        
        // Progress bar
        progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(true);
        progressBar.setForeground(new Color(0, 100, 0));
        progressBar.setBackground(new Color(240, 240, 240));
        progressBar.setFont(new Font("Arial", Font.BOLD, 12));
        
        // Status area
        statusArea = new JTextArea(10, 50);
        statusArea.setEditable(false);
        statusArea.setLineWrap(true);
        statusArea.setWrapStyleWord(true);
        statusArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        statusArea.setBackground(new Color(245, 245, 245));
        statusArea.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));
        
        // Status label
        statusLabel = new JLabel("Ready to encrypt/decrypt files");
        statusLabel.setFont(new Font("Arial", Font.BOLD, 14));
        statusLabel.setForeground(new Color(0, 100, 0));
    }
    
    private JButton createActionButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(color.darker(), 2),
            BorderFactory.createEmptyBorder(8, 20, 8, 20)
        ));
        
        // Hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(color.brighter());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(color);
            }
        });
        
        return button;
    }
    
    private void setupLayout() {
        // Main panel with BorderLayout
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        mainPanel.setBackground(Color.WHITE);
        
        // ===== TOP PANEL: Title =====
        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(new Color(41, 128, 185));
        titlePanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JLabel titleLabel = new JLabel(" SECURE FILE VAULT");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        titlePanel.add(titleLabel);
        
        // ===== CENTER PANEL: Controls =====
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setBackground(Color.WHITE);
        centerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // File Selection Panel
        JPanel filePanel = createSectionPanel(" FILE SELECTION");
        JPanel fileInputPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        fileInputPanel.setBackground(Color.WHITE);
        fileInputPanel.add(new JLabel("File Path:"));
        fileInputPanel.add(filePathField);
        fileInputPanel.add(browseButton);
        filePanel.add(fileInputPanel);
        
        // Password Panel
        JPanel passwordPanel = createSectionPanel(" PASSWORD");
        JPanel passwordInputPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        passwordInputPanel.setBackground(Color.WHITE);
        passwordInputPanel.add(new JLabel("Password:"));
        passwordInputPanel.add(passwordField);
        passwordInputPanel.add(showPasswordCheck);
        passwordPanel.add(passwordInputPanel);
        
        // Buttons Panel
        JPanel buttonPanel = createSectionPanel(" ACTIONS");
        JPanel buttonContainer = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonContainer.setBackground(Color.WHITE);
        buttonContainer.add(encryptButton);
        buttonContainer.add(decryptButton);
        buttonContainer.add(clearButton);
        buttonPanel.add(buttonContainer);
        
        // Add sections to center panel
        centerPanel.add(filePanel);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        centerPanel.add(passwordPanel);
        centerPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        centerPanel.add(buttonPanel);
        
        // ===== BOTTOM PANEL: Progress & Status =====
        JPanel bottomPanel = new JPanel(new BorderLayout(10, 10));
        bottomPanel.setBackground(Color.WHITE);
        
        // Progress Panel
        JPanel progressPanel = new JPanel(new BorderLayout(5, 5));
        progressPanel.setBackground(Color.WHITE);
        progressPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(Color.GRAY), " PROGRESS"));
        progressPanel.add(progressBar, BorderLayout.CENTER);
        
        // Status Panel
        JPanel statusPanel = new JPanel(new BorderLayout(5, 5));
        statusPanel.setBackground(Color.WHITE);
        statusPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(Color.GRAY), " ACTIVITY LOG"));
        statusPanel.add(new JScrollPane(statusArea), BorderLayout.CENTER);
        
        bottomPanel.add(progressPanel, BorderLayout.NORTH);
        bottomPanel.add(statusPanel, BorderLayout.CENTER);
        bottomPanel.add(statusLabel, BorderLayout.SOUTH);
        
        // Add all panels to main panel
        mainPanel.add(titlePanel, BorderLayout.NORTH);
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);
        
        setContentPane(mainPanel);
    }
    
    private JPanel createSectionPanel(String title) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(180, 180, 180)), title),
            BorderFactory.createEmptyBorder(5, 10, 10, 10)
        ));
        return panel;
    }
    
    private void setupListeners() {
        browseButton.addActionListener(e -> browseFile());
        encryptButton.addActionListener(e -> encryptFile());
        decryptButton.addActionListener(e -> decryptFile());
        clearButton.addActionListener(e -> clearAll());
        showPasswordCheck.addActionListener(e -> togglePasswordVisibility());
    }
    
    private void togglePasswordVisibility() {
        if (showPasswordCheck.isSelected()) {
            passwordField.setEchoChar((char) 0);
        } else {
            passwordField.setEchoChar('•');
        }
    }
    
    private void clearAll() {
        filePathField.setText("");
        passwordField.setText("");
        statusArea.setText("");
        selectedFile = null;
        progressBar.setValue(0);
        statusLabel.setText("Ready to encrypt/decrypt files");
        statusLabel.setForeground(new Color(0, 100, 0));
        addLog("System cleared. Ready for new operation.");
    }
    
    private void addLog(String message) {
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss");
        String timestamp = sdf.format(new Date());
        statusArea.append("[" + timestamp + "] " + message + "\n");
        statusArea.setCaretPosition(statusArea.getDocument().getLength());
    }
    
    private void browseFile() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Select File to Encrypt/Decrypt");
        fileChooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
        fileChooser.setAcceptAllFileFilterUsed(true);
        
        int result = fileChooser.showOpenDialog(this);
        
        if (result == JFileChooser.APPROVE_OPTION) {
            selectedFile = fileChooser.getSelectedFile();
            filePathField.setText(selectedFile.getAbsolutePath());
            
            String fileName = selectedFile.getName();
            long fileSize = selectedFile.length();
            String sizeText;
            
            if (fileSize > 1024 * 1024) {
                sizeText = String.format("%.2f MB", fileSize / (1024.0 * 1024.0));
            } else if (fileSize > 1024) {
                sizeText = String.format("%.2f KB", fileSize / 1024.0);
            } else {
                sizeText = fileSize + " bytes";
            }
            
            addLog("Selected: " + fileName + " (" + sizeText + ")");
            
            if (fileName.toLowerCase().endsWith(".enc")) {
                statusLabel.setText("Encrypted file detected - Ready for decryption");
                statusLabel.setForeground(Color.BLUE);
            } else {
                statusLabel.setText("File ready for encryption");
                statusLabel.setForeground(new Color(0, 100, 0));
            }
        }
    }
    
    private void encryptFile() {
        if (selectedFile == null) {
            JOptionPane.showMessageDialog(this, 
                "Please select a file first!\nClick 'Browse Files' button.", 
                "No File Selected", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String password = new String(passwordField.getPassword());
        if (password.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Please enter a password!", 
                "Password Required", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String outputPath = selectedFile.getAbsolutePath() + fileManager.getEncryptedFileExtension();
        File outputFile = new File(outputPath);
        
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                try {
                    fileManager.encryptFile(selectedFile, password, outputFile);
                    SwingUtilities.invokeLater(() -> {
                        addLog(" ENCRYPTION SUCCESSFUL!");
                        addLog("   Original: " + selectedFile.getName());
                        addLog("   Encrypted: " + outputFile.getName());
                        
                        statusLabel.setText("Encryption successful!");
                        statusLabel.setForeground(new Color(0, 150, 0));
                        
                        JOptionPane.showMessageDialog(FileEncryptionTool.this,
                            " File encrypted successfully!\n\n" +
                            "Original: " + selectedFile.getName() + "\n" +
                            "Encrypted: " + outputFile.getName() + "\n\n" +
                            " Remember your password!\n" +
                            "Without it, the file cannot be decrypted.",
                            "Encryption Complete",
                            JOptionPane.INFORMATION_MESSAGE);
                    });
                } catch (Exception ex) {
                    SwingUtilities.invokeLater(() -> {
                        addLog(" Encryption Failed: " + ex.getMessage());
                        statusLabel.setText("Encryption failed!");
                        statusLabel.setForeground(Color.RED);
                        JOptionPane.showMessageDialog(FileEncryptionTool.this,
                            "Encryption failed!\nError: " + ex.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                    });
                }
                return null;
            }
        };
        
        worker.execute();
    }
    
    private void decryptFile() {
        if (selectedFile == null) {
            JOptionPane.showMessageDialog(this, 
                "Please select an encrypted file (.enc) first!", 
                "No File Selected", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String fileName = selectedFile.getName();
        if (!fileName.endsWith(".enc")) {
            int response = JOptionPane.showConfirmDialog(this,
                "This file doesn't have .enc extension.\n" +
                "Are you sure it's an encrypted file?\n\n" +
                "File: " + fileName,
                "Not an .enc File",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);
            
            if (response != JOptionPane.YES_OPTION) {
                return;
            }
        }
        
        String password = new String(passwordField.getPassword());
        if (password.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Please enter the password used for encryption!", 
                "Password Required", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Preserve original file extension
        String outputPath;
        if (fileName.endsWith(".enc")) {
            String originalName = fileName.substring(0, fileName.length() - 4);
            int lastDotIndex = originalName.lastIndexOf('.');
            if (lastDotIndex > 0) {
                String nameWithoutExt = originalName.substring(0, lastDotIndex);
                String extension = originalName.substring(lastDotIndex);
                outputPath = nameWithoutExt + "_decrypted" + extension;
            } else {
                outputPath = originalName + "_decrypted";
            }
        } else {
            outputPath = fileName + "_decrypted";
        }
        
        File outputFile = new File(selectedFile.getParent(), outputPath);
        
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                try {
                    fileManager.decryptFile(selectedFile, password, outputFile);
                    SwingUtilities.invokeLater(() -> {
                        addLog(" DECRYPTION SUCCESSFUL!");
                        addLog("   Encrypted: " + selectedFile.getName());
                        addLog("   Decrypted: " + outputFile.getName());
                        
                        statusLabel.setText("Decryption successful!");
                        statusLabel.setForeground(new Color(0, 150, 0));
                        
                        JOptionPane.showMessageDialog(FileEncryptionTool.this,
                            " File decrypted successfully!\n\n" +
                            "Encrypted: " + selectedFile.getName() + "\n" +
                            "Decrypted: " + outputFile.getName() + "\n" +
                            "Location: " + outputFile.getParent(),
                            "Decryption Complete",
                            JOptionPane.INFORMATION_MESSAGE);
                    });
                } catch (InvalidPasswordException ex) {
                    SwingUtilities.invokeLater(() -> {
                        addLog(" DECRYPTION FAILED: WRONG PASSWORD!");
                        statusLabel.setText("Wrong password!");
                        statusLabel.setForeground(Color.RED);
                        JOptionPane.showMessageDialog(FileEncryptionTool.this,
                            " WRONG PASSWORD!\n\n" +
                            "The password you entered is incorrect.\n" +
                            "Please enter the correct password used during encryption.",
                            "Invalid Password",
                            JOptionPane.ERROR_MESSAGE);
                    });
                } catch (Exception ex) {
                    SwingUtilities.invokeLater(() -> {
                        addLog(" Decryption Failed: " + ex.getMessage());
                        statusLabel.setText("Decryption failed!");
                        statusLabel.setForeground(Color.RED);
                        JOptionPane.showMessageDialog(FileEncryptionTool.this,
                            "Decryption failed!\nError: " + ex.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                    });
                }
                return null;
            }
        };
        
        worker.execute();
    }
    
    // ProgressCallback interface methods
    @Override
    public void onProgressUpdate(int progress) {
        SwingUtilities.invokeLater(() -> {
            progressBar.setValue(progress);
        });
    }
    
    @Override
    public void onStatusUpdate(String message) {
        SwingUtilities.invokeLater(() -> {
            addLog(message);
        });
    }
    
    @Override
    public void onComplete(boolean success, String message) {
        SwingUtilities.invokeLater(() -> {
            if (success) {
                statusLabel.setText("Operation completed successfully");
                statusLabel.setForeground(new Color(0, 150, 0));
            } else {
                statusLabel.setText("Operation failed");
                statusLabel.setForeground(Color.RED);
            }
        });
    }
}