package se.osman.banksystem;

/**
 * Thrown when an account number does not match any open account.
 */
public class AccountNotFoundException extends RuntimeException {

    public AccountNotFoundException(String accountNumber) {
        super("No open account with number " + accountNumber);
    }
}
