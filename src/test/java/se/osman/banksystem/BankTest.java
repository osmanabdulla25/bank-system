package se.osman.banksystem;

import static se.osman.banksystem.Assert.assertEquals;
import static se.osman.banksystem.Assert.assertMoney;
import static se.osman.banksystem.Assert.assertThrows;
import static se.osman.banksystem.Assert.assertTrue;

import java.math.BigDecimal;

public class BankTest {

    private static Bank bankWithCustomer() {
        Bank bank = new Bank("Test Bank");
        bank.registerCustomer("Anna Svensson", "811228-9874");
        return bank;
    }

    static void registerCustomerValidatesPersonalNumber() {
        Bank bank = bankWithCustomer();
        assertEquals("Anna Svensson", bank.findCustomer("C0001").getName());
        assertThrows(IllegalArgumentException.class, () -> bank.registerCustomer("Bo", "811228-9875"));
        assertThrows(IllegalArgumentException.class, () -> bank.registerCustomer("Copy", "811228-9874"));
    }

    static void unknownAccountThrows() {
        Bank bank = bankWithCustomer();
        assertThrows(AccountNotFoundException.class, () -> bank.deposit("SE00000", BigDecimal.TEN));
    }

    static void transferMovesMoney() throws Exception {
        Bank bank = bankWithCustomer();
        Account from = bank.openCheckingAccount("C0001", BigDecimal.ZERO);
        Account to = bank.openSavingsAccount("C0001");
        bank.deposit(from.getNumber(), new BigDecimal("1000"));
        bank.transfer(from.getNumber(), IbanGenerator.format(to.getNumber()), new BigDecimal("400"));
        assertMoney("600", from.getBalance());
        assertMoney("400", to.getBalance());
        assertEquals(TransactionType.TRANSFER_IN, to.getTransactions().get(0).type());
    }

    static void failedTransferIsRolledBack() {
        Bank bank = bankWithCustomer();
        Account from = bank.openCheckingAccount("C0001", BigDecimal.ZERO);
        Account to = bank.openSavingsAccount("C0001");
        bank.deposit(from.getNumber(), new BigDecimal("1000"));
        bank.freezeAccount(to.getNumber());
        assertThrows(IllegalStateException.class,
                () -> bank.transfer(from.getNumber(), to.getNumber(), new BigDecimal("400")));
        assertMoney("1000", from.getBalance());
        assertEquals(1, from.getTransactions().size());
        assertMoney("0", to.getBalance());
    }

    static void closeAccountRequiresZeroBalance() throws Exception {
        Bank bank = bankWithCustomer();
        Account account = bank.openCheckingAccount("C0001", BigDecimal.ZERO);
        bank.deposit(account.getNumber(), BigDecimal.TEN);
        assertThrows(IllegalStateException.class, () -> bank.closeAccount(account.getNumber()));
        bank.withdraw(account.getNumber(), BigDecimal.TEN);
        bank.closeAccount(account.getNumber());
        assertTrue(bank.accountsFor("C0001").isEmpty(), "account should be gone");
    }

    static void monthlyInterestIsPaidToSavingsOnly() {
        Bank bank = bankWithCustomer();
        Account savings = bank.openSavingsAccount("C0001", new BigDecimal("0.12"));
        Account checking = bank.openCheckingAccount("C0001", BigDecimal.ZERO);
        bank.deposit(savings.getNumber(), new BigDecimal("1000"));
        bank.deposit(checking.getNumber(), new BigDecimal("1000"));
        assertMoney("10.00", bank.applyMonthlyInterest());
        assertMoney("1010.00", savings.getBalance());
        assertMoney("1000.00", checking.getBalance());
        String statement = new StatementPrinter().print(savings);
        assertTrue(statement.contains("INTEREST"), "statement should list the interest");
        assertTrue(statement.contains("1,010.00 SEK"), "statement should show closing balance");
    }

    static void run() {
        Assert.test("register customer", BankTest::registerCustomerValidatesPersonalNumber);
        Assert.test("unknown account", BankTest::unknownAccountThrows);
        Assert.test("transfer moves money", BankTest::transferMovesMoney);
        Assert.test("failed transfer is rolled back", BankTest::failedTransferIsRolledBack);
        Assert.test("close account", BankTest::closeAccountRequiresZeroBalance);
        Assert.test("monthly interest and statement", BankTest::monthlyInterestIsPaidToSavingsOnly);
    }
}
