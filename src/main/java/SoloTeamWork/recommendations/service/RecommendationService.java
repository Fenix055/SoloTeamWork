package SoloTeamWork.recommendations.service;

import SoloTeamWork.recommendations.model.Product;
import SoloTeamWork.recommendations.model.RecommendationResponse;
import SoloTeamWork.recommendations.rule.Recommendation;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class RecommendationService {

    private final List<Recommendation> recommendations;

    public RecommendationService(List<Recommendation> recommendations) {
        this.recommendations = recommendations;
    }

    public RecommendationResponse getRecommendationsForUser(UUID userId) {
        List<Product> products = recommendations.stream()
                .map(rule -> rule.chek(userId))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(Collectors.toList());

        return new RecommendationResponse(userId, products);
    }

}
