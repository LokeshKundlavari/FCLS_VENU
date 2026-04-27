package com.finexcore.fcls.usc.data.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import lombok.Data;

@Data
@XmlRootElement(name = "codes")
@XmlAccessorType(XmlAccessType.FIELD)
public class LiqLoanCodes {
	    @XmlElement(name = "sicCode")
	    private String sicCode;

	    @XmlElement(name = "glMappingCLassCode")
	    private String glMappingCLassCode;

	    @XmlElement(name = "treasuryReportingAreaCode")
	    private String treasuryReportingAreaCode;

	    @XmlElement(name = "primaryCollateralTypeDisplay")
	    private String primaryCollateralTypeDisplay;

	    @XmlElement(name = "purpose")
	    private String purpose;

	    @XmlElement(name = "foreignWithholdingCode")
	    private String foreignWithholdingCode;

	    @XmlElement(name = "taxExemptCategoryCode")
	    private String taxExemptCategoryCode;

	    @XmlElement(name = "lateChargeRuleId")
	    private String lateChargeRuleId;

	    @XmlElement(name = "overageRule")
	    private String overageRule;

	    @XmlElement(name = "pledgeCode")
	    private String pledgeCode;

	    @XmlElement(name = "unscheduledPrincipalPaymentApplicationMethod")
	    private String unscheduledPrincipalPaymentApplicationMethod;

	    @XmlElement(name = "consolidationType")
	    private String consolidationType;

	    @XmlElement(name = "troubedDebtRestructuringType")
	    private String troubedDebtRestructuringType;
}
