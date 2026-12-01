package kz.iitu.springlab.lab9.service;

/**
 * Checked exception, used to show that by default Spring does NOT roll back on it.
 */
public class TransferException extends Exception {

    public TransferException(String message) {
        super(message);
    }
}
