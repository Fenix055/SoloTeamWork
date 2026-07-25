package SoloTeamWork.recommendations.repository;

import SoloTeamWork.recommendations.model.TransactionCountKey;
import SoloTeamWork.recommendations.model.TransactionSumKey;

import org.springframework.jdbc.core.JdbcTemplate;

import org.springframework.stereotype.Repository;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Repository
public class RecommendationRepository {

    private final JdbcTemplate jdbcTemplate;

    private final Cache<TransactionCountKey, Boolean> hasProductCache;
    private final Cache<TransactionCountKey, Integer> countCache;
    private final Cache<TransactionSumKey, Double> sumCache;

    public RecommendationRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;

        this.hasProductCache = Caffeine.newBuilder()
                .expireAfterWrite(10, TimeUnit.MINUTES)
                .maximumSize(10_000)
                .build();

        this.countCache = Caffeine.newBuilder()
                .expireAfterWrite(10, TimeUnit.MINUTES)
                .maximumSize(10_000)
                .build();

        this.sumCache = Caffeine.newBuilder()
                .expireAfterWrite(10, TimeUnit.MINUTES)
                .maximumSize(10_000)
                .build();
    }

    public boolean hasProductType(UUID userId, String productType) {
        TransactionCountKey key = new TransactionCountKey(userId, productType);

        return hasProductCache.get(key, k -> {
            String sql = """
                SELECT COUNT(*) FROM transactions t 
                JOIN products p ON t.product_id = p.id 
                WHERE t.user_id = ? AND p.type = ?
            """;
            Integer count = jdbcTemplate.queryForObject(sql, Integer.class, userId.toString(), productType);
            return count != null && count > 0;
        });
    }

    public double getTransactionSum(UUID userId, String productType, String transactionType) {
        TransactionSumKey key = new TransactionSumKey(userId, productType, transactionType);

        return sumCache.get(key, k -> {
            String sql = """
                SELECT COALESCE(SUM(t.amount), 0) FROM transactions t 
                JOIN products p ON t.product_id = p.id 
                WHERE t.user_id = ? AND p.type = ? AND t.type = ?
            """;
            Double sum = jdbcTemplate.queryForObject(sql, Double.class, userId.toString(), productType, transactionType);
            return sum != null ? sum : 0.0;
        });
    }

    public int getTransactionCount(UUID userId, String productType) {
        TransactionCountKey key = new TransactionCountKey(userId, productType);

        return countCache.get(key, k -> {
            String sql = """
                SELECT COUNT(*) FROM transactions t 
                JOIN products p ON t.product_id = p.id 
                WHERE t.user_id = ? AND p.type = ?
            """;
            Integer count = jdbcTemplate.queryForObject(sql, Integer.class, userId.toString(), productType);
            return count != null ? count : 0;
        });
    }

}
