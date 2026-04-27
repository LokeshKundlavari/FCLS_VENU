package com.finexcore.fcls.usc.data.model;

import java.util.List;

import com.finexcore.fcls.usc.data.entity.RuleCondition;
import com.finexcore.fcls.usc.data.entity.RuleDefinition;

import lombok.Data;

@Data
public class RuleEngineInquireDTO {

	private RuleDefinition ruleDefinition;
	private List<RuleCondition> ruleConditions;

}
