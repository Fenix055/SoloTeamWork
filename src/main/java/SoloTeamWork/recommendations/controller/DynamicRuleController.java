package SoloTeamWork.recommendations.controller;

import SoloTeamWork.recommendations.model.DynamicRuleDto;
import SoloTeamWork.recommendations.model.DynamicRuleListResponse;
import SoloTeamWork.recommendations.service.DynamicRuleService;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/rule")
public class DynamicRuleController {

    private final DynamicRuleService dynamicRuleService;

    public DynamicRuleController(DynamicRuleService dynamicRuleService) {
        this.dynamicRuleService = dynamicRuleService;
    }

    @PostMapping
    public DynamicRuleDto createRule(@RequestBody DynamicRuleDto dto) {
        return dynamicRuleService.createRule(dto);
    }

    @GetMapping
    public DynamicRuleListResponse getAllRules() {
        return new DynamicRuleListResponse(dynamicRuleService.getAllRules());
    }

    @DeleteMapping("/{productId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteRule(@PathVariable UUID productId) {
        dynamicRuleService.deleteRule(productId);
    }

}
