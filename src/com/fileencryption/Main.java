package com.fileencryption;

import com.fileencryption.ui.FileEncryptionTool;

public class Main {
    public static void main(String[] args) {
        // Use invokeLater to ensure thread safety for Swing components
        javax.swing.SwingUtilities.invokeLater(() -> {
            FileEncryptionTool tool = new FileEncryptionTool();
            tool.setVisible(true);
        });
    }
}
