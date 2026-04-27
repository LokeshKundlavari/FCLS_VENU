package com.finexcore.fcls.usc.data.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import lombok.Data;

@Data
@XmlRootElement(name = "Rates")
@XmlAccessorType(XmlAccessType.FIELD)
public class LiqLoanRates {
	 @XmlElement(name = "additionalSpreads")
	    private String additionalSpreads;

	    @XmlElement(name = "current")
	    private double current;

	    @XmlElement(name = "spread")
	    private double spread;
	    
	    @XmlElement(name = "rateBasisDescription")
	    private String rateBasisDescription;
	    
	    @XmlElement(name = "baseRateFloor")
	    private String baseRateFloor;
	    
	    @XmlElement(name = "legacyBaseRateFloor")
	    private String legacyBaseRateFloor;

	    @XmlElement(name = "baseRateFromPricing")
	    private String baseRateFromPricing;

	    @XmlElement(name = "spreadFromPricing")
	    private String spreadFromPricing;

	    @XmlElement(name = "allInRate")
	    private double allInRate;

	    @XmlElement(name = "allInRateCap")
	    private String allInRateCap;

	    @XmlElement(name = "allInRateFloor")
	    private String allInRateFloor;

	    @XmlElement(name = "baseRateIsFixed")
	    private boolean baseRateIsFixed;

	    @XmlElement(name = "racRateIsFixed")
	    private boolean racRateIsFixed;

	    @XmlElement(name = "floatSpreadStartDate")
	    private String floatSpreadStartDate;

	    @XmlElement(name = "penaltySpread")
	    private double penaltySpread;

	    @XmlElement(name = "penaltySpreadStatus")
	    private String penaltySpreadStatus;

	    @XmlElement(name = "penaltySpreadAllInRateCap")
	    private String penaltySpreadAllInRateCap;

	    @XmlElement(name = "penaltySpreadAllInRateFloor")
	    private String penaltySpreadAllInRateFloor;

	    @XmlElement(name = "interpolatedRateApplies")
	    private boolean interpolatedRateApplies;
	    
	    @XmlElement(name = "spreadAdjestment")
	    private double spreadAdjestment;
}
