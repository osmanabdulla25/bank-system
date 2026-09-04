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
}
