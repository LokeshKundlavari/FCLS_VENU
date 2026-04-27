package com.finexcore.fcls.usc.data.model;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class RuleEngineOutputDTO {

	private String ruleDefinitionRid;
	private String outputType;
	private String outputRid;
	private boolean ruleSatisfied;
	private Object actualData;
	private String carryForward;

}
