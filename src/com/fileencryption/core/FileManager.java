package com.fileencryption.core;

import com.fileencryption.exception.InvalidPasswordException;
import java.io.*;
import java.security.NoSuchAlgorithmException;

/**
 * Handles all file operations including encryption and decryption
 */
public class FileManager {
    private CipherEngine cipherEngine;
    private ProgressCallback callback;
    
    public FileManager() {
        this.cipherEngine = new CipherEngine();
    }
    
    public void setProgressCallback(ProgressCallback callback) {
        this.callback = callback;
    }
    
    /**
     * Encrypts a file with the given password
     */
    public void encryptFile(File inputFile, String password, File outputFile) 
            throws IOException, NoSuchAlgorithmException {
        
        if (callback != null) {
            callback.onStatusUpdate("Reading file...");
        }
        
        // Read entire file
        byte[] fileData = readFile(inputFile);
        
        if (callback != null) {
            callback.onProgressUpdate(25);
            callback.onStatusUpdate("Generating encryption key...");
        }
        
        // Generate key from password
        byte[] key = cipherEngine.generateKey(password);
        
        if (callback != null) {
            callback.onProgressUpdate(50);
            callback.onStatusUpdate("Encrypting data...");
        }
        
        // Encrypt the data
        byte[] encryptedData = cipherEngine.encryptData(fileData, key);
        
        // Create header
        byte[] header = cipherEngine.createFileHeader(fileData, key);
        
        if (callback != null) {
            callback.onProgressUpdate(75);
            callback.onStatusUpdate("Writing encrypted file...");
        }
        
        // Write header + encrypted data to output file
        writeEncryptedFile(outputFile, header, encryptedData);
        
        if (callback != null) {
            callback.onProgressUpdate(100);
            callback.onStatusUpdate("Encryption complete!");
        }
    }
    
    /**
     * Decrypts a file with the given password
     */
    public void decryptFile(File inputFile, String password, File outputFile) 
            throws IOException, NoSuchAlgorithmException, InvalidPasswordException {
        
        if (callback != null) {
            callback.onStatusUpdate("Reading encrypted file...");
        }
        
        // Read entire encrypted file
        byte[] encryptedFileData = readFile(inputFile);
        
        if (callback != null) {
            callback.onProgressUpdate(25);
            callback.onStatusUpdate("Validating password...");
        }
        
        // Generate key from password
        byte[] key = cipherEngine.generateKey(password);
        
        // Extract header and data
        byte[] header = new byte[cipherEngine.getHeaderSize()];
        System.arraycopy(encryptedFileData, 0, header, 0, header.length);
        
        byte[] encryptedData = cipherEngine.extractDataFromEncryptedFile(encryptedFileData);
        
        // Decrypt data first to validate
        byte[] decryptedData = cipherEngine.decryptData(encryptedData, key);
        
        // Validate header and password
        cipherEngine.validateHeader(header, decryptedData, key);
        
        if (callback != null) {
            callback.onProgressUpdate(50);
            callback.onStatusUpdate("Decrypting data...");
        }
        
        // Write decrypted data to output file
        writeFile(outputFile, decryptedData);
        
        if (callback != null) {
            callback.onProgressUpdate(100);
            callback.onStatusUpdate("Decryption complete!");
        }
    }
    
    /**
     * Reads a file into byte array
     */
    private byte[] readFile(File file) throws IOException {
        try (FileInputStream fis = new FileInputStream(file);
             ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
            
            byte[] buffer = new byte[4096];
            int bytesRead;
            
            while ((bytesRead = fis.read(buffer)) != -1) {
                bos.write(buffer, 0, bytesRead);
                
                // Update progress if callback exists
                if (callback != null && file.length() > 0) {
                    int progress = (int) (bos.size() * 100 / file.length());
                    callback.onProgressUpdate(Math.min(progress, 100));
                }
            }
            
            return bos.toByteArray();
        }
    }
    
    /**
     * Writes data to a file
     */
    private void writeFile(File file, byte[] data) throws IOException {
        try (FileOutputStream fos = new FileOutputStream(file);
             BufferedOutputStream bos = new BufferedOutputStream(fos)) {
            bos.write(data);
        }
    }
    
    /**
     * Writes header + encrypted data to file
     */
    private void writeEncryptedFile(File file, byte[] header, byte[] encryptedData) 
            throws IOException {
        try (FileOutputStream fos = new FileOutputStream(file);
             BufferedOutputStream bos = new BufferedOutputStream(fos)) {
            bos.write(header);
            bos.write(encryptedData);
        }
    }
    
    /**
     * Gets file extension for encrypted files
     */
    public String getEncryptedFileExtension() {
        return ".enc";
    }
}
