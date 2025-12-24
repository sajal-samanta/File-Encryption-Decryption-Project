package com.fileencryption.exception;

/**
 * Custom exception thrown when an invalid password is provided during decryption
 */
public class InvalidPasswordException extends Exception {
    public InvalidPasswordException() {
        super("Invalid password! Cannot decrypt file.");
    }
    
    public InvalidPasswordException(String message) {
        super(message);
    }
}
