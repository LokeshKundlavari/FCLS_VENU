package com.finexcore.fcls.usc.data.types;

public enum RuleOutputType
{
	WFL("Work Flow"),
	WFLS("Work Flow Steps"),

	CHG("Charges"),

	PST("Posting"),

	DOC("Document");
	
	private String description;

	RuleOutputType(String description)
	{
		this.description = description;
	}

	public String getDescription()
	{
		return description;
	}
}
