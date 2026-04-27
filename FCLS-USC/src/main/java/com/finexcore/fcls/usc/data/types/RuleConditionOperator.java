package com.finexcore.fcls.usc.data.types;

public enum RuleConditionOperator
{
	SP("Single Item"),AA("ALL AND"), AO("ALL OR"), AOR("And OR"), AND("AND"), OR("OR");

	private final String description;

	RuleConditionOperator(String description)
	{
		this.description = description;
	}

	public String getDescription()
	{
		return description;
	}
}
