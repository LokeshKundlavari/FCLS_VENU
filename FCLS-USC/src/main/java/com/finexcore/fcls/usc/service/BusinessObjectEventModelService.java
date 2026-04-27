package com.finexcore.fcls.usc.service;

public interface BusinessObjectEventModelService
{
	public String getEventJson(String  objectTypeCode, String EventCode, String eventId);
	
	public String getEventXml(String  objectTypeCode, String EventCode, String eventId);
}
