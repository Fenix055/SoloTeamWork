package SoloTeamWork.recommendations.service;

import SoloTeamWork.recommendations.model.*;
import SoloTeamWork.recommendations.repository.DynamicRuleRepository;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class DynamicRuleService {

    private final DynamicRuleRepository repository;

    public DynamicRuleService(DynamicRuleRepository repository) {
        this.repository = repository;
    }

    public DynamicRuleDto createRule(DynamicRuleDto dto) {
        RuleEntity entity = new RuleEntity();
        entity.setProductName(dto.productName());
        entity.setProductId(dto.productId());
        entity.setProductText(dto.productText());

        List<RuleConditionEntity> conditions = dto.rule().stream().map(cDto -> {
            RuleConditionEntity cEntity = new RuleConditionEntity();
            cEntity.setQuery(cDto.query());
            cEntity.setArguments(cDto.arguments());
            cEntity.setNegate(cDto.negate());
            return cEntity;
        }).collect(Collectors.toList());

        entity.setConditions(conditions);
        RuleEntity saved = repository.save(entity);

        return mapToDto(saved);
    }

    public List<DynamicRuleDto> getAllRules() {
        return repository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public void deleteRule(UUID productId) {
        // ТЗ просит удалять по product_id. Найдем правило с таким product_id
        List<RuleEntity> rules = repository.findAll();
        for (RuleEntity rule : rules) {
            if (rule.getProductId().equals(productId)) {
                repository.deleteById(rule.getId());
                return;
            }
        }
    }

    private DynamicRuleDto mapToDto(RuleEntity entity) {
        List<RuleConditionDto> conditionDtos = entity.getConditions().stream()
                .map(c -> new RuleConditionDto(c.getQuery(), c.getArguments(), c.isNegate()))
                .collect(Collectors.toList());

        return new DynamicRuleDto(
                entity.getId(),
                entity.getProductName(),
                entity.getProductId(),
                entity.getProductText(),
                conditionDtos
        );
    }

}