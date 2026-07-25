package SoloTeamWork.recommendations;

import SoloTeamWork.recommendations.controller.RecommendationController;
import SoloTeamWork.recommendations.model.RecommendationResponse;

import org.junit.jupiter.api.Test;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class RecomendationsApplicationTests {

    @Autowired
    private RecommendationController recommendationController;

	@Test
	void contextLoads() {
        assertNotNull(recommendationController, "Контроллер должен успешно создаться в контексте Spring");
	}

    @Test
    void integration_ShouldReturnInvest500_ForTargetUserFromTask() {
        UUID userId = UUID.fromString("cd515076-5d8a-44be-930e-8d4fcb79f42d");

        RecommendationResponse response = recommendationController.getRecommendations(userId);

        assertNotNull(response);
        assertEquals(userId, response.userId());

        boolean hasInvest500 = response.recommendations().stream()
                .anyMatch(p -> "Invest 500".equals(p.name()));

        assertTrue(hasInvest500, "Пользователь cd515076... должен получить рекомендацию Invest 500");
    }

    @Test
    void integration_ShouldReturnTopSaving_ForTargetUserFromTask() {
        UUID userId = UUID.fromString("d4a4d619-9a0c-4fc5-b0cb-76c49409546b");

        RecommendationResponse response = recommendationController.getRecommendations(userId);

        assertNotNull(response);

        boolean hasTopSaving = response.recommendations().stream()
                .anyMatch(p -> "Top Saving".equals(p.name()));

        assertTrue(hasTopSaving, "Пользователь d4a4d619... должен получить рекомендацию Top Saving");
    }

}
