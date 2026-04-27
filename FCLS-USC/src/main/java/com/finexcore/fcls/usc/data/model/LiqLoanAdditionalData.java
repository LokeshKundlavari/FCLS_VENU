package com.finexcore.fcls.usc.data.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import lombok.Data;

@Data
@XmlRootElement(name = "loanAdditionalData")
@XmlAccessorType(XmlAccessType.FIELD)
public class LiqLoanAdditionalData {
	
   	   @XmlElement(name = "riReference")
	    private String riReference;

	    @XmlElement(name = "bookingDate")
	    private String bookingDate;

	    @XmlElement(name = "loanOriginalMaturityDate")
	    private String loanOriginalMaturityDate;

	    @XmlElement(name = "baseExchangeRate")
	    private double baseExchangeRate;

	    @XmlElement(name = "loanMxStartDate")
	    private String loanMxStartDate;

	    @XmlElement(name = "legacyLoanReferenceNumber")
	    private String legacyLoanReferenceNumber;

	    @XmlElement(name = "departmentSequence")
	    private String departmentSequence;

	    @XmlElement(name = "penaltyOnPrincipal")
	    private double penaltyOnPrincipal;

	    @XmlElement(name = "loanCurrentStatus")
	    private String loanCurrentStatus;

	    @XmlElement(name = "sourceSystemMasterReference")
	    private String sourceSystemMasterReference;

	    @XmlElement(name = "loanDelinquencyStartDate")
	    private String loanDelinquencyStartDate;

	    @XmlElement(name = "commodityType")
	    private String commodityType;

	    @XmlElement(name = "sourceSystemId")
	    private String sourceSystemId;

	    @XmlElement(name = "loanDelinquencyAging")
	    private double loanDelinquencyAging;

	    @XmlElement(name = "filed26TTransactionType")
	    private String filed26TTransactionType;

	    @XmlElement(name = "sourceSystemEventReference")
	    private String sourceSystemEventReference;

	    @XmlElement(name = "penaltyOnInterest")
	    private double penaltyOnInterest;

	    @XmlElement(name = "advancePayment")
	    private double advancePayment;

	    @XmlElement(name = "loanInterestDueAmount")
	    private double loanInterestDueAmount;

	    @XmlElement(name = "loanOriginalStartDate")
	    private String loanOriginalStartDate;

	    @XmlElement(name = "liquidationMode")
	    private String liquidationMode;

	    @XmlElement(name = "field77BPurposeType")
	    private String field77BPurposeType;

	    @XmlElement(name = "agreementDate")
	    private String agreementDate;

	    @XmlElement(name = "gibPortionOfBrokerFee")
	    private String gibPortionOfBrokerFee;

	    @XmlElement(name = "description")
	    private String description;

	    @XmlElement(name = "provisionRate")
	    private double provisionRate;
}