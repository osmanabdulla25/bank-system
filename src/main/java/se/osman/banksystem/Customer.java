package se.osman.banksystem;

import java.util.Objects;

/**
 * A bank customer identified by a bank-internal id and a Swedish personal number.
 */
public final class Customer {

    private final String id;
    private final String name;
    private final String personalNumber;

    public Customer(String id, String name, String personalNumber) {
        this.id = requireText(id, "id");
        this.name = requireText(name, "name");
        this.personalNumber = requireText(personalNumber, "personalNumber");
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getPersonalNumber() {
        return personalNumber;
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return value.trim();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Customer other)) {
            return false;
        }
        return id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return name + " (" + id + ")";
    }
}
