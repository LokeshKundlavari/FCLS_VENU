package com.finexcore.fcls.usc.data.model;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import lombok.Data;

@Data
@XmlAccessorType(XmlAccessType.FIELD)
public class LiqConsolidationType {
	

	@JacksonXmlProperty(localName = "amountBalance")
    private double amountBalance;

    @JacksonXmlProperty(localName = "startDate")
    private String startDate;

    @JacksonXmlProperty(localName = "endDate")
    private String endDate;
    
    @JacksonXmlProperty(localName = "numberOfDays")
    private int numberOfDays;

    @JacksonXmlProperty(localName = "allInRate")
    private double allInRate;

    @JacksonXmlProperty(localName = "amountAccrued")
    private double amountAccrued;

	@JacksonXmlProperty(localName = "accrualDueDate")
    private String accrualDueDate;
	
	@JacksonXmlProperty(localName = "currentRate")
    private double currentRate;

	@JacksonXmlProperty(localName = "spreadRate")
    private String spreadRate;
    
//    @JacksonXmlProperty(localName = "currency")
//    private String currency;

}
