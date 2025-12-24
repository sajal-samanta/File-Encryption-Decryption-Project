package com.fileencryption.core;

import com.fileencryption.exception.InvalidPasswordException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;

/**
 * Core encryption/decryption engine using custom XOR-based algorithm
 */
public class CipherEngine {
    private static final String MAGIC_HEADER = "FENC";
    private static final int HEADER_SIZE = 16; // MAGIC(4) + CHECKSUM(8) + VERSION(4)
    private static final int KEY_LENGTH = 32; // SHA-256 produces 32 bytes
    
    /**
     * Generates encryption key from password using SHA-256
     */
    public byte[] generateKey(String password) throws NoSuchAlgorithmException {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        return digest.digest(password.getBytes());
    }
    
    /**
     * Creates file header with magic bytes and checksum
     */
    public byte[] createFileHeader(byte[] fileData, byte[] key) {
        byte[] header = new byte[HEADER_SIZE];
        
        // Add magic bytes (first 4 bytes)
        System.arraycopy(MAGIC_HEADER.getBytes(), 0, header, 0, 4);
        
        // Generate checksum (next 8 bytes)
        byte[] checksum = calculateChecksum(fileData, key);
        System.arraycopy(checksum, 0, header, 4, 8);
        
        // Add version info (last 4 bytes)
        byte[] version = {0x01, 0x00, 0x00, 0x00}; // Version 1.0.0.0
        System.arraycopy(version, 0, header, 12, 4);
        
        return header;
    }
    
    /**
     * Validates file header and password
     */
    public boolean validateHeader(byte[] header, byte[] fileData, byte[] key) 
            throws InvalidPasswordException {
        // Check magic bytes
        String magic = new String(header, 0, 4);
        if (!magic.equals(MAGIC_HEADER)) {
            throw new InvalidPasswordException("File is not encrypted with this tool!");
        }
        
        // Extract checksum from header
        byte[] storedChecksum = new byte[8];
        System.arraycopy(header, 4, storedChecksum, 0, 8);
        
        // Calculate actual checksum
        byte[] actualChecksum = calculateChecksum(fileData, key);
        
        // Compare checksums
        if (!Arrays.equals(storedChecksum, actualChecksum)) {
            throw new InvalidPasswordException();
        }
        
        return true;
    }
    
    /**
     * Calculates 8-byte checksum of file data XORed with key
     */
    private byte[] calculateChecksum(byte[] data, byte[] key) {
        byte[] checksum = new byte[8];
        
        // Simple XOR-based checksum algorithm
        for (int i = 0; i < 8; i++) {
            checksum[i] = 0;
            for (int j = i; j < data.length; j += 8) {
                checksum[i] ^= data[j];
                if (j < key.length) {
                    checksum[i] ^= key[j % key.length];
                }
            }
        }
        
        return checksum;
    }
    
    /**
     * Encrypts data using XOR with key (streaming capable)
     */
    public byte[] encryptData(byte[] data, byte[] key) {
        byte[] encrypted = new byte[data.length];
        
        for (int i = 0; i < data.length; i++) {
            // XOR each byte with key byte (cycling through key)
            encrypted[i] = (byte) (data[i] ^ key[i % key.length]);
            
            // Additional transformation for stronger encryption
            encrypted[i] = (byte) ((encrypted[i] + key[(i + 1) % key.length]) & 0xFF);
        }
        
        return encrypted;
    }
    
    /**
     * Decrypts data using XOR with key (streaming capable)
     */
    public byte[] decryptData(byte[] data, byte[] key) {
        byte[] decrypted = new byte[data.length];
        
        for (int i = 0; i < data.length; i++) {
            // Reverse the transformation
            byte temp = (byte) ((data[i] - key[(i + 1) % key.length]) & 0xFF);
            
            // XOR with key byte
            decrypted[i] = (byte) (temp ^ key[i % key.length]);
        }
        
        return decrypted;
    }
    
    /**
     * Extracts the data portion from encrypted file (removes header)
     */
    public byte[] extractDataFromEncryptedFile(byte[] encryptedFile) {
        if (encryptedFile.length <= HEADER_SIZE) {
            return new byte[0];
        }
        
        byte[] data = new byte[encryptedFile.length - HEADER_SIZE];
        System.arraycopy(encryptedFile, HEADER_SIZE, data, 0, data.length);
        return data;
    }
    
    /**
     * Gets the header size constant
     */
    public int getHeaderSize() {
        return HEADER_SIZE;
    }
}
