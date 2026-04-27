package com.finexcore.fcls.usc.data.types;

public enum RulesCompare
{
	SV("Specific Value"),CF("Child Field");
	private final String description;

	RulesCompare(String description)
	{
		this.description = description;
	}

	public String getDescription()
	{
		return description;
	}
}
