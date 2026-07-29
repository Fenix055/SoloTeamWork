package SoloTeamWork.recommendations.service;

import SoloTeamWork.recommendations.model.Product;
import SoloTeamWork.recommendations.model.RecommendationResponse;
import SoloTeamWork.recommendations.rule.Recommendation;
import SoloTeamWork.recommendations.model.RuleEntity;
import SoloTeamWork.recommendations.repository.DynamicRuleRepository;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.ArrayList;

/**
 * Отвечает за координацию процесса проверки: опрашивает встроенные жестко закодированные
 * правила, а также динамические правила, загруженные из PostgreSQL.
 */

@Service
public class RecommendationService {

    private final List<Recommendation> staticRules;
    private final DynamicRuleRepository dynamicRuleRepository;
    private final DynamicRuleEvaluator evaluator;

    public RecommendationService(List<Recommendation> staticRules, DynamicRuleRepository dynamicRuleRepository, DynamicRuleEvaluator evaluator) {
        this.staticRules = staticRules;
        this.dynamicRuleRepository = dynamicRuleRepository;
        this.evaluator = evaluator;
    }

    public RecommendationResponse getRecommendationsForUser(UUID userId) {
        List<Product> finalRecommendations = new ArrayList<>();

        List<Product> matchedStatic = staticRules.stream()
                .map(rule -> rule.chek(userId))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(Collectors.toList());
        finalRecommendations.addAll(matchedStatic);

        List<RuleEntity> dynamicRules = dynamicRuleRepository.findAll();

        for (RuleEntity rule : dynamicRules) {
            boolean allConditionsMatch = true;

            for (var condition : rule.getConditions()) {
                if (!evaluator.evaluateCondition(userId, condition)) {
                    allConditionsMatch = false; // Если хоть одно условие выдало false — правило провалено
                    break;
                }
            }

            if (allConditionsMatch && !rule.getConditions().isEmpty()) {
                Product dynamicProduct = new Product(
                        rule.getProductId(),
                        rule.getProductName(),
                        rule.getProductText()
                );
                finalRecommendations.addAll(List.of(dynamicProduct));
            }
        }

        return new RecommendationResponse(userId, finalRecommendations);
    }

}
