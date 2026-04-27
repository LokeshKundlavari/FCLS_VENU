package com.finexcore.fcls.usc.data;

public enum DateRelativeTo
{
	CBD("Current Processing Date"), SPD("Spot Date") , CF("Child Field") , SV("Specific Value");

	private final String description;

	DateRelativeTo(String description)
	{
		this.description = description;
	}

	public String getDescription()
	{
		return description;
	}
}
