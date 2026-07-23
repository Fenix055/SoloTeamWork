package SoloTeamWork.recommendations.rule;

import SoloTeamWork.recommendations.model.Product;
import SoloTeamWork.recommendations.repository.RecommendationRepository;

import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class SimpleCredit implements Recommendation {

    private final RecommendationRepository repository;

    private final Product product = new Product(
            UUID.fromString("ab138afb-f3ba-4a93-b74f-0fcee86d447f"),
            "Простой кредит",
            "Откройте мир выгодных кредитов с нами!\n\nИщете" +
                    " способ быстро и без лишних хлопот получить нужную сумму?" +
                    " Тогда наш выгодный кредит — именно то, что вам нужно! Мы предлагаем" +
                    " низкие процентные ставки, гибкие условия и индивидуальный подход к каждому" +
                    " клиенту.\n\nПочему выбирают нас:\n\nБыстрое рассмотрение заявки. Мы ценим ваше" +
                    " время, поэтому процесс рассмотрения заявки занимает всего несколько часов.\n\nУдобное" +
                    " оформление. Подать заявку на кредит можно онлайн на нашем сайте или в мобильном" +
                    " приложении.\n\nШирокий выбор кредитных продуктов. Мы предлагаем кредиты на различные" +
                    " цели: покупку недвижимости, автомобиля, образование, лечение и многое другое.\n\nНе" +
                    " упустите возможность воспользоваться выгодными условиями кредитования от нашей компании!"
    );

    public SimpleCredit(RecommendationRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<Product> chek(UUID userId) {
        boolean сredit = repository.hasProductType(userId, "CREDIT");
        if (сredit) {
            return Optional.empty();
        }

        double debitDeposits = repository.getTransactionSum(userId, "DEBIT", "DEPOSIT");
        double debitWithdrawals = repository.getTransactionSum(userId, "DEBIT", "WITHDRAW");
        if (debitDeposits <= debitWithdrawals) {
            return Optional.empty();
        }

        if (debitWithdrawals <= 100000) {
            return Optional.empty();
        }

        return Optional.of(product);
    }
}