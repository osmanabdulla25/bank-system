package se.osman.banksystem;

import static se.osman.banksystem.Assert.assertEquals;
import static se.osman.banksystem.Assert.assertMoney;
import static se.osman.banksystem.Assert.assertThrows;
import static se.osman.banksystem.Assert.assertTrue;

import java.math.BigDecimal;

public class AccountTest {

    private static final Customer ANNA = new Customer("C0001", "Anna Svensson", "811228-9874");

    static void depositIncreasesBalanceAndRecordsTransaction() {
        Account account = new SavingsAccount("SE01", ANNA, new BigDecimal("0.02"));
        account.deposit(new BigDecimal("250.50"));
        assertMoney("250.50", account.getBalance());
        assertEquals(1, account.getTransactions().size());
        assertEquals(TransactionType.DEPOSIT, account.getTransactions().get(0).type());
    }

    static void rejectsNonPositiveAmounts() {
        Account account = new CheckingAccount("SE02", ANNA, BigDecimal.ZERO);
        assertThrows(IllegalArgumentException.class, () -> account.deposit(BigDecimal.ZERO));
        assertThrows(IllegalArgumentException.class, () -> account.withdraw(new BigDecimal("-5")));
    }

    static void savingsCannotBeOverdrawn() {
        Account account = new SavingsAccount("SE03", ANNA, new BigDecimal("0.02"));
        account.deposit(new BigDecimal("100"));
        InsufficientFundsException e = assertThrows(InsufficientFundsException.class,
                () -> account.withdraw(new BigDecimal("100.01")));
        assertMoney("100.00", e.getAvailable());
        assertMoney("100.00", account.getBalance());
    }

    static void checkingAllowsOverdraftUpToLimit() throws Exception {
        CheckingAccount account = new CheckingAccount("SE04", ANNA, new BigDecimal("500"));
        account.deposit(new BigDecimal("100"));
        account.withdraw(new BigDecimal("600"));
        assertMoney("-500.00", account.getBalance());
        assertTrue(account.isOverdrawn(), "account should be overdrawn");
        assertThrows(InsufficientFundsException.class, () -> account.withdraw(new BigDecimal("0.01")));
    }

    static void savingsLimitsWithdrawalsPerMonth() throws Exception {
        Account account = new SavingsAccount("SE05", ANNA, new BigDecimal("0.02"), 2);
        account.deposit(new BigDecimal("1000"));
        account.withdraw(new BigDecimal("10"));
        account.withdraw(new BigDecimal("10"));
        assertThrows(IllegalStateException.class, () -> account.withdraw(new BigDecimal("10")));
        assertMoney("980.00", account.getBalance());
    }

    static void run() {
        Assert.test("deposit increases balance", AccountTest::depositIncreasesBalanceAndRecordsTransaction);
        Assert.test("rejects non-positive amounts", AccountTest::rejectsNonPositiveAmounts);
        Assert.test("savings cannot be overdrawn", AccountTest::savingsCannotBeOverdrawn);
        Assert.test("checking overdraft limit", AccountTest::checkingAllowsOverdraftUpToLimit);
        Assert.test("savings withdrawal limit", AccountTest::savingsLimitsWithdrawalsPerMonth);
    }
}
