package se.osman.banksystem;

/**
 * Runs every test suite and exits with status 1 if anything failed.
 */
public class TestRunner {

    public static void main(String[] args) {
        suite("PersonalNumberValidatorTest", PersonalNumberValidatorTest::run);
        suite("AccountTest", AccountTest::run);
        suite("InterestCalculatorTest", InterestCalculatorTest::run);
        suite("IbanGeneratorTest", IbanGeneratorTest::run);
        suite("BankTest", BankTest::run);
        suite("PinAuthenticatorTest", PinAuthenticatorTest::run);

        System.out.printf("%n%d passed, %d failed%n", Assert.passed(), Assert.failed());
        if (Assert.failed() > 0) {
            System.exit(1);
        }
    }

    private static void suite(String name, Runnable tests) {
        System.out.println(name);
        tests.run();
    }
}
