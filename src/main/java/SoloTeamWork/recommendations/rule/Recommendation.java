package SoloTeamWork.recommendations.rule;

import SoloTeamWork.recommendations.model.Product;

import java.util.Optional;
import java.util.UUID;

public interface Recommendation {
    Optional<Product> chek(UUID userId);

}
