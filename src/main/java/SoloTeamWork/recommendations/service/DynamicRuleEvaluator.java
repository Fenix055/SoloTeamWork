package SoloTeamWork.recommendations.service;

import SoloTeamWork.recommendations.model.RuleConditionEntity;
import SoloTeamWork.recommendations.repository.RecommendationRepository;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

/**
 * Движок-вычислитель предикатов динамических правил.
 * Выполняет разбор JSON/Entity условий, сопоставляет строковые типы запросов
 * с методами репозитория и производит финальные математические и логические операции.
 */

@Component
public class DynamicRuleEvaluator {

    private final RecommendationRepository repository;

    public DynamicRuleEvaluator(RecommendationRepository repository) {
        this.repository = repository;
    }

    /**
     * Вычисляет логический результат (true/false) для одного динамического условия.
     *
     * @param userId уникальный идентификатор анализируемого пользователя
     * @param condition сущность {@link RuleConditionEntity}, содержащая тип запроса, аргументы и флаг negate
     * @return истинность выполнения данного критерия с учетом инверсии
     * @throws IllegalArgumentException если передан неизвестный тип query или неподдерживаемый оператор
     */

    public boolean evaluateCondition(UUID userId, RuleConditionEntity condition) {
        boolean result = false;
        String queryType = condition.getQuery();
        List<String> args = condition.getArguments();

        switch (queryType) {
            case "USER_OF":
                result = repository.hasProductType(userId, args.get(0));
                break;

            case "ACTIVE_USER_OF":
                result = repository.getTransactionCount(userId, args.get(0)) >= 5;
                break;

            case "TRANSACTION_SUM_COMPARE":
                double sum = repository.getTransactionSum(userId, args.get(0), args.get(1));
                String operator = args.get(2);
                double constant = Double.parseDouble(args.get(3));
                result = compareValues(sum, operator, constant);
                break;

            case "TRANSACTION_SUM_COMPARE_DEPOSIT_WITHDRAW":
                double deposits = repository.getTransactionSum(userId, args.get(0), "DEPOSIT");
                double withdrawals = repository.getTransactionSum(userId, args.get(0), "WITHDRAW");
                String op = args.get(1);
                result = compareValues(deposits, op, withdrawals);
                break;

            default:
                throw new IllegalArgumentException("Неизвестный тип запроса: " + queryType);
        }

        return condition.isNegate() ? !result : result;
    }

    private boolean compareValues(double val1, String operator, double val2) {
        return switch (operator) {
            case ">" -> val1 > val2;
            case "<" -> val1 < val2;
            case "=" -> val1 == val2;
            case ">=" -> val1 >= val2;
            case "<=" -> val1 <= val2;
            default -> throw new IllegalArgumentException("Неподдерживаемый оператор сравнения: " + operator);
        };
    }

}
