package com.finexcore.fcls.usc.data.model;
 
import java.util.List;
 
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
 
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import lombok.Data;
 
@Data
@XmlAccessorType(XmlAccessType.FIELD)
public class LiqListOfConsolidatedLoans {
 
	@JacksonXmlProperty(localName = "loanRid")
	private String loanRid;
 
	@JacksonXmlProperty(localName = "effectiveDate")
	private String effectiveDate;
 
	@JacksonXmlProperty(localName = "repricingDate")
	private String repricingDate;
	
	@JacksonXmlProperty(localName = "pricingOptions")
    private String pricingOptions;
	
	@JacksonXmlProperty(localName = "currentAmountDisplay")
    private double currentAmountDisplay;

	@JacksonXmlProperty(localName = "alias")
	private String alias;
	
	@JacksonXmlProperty(localName = "currency")
	private String currency;
	
	@JacksonXmlProperty(localName = "currentRate")
	private double currentRate;

	@JacksonXmlProperty(localName = "spreadRate")
	private double spreadRate;
	
	@JacksonXmlProperty(localName = "spreadAdjestment")
	private double spreadAdjestment;
 
	@JacksonXmlElementWrapper(useWrapping = false)
	@JacksonXmlProperty(localName = "ConsolidationType")
	private List<LiqConsolidationType> consolidationTypes;
}