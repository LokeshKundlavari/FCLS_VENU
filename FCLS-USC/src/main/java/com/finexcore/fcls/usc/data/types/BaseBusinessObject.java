package com.finexcore.fcls.usc.data.types;

import java.util.Objects;

import com.github.underscore.U;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

public abstract class BaseBusinessObject
{
	public String getJson()
	{
		BaseBusinessObject instance = getClassInstance();
		if (Objects.nonNull(instance))
		{
			Gson gson = new GsonBuilder().setPrettyPrinting().serializeNulls().create();
			return gson.toJson(instance);
		}
		return "";
	}
	
	public String getXml()
	{
		String xmlString = U.jsonToXml(getJson());
		return xmlString;
	}

	protected abstract BaseBusinessObject getClassInstance();

	protected abstract String getBusObjectCode();

}
