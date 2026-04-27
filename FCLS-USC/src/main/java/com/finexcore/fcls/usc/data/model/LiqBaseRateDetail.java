package com.finexcore.fcls.usc.data.model;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import lombok.Data;
@Data
@XmlAccessorType(XmlAccessType.FIELD)
public class LiqBaseRateDetail {
	
	@JacksonXmlProperty(localName = "startDate")
	private String startDate;
	@JacksonXmlProperty(localName = "endDate")
	private String endDate;
	@JacksonXmlProperty(localName = "allInRate")
	private double allInRate;
	@JacksonXmlProperty(localName = "numberOfDays")
	private int numberOfDays;
	@JacksonXmlProperty(localName = "currency")
	private String currency;
	@JacksonXmlProperty(localName = "balance")
	private double balance;
	@JacksonXmlProperty(localName = "amount")
	private double amount;
}
