package se.osman.banksystem;

import static se.osman.banksystem.Assert.assertMoney;

import java.math.BigDecimal;

public class InterestCalculatorTest {

    static void monthlyInterestIsTwelfthOfAnnualRate() {
        assertMoney("25.00", InterestCalculator.monthlyInterest(new BigDecimal("10000"), new BigDecimal("0.03")));
        assertMoney("0.00", InterestCalculator.monthlyInterest(new BigDecimal("-100"), new BigDecimal("0.03")));
    }
}
