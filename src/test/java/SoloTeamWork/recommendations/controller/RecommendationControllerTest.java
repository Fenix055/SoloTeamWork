package SoloTeamWork.recommendations.controller;

import SoloTeamWork.recommendations.model.Product;
import SoloTeamWork.recommendations.model.RecommendationResponse;
import SoloTeamWork.recommendations.service.RecommendationService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.annotation.JsonProperty;

import org.mockito.Mockito;

import java.util.List;
import java.util.UUID;
import java.lang.reflect.RecordComponent;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;


class RecommendationControllerTest {

    private RecommendationService service;
    private RecommendationController controller;

    @BeforeEach
    void setUp() {
        service = Mockito.mock(RecommendationService.class);
        controller = new RecommendationController(service);
    }

    @Test
    void shouldReturnCorrectRecommendationsFromService() {
        UUID userId = UUID.randomUUID();
        Product mockProduct = new Product(UUID.randomUUID(), "Кредит", "Описание");
        RecommendationResponse expectedResponse = new RecommendationResponse(userId, List.of(mockProduct));

        when(service.getRecommendationsForUser(userId)).thenReturn(expectedResponse);

        RecommendationResponse actualResponse = controller.getRecommendations(userId);

        assertNotNull(actualResponse);
        assertEquals(userId, actualResponse.userId());
        assertEquals(1, actualResponse.recommendations().size());
        assertEquals("Кредит", actualResponse.recommendations().get(0).name());
    }

    @Test
    void shouldHaveJsonPropertyAnnotationWithSnakeCaseOnUserId() throws Exception {
        RecordComponent[] components = RecommendationResponse.class.getRecordComponents();
        JsonProperty annotation = null;

        for (RecordComponent comp : components) {
            if ("userId".equals(comp.getName())) {
                annotation = comp.getAnnotation(JsonProperty.class);
                if (annotation == null && comp.getAccessor() != null) {
                    annotation = comp.getAccessor().getAnnotation(JsonProperty.class);
                }
                break;
            }
        }

        assertNotNull(annotation, "Поле userId или его геттер должно быть помечено аннотацией @JsonProperty");
        assertEquals("user_id", annotation.value(), "Аннотация @JsonProperty должна иметь значение user_id");
    }

}
