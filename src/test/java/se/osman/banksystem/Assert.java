package se.osman.banksystem;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * A tiny assertion library so the tests can run without JUnit.
 */
public final class Assert {

    /** A test body that is allowed to throw checked exceptions. */
    @FunctionalInterface
    public interface TestBody {
        void run() throws Exception;
    }

    private static int passed;
    private static int failed;

    private Assert() {
    }

    public static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    public static void assertFalse(boolean condition, String message) {
        assertTrue(!condition, message);
    }

    public static void assertEquals(Object expected, Object actual) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError("expected <" + expected + "> but was <" + actual + ">");
        }
    }

    /** Compares money by value, so {@code 10} equals {@code 10.00}. */
    public static void assertMoney(String expected, BigDecimal actual) {
        if (actual == null || new BigDecimal(expected).compareTo(actual) != 0) {
            throw new AssertionError("expected <" + expected + "> but was <" + actual + ">");
        }
    }

    public static <T extends Throwable> T assertThrows(Class<T> expected, TestBody body) {
        try {
            body.run();
        } catch (Throwable t) {
            if (expected.isInstance(t)) {
                return expected.cast(t);
            }
            throw new AssertionError("expected " + expected.getSimpleName()
                    + " but got " + t.getClass().getSimpleName() + ": " + t.getMessage());
        }
        throw new AssertionError("expected " + expected.getSimpleName() + " to be thrown");
    }

    /** Runs a single named test and records the result. */
    public static void test(String name, TestBody body) {
        try {
            body.run();
            passed++;
            System.out.println("  PASS  " + name);
        } catch (Throwable t) {
            failed++;
            System.out.println("  FAIL  " + name + " -> " + t.getMessage());
        }
    }

    public static int passed() {
        return passed;
    }

    public static int failed() {
        return failed;
    }
}
