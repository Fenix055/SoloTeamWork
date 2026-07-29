package SoloTeamWork.recommendations.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record RuleConditionDto(
        @JsonProperty("query") String query,
        @JsonProperty("arguments") List<String> arguments,
        @JsonProperty("negate") boolean negate
) {}
