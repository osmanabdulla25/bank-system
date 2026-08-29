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
}
