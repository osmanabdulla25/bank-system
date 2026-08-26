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
}
