package SoloTeamWork.recommendations.rule;

import SoloTeamWork.recommendations.model.Product;
import SoloTeamWork.recommendations.repository.RecommendationRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.mockito.Mockito;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

class RecommendationTest {

    private RecommendationRepository repository;
    private Invest500 invest500Rule;
    private TopSaving topSavingRule;
    private SimpleCredit simpleCreditRule;
    private final UUID userId = UUID.randomUUID();

    @BeforeEach
    void setUp() {
        repository = Mockito.mock(RecommendationRepository.class);
        invest500Rule = new Invest500(repository);
        topSavingRule = new TopSaving(repository);
        simpleCreditRule = new SimpleCredit(repository);
    }


    @Test
    void invest500_ShouldReturnProduct_WhenDepositsStrictlyGreaterThan1000() {
        when(repository.hasProductType(userId, "DEBIT")).thenReturn(true);
        when(repository.hasProductType(userId, "INVEST")).thenReturn(false);
        when(repository.getTransactionSum(userId, "SAVING", "DEPOSIT")).thenReturn(1000.01);

        Optional<Product> result = invest500Rule.chek(userId);

        assertTrue(result.isPresent());
        assertEquals("Invest 500", result.get().name());
    }

    @Test
    void invest500_ShouldReturnEmpty_WhenDepositsExactly1000() {
        when(repository.hasProductType(userId, "DEBIT")).thenReturn(true);
        when(repository.hasProductType(userId, "INVEST")).thenReturn(false);
        when(repository.getTransactionSum(userId, "SAVING", "DEPOSIT")).thenReturn(1000.0);

        Optional<Product> result = invest500Rule.chek(userId);

        assertTrue(result.isEmpty());
    }

    @Test
    void topSaving_ShouldReturnProduct_WhenDebitDepositsExactly50000() {
        when(repository.hasProductType(userId, "DEBIT")).thenReturn(true);
        when(repository.getTransactionSum(userId, "DEBIT", "DEPOSIT")).thenReturn(50000.0);
        when(repository.getTransactionSum(userId, "SAVING", "DEPOSIT")).thenReturn(0.0);
        when(repository.getTransactionSum(userId, "DEBIT", "WITHDRAW")).thenReturn(40000.0);

        Optional<Product> result = topSavingRule.chek(userId);

        assertTrue(result.isPresent());
        assertEquals("Top Saving", result.get().name());
    }

    @Test
    void topSaving_ShouldReturnEmpty_WhenNoDebitProduct() {
        when(repository.hasProductType(userId, "DEBIT")).thenReturn(false);

        Optional<Product> result = topSavingRule.chek(userId);

        assertTrue(result.isEmpty());
    }

    @Test
    void simpleCredit_ShouldReturnProduct_WhenWithdrawalsStrictlyGreaterThan100000() {
        when(repository.hasProductType(userId, "CREDIT")).thenReturn(false);
        when(repository.getTransactionSum(userId, "DEBIT", "DEPOSIT")).thenReturn(105000.0);
        when(repository.getTransactionSum(userId, "DEBIT", "WITHDRAW")).thenReturn(100000.01);

        Optional<Product> result = simpleCreditRule.chek(userId);

        assertTrue(result.isPresent());
        assertEquals("Простой кредит", result.get().name());
    }

    @Test
    void simpleCredit_ShouldReturnEmpty_WhenWithdrawalsExactly100000() {
        when(repository.hasProductType(userId, "CREDIT")).thenReturn(false);
        when(repository.getTransactionSum(userId, "DEBIT", "DEPOSIT")).thenReturn(105000.0);
        when(repository.getTransactionSum(userId, "DEBIT", "WITHDRAW")).thenReturn(100000.0);

        Optional<Product> result = simpleCreditRule.chek(userId);

        assertTrue(result.isEmpty());
    }

}
