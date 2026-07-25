package SoloTeamWork.recommendations.controller;

import SoloTeamWork.recommendations.model.DynamicRuleDto;
import SoloTeamWork.recommendations.model.RuleConditionDto;
import SoloTeamWork.recommendations.service.DynamicRuleService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.mockito.Mockito;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.lang.reflect.RecordComponent;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

class DynamicRuleControllerTest {

    private DynamicRuleService service;
    private DynamicRuleController controller;

    @BeforeEach
    void setUp() {
        service = Mockito.mock(DynamicRuleService.class);
        controller = new DynamicRuleController(service);
    }

    @Test
    void shouldCallServiceWhenCreatingRule() {
        UUID productId = UUID.randomUUID();
        RuleConditionDto condition = new RuleConditionDto("USER_OF", List.of("CREDIT"), true);
        DynamicRuleDto dto = new DynamicRuleDto(null, "Простой кредит", productId, "Текст", List.of(condition));

        controller.createRule(dto);

        verify(service, times(1)).createRule(dto);
    }

    @Test
    void shouldCheckSnakeCaseContractOnDynamicRuleDto() {
        RecordComponent[] components = DynamicRuleDto.class.getRecordComponents();

        for (RecordComponent comp : components) {
            JsonProperty annotation = comp.getAnnotation(JsonProperty.class);
            if (annotation == null && comp.getAccessor() != null) {
                annotation = comp.getAccessor().getAnnotation(JsonProperty.class);
            }

            assertNotNull(annotation, "Каждое поле в DynamicRuleDto должно иметь аннотацию @JsonProperty");

            if ("productName".equals(comp.getName())) {
                assertEquals("product_name", annotation.value());
            }
            if ("productId".equals(comp.getName())) {
                assertEquals("product_id", annotation.value());
            }
            if ("productText".equals(comp.getName())) {
                assertEquals("product_text", annotation.value());
            }
        }
    }

}
