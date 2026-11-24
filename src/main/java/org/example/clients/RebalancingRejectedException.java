package org.example.clients;

import org.example.adapters.RebalanceRequestFields;

/**
 * The system under test refused the input. {@code field} names the offending input field.
 */
public class RebalancingRejectedException extends RuntimeException {

    public static final String GREATER_ZERO_MSG = "must be greater than zero";
    public static final String PRESENT_NOT_NEGATIVE_MSG = "must be present and not negative";
    public static final String DUPLICATE_SECURITY_MSG = "duplicate security ";
    public static final String NOT_BLANK_MSG =  "must not be blank";
    public static final String AT_LEAST_ONE_MSG = "must contain at least one security";

    private static final long serialVersionUID = 1L;

    private final String field;

    public RebalancingRejectedException(RebalanceRequestFields field, String message) {
        super(field + ": " + message);
        this.field = field.getField();
    }

    public String field() {
        return field;
    }
}
