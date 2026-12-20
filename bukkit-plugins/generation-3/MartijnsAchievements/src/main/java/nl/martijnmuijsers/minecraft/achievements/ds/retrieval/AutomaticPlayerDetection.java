package nl.martijnmuijsers.minecraft.achievements.ds.retrieval;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import nl.martijnmuijsers.util.io.yaml.YAMLNode;

@FieldDefaults(level = AccessLevel.PUBLIC, makeFinal = true)
@RequiredArgsConstructor
public class AutomaticPlayerDetection {
	
	YAMLNode relevantPlayerConditionYAMLNode;
	boolean isSometimesWithoutRelevantPlayer, isSometimesWithMultipleRelevantPlayers, alwaysCheckAllPlayers;
	
}
