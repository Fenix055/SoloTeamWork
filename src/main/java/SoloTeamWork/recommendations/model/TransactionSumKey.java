package SoloTeamWork.recommendations.model;

import java.util.UUID;

public record TransactionSumKey(
        UUID userId,
        String productType,
        String transactionType
) {}
