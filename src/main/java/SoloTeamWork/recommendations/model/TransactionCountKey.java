package SoloTeamWork.recommendations.model;

import java.util.UUID;

public record TransactionCountKey(
        UUID userId,
        String productType
) {}
