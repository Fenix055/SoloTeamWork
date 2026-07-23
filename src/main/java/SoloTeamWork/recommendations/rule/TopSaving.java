package SoloTeamWork.recommendations.rule;

import SoloTeamWork.recommendations.model.Product;
import SoloTeamWork.recommendations.repository.RecommendationRepository;

import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;


@Component
public class TopSaving implements Recommendation {

    private final RecommendationRepository repository;

    private final Product product = new Product(
            UUID.fromString("59efc529-2fff-41af-baff-90ccd7402925"),
            "Top Saving",
            "Откройте свою собственную «Копилку» с нашим банком!" +
                    " «Копилка» — это уникальный банковский инструмент," +
                    " который поможет вам легко и удобно накапливать деньги на важные цели." +
                    " Больше никаких забытых чеков и потерянных квитанций — всё под" +
                    " контролем!\n\nПреимущества «Копилки»:\n\nНакопление средств на конкретные цели." +
                    " Установите лимит и срок накопления, и банк будет автоматически переводить" +
                    " определенную сумму на ваш счет.\n\nПрозрачность и контроль." +
                    " Отслеживайте свои доходы и расходы, контролируйте процесс накопления" +
                    " и корректируйте стратегию при необходимости.\n\nБезопасность и надежность." +
                    " Ваши средства находятся под защитой банка, а доступ к ним возможен только через" +
                    " мобильное приложение или интернет-банкинг.\n\nНачните использовать «Копилку» уже" +
                    " сегодня и станьте ближе к своим финансовым целям!"
    );

    public TopSaving(RecommendationRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<Product> chek(UUID userId) {
        boolean debit = repository.hasProductType(userId, "DEBIT");
        if (!debit) {
            return Optional.empty();
        }

        double debitDeposits = repository.getTransactionSum(userId, "DEBIT", "DEPOSIT");
        double savingDeposits = repository.getTransactionSum(userId, "SAVING", "DEPOSIT");
        boolean chekDeposit = (debitDeposits >= 50000) || (savingDeposits >= 50000);
        if (!chekDeposit) {
            return Optional.empty();
        }

        double debitWithdrawals = repository.getTransactionSum(userId, "DEBIT", "WITHDRAW");
        boolean balance = debitDeposits > debitWithdrawals;
        if (!balance) {
            return Optional.empty();
        }

        return Optional.of(product);
    }

}
