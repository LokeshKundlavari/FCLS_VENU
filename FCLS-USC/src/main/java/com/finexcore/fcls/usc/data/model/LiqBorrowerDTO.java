package com.finexcore.fcls.usc.data.model;

import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;

import lombok.Data;

@Data
public class LiqBorrowerDTO {
	
	

	 	@JacksonXmlProperty(localName = "borrowerRid")
	    private String borrowerRid;

	    @JacksonXmlProperty(localName = "borrowerShortName")
	    private String borrowerShortName;
	    

	    @JacksonXmlProperty(localName = "borrowerFullName")
	    private String borrowerFullName;
	    
	    @JacksonXmlProperty(localName = "zipCode")
	    private String zipCode;
	    
	    @JacksonXmlProperty(localName = "borrowerLocation")
	    private String borrowerLocation;
	    
	    @JacksonXmlProperty(localName = "borrowerAddressLine1")
	    private String borrowerAddressLine1;
	    
	    @JacksonXmlProperty(localName = "borrowerAddressLine2")
	    private String borrowerAddressLine2;
	    
	    @JacksonXmlProperty(localName = "borrowerAddressLine3")
	    private String borrowerAddressLine3;
	    
	    @JacksonXmlProperty(localName = "borrowerAddressLine4")
	    private String borrowerAddressLine4;
	    
	    @JacksonXmlProperty(localName = "borrowerAddressLine5")
	    private String borrowerAddressLine5;
	    
	    @JacksonXmlProperty(localName = "borrowerAddressLine6")
	    private String borrowerAddressLine6;
	    
	    @JacksonXmlProperty(localName = "city")
	    private String city;
	    
	    @JacksonXmlProperty(localName = "province")
	    private String province;
	    
	    @JacksonXmlProperty(localName = "stateCode")
	    private String stateCode;
	    
	    @JacksonXmlProperty(localName = "country")
	    private String country;

//	    @JacksonXmlProperty(localName = "borrowerLegalAddress")
//	    private String borrowerLegalAddress;
	    
	    @JacksonXmlElementWrapper(useWrapping = false)
	    @JacksonXmlProperty(localName = "contact")
	    private List<LiqPartyContacts> contacts;
	    
	    @JacksonXmlProperty(localName = "remittanceInstructions")
	    private LiqRemittanceInstructions remittanceInstructions;
	    
//	    @JacksonXmlProperty(localName = "remittanceInstructions")
	    private List<Map<String, String>> preAdiviceRemittanceInstructions;
	    
	    

}