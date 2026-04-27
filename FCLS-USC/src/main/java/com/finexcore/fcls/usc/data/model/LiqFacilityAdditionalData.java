package com.finexcore.fcls.usc.data.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import lombok.Data;

@Data
@XmlRootElement(name = "facilityAdditionalData")
@XmlAccessorType(XmlAccessType.FIELD)
public class LiqFacilityAdditionalData {

	 @XmlElement(name = "legacyFacilityReferenceNumber")
	    private String legacyFacilityReferenceNumber;

	    @XmlElement(name = "legacyFacilityLineCode")
	    private String legacyFacilityLineCode;

	    @XmlElement(name = "overdraftAccountNumber")
	    private String overdraftAccountNumber;

	    @XmlElement(name = "programId")
	    private String programId;

	    @XmlElement(name = "migratedYN")
	    private String migratedYN;

	    @XmlElement(name = "commercialCreditCardAccountNumber")
	    private String commercialCreditCardAccountNumber;

	    @XmlElement(name = "provisionRate")
	    private String provisionRate;

	    @XmlElement(name = "adviseIndicator")
	    private String adviseIndicator;

	    @XmlElement(name = "description")
	    private String description;

	    @XmlElement(name = "originalFacilityExpiryDate")
	    private String originalFacilityExpiryDate;

	    @XmlElement(name = "islamicOverdraftAccountNumber")
	    private String islamicOverdraftAccountNumber;

	    @XmlElement(name = "daylightProduct")
	    private String daylightProduct;

	    @XmlElement(name = "facilityExtensionNumberOfDays")
	    private String facilityExtensionNumberOfDays;

	    @XmlElement(name = "originalFacilityAvailabilityEndDate")
	    private String originalFacilityAvailabilityEndDate;

	    @XmlElement(name = "facilityType")
	    private String facilityType;
	    
	    @XmlElement(name = "agreementDetails")
	    private String agreementDetails;

	    @XmlElement(name = "clauseInterest")
	    private String clauseInterest;

	    @XmlElement(name = "clauseRepayment")
	    private String clauseRepayment;
}