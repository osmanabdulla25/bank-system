package se.osman.banksystem;

import static se.osman.banksystem.Assert.assertMoney;

import java.math.BigDecimal;

public class InterestCalculatorTest {

    static void monthlyInterestIsTwelfthOfAnnualRate() {
        assertMoney("25.00", InterestCalculator.monthlyInterest(new BigDecimal("10000"), new BigDecimal("0.03")));
        assertMoney("0.00", InterestCalculator.monthlyInterest(new BigDecimal("-100"), new BigDecimal("0.03")));
    }

    static void compoundsMonthly() {
        // 10 000 at 6 % for 12 months: 10000 * 1.005^12 = 10616.78
        assertMoney("10616.78", InterestCalculator.compound(new BigDecimal("10000"), new BigDecimal("0.06"), 12));
        assertMoney("500.00", InterestCalculator.compound(new BigDecimal("500"), new BigDecimal("0.06"), 0));
    }

    static void run() {
        Assert.test("monthly interest", InterestCalculatorTest::monthlyInterestIsTwelfthOfAnnualRate);
        Assert.test("monthly compounding", InterestCalculatorTest::compoundsMonthly);
    }
}
