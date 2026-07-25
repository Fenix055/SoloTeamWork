package SoloTeamWork.recommendations.repository;

import SoloTeamWork.recommendations.model.RuleEntity;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;


@Repository
public interface DynamicRuleRepository extends JpaRepository<RuleEntity, UUID> {

}
