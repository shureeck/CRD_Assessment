package org.example.models;

import java.util.List;

public record RebalanceResponse(String account, List<SecurityRebalanced> securities) {
}
