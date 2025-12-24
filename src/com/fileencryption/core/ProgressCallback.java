package com.fileencryption.core;

/**
 * Interface for progress updates during encryption/decryption
 */
public interface ProgressCallback {
    void onProgressUpdate(int progress);
    void onStatusUpdate(String message);
    void onComplete(boolean success, String message);
}
