package org.example.test_models;

import org.example.models.SecurityInput;

public record SecurityCase(SecurityInput input, ExpectedTrade expected) {
}
