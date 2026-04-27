package com.finexcore.fcls.usc.data.model;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import lombok.Data;

@Data
@XmlAccessorType(XmlAccessType.FIELD)	
public class LiqBaseRateItems {
	
	@JacksonXmlProperty(localName = "days")
	private int days;
	
	@JacksonXmlProperty(localName = "date")
	private String date;
	
	
	@JacksonXmlProperty(localName = "rate")
	private String rate;
	
	@JacksonXmlProperty(localName = "compoundfactor")
	private String compoundfactor;
	
	@JacksonXmlProperty(localName = "compoundrate")
	private String compoundrate;
	
	@JacksonXmlProperty(localName = "rateused")
	private String rateused;
}
