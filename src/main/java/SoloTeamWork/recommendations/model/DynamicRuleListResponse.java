package SoloTeamWork.recommendations.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record DynamicRuleListResponse(
        @JsonProperty("data") List<DynamicRuleDto> data
) {}
