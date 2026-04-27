package com.finexcore.fcls.usc.data.model;

import java.util.List;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;

import lombok.Data;

@Data
public class LiqLoanGeneralDTO {
	
	@JacksonXmlProperty(localName = "loanStatus")
    private String loanStatus;

    @JacksonXmlProperty(localName = "alternateReferenceRatesCalcMethod")
    private String alternateReferenceRatesCalcMethod;

    @JacksonXmlProperty(localName = "lookbackDays")
    private int lookbackDays;

    @JacksonXmlProperty(localName = "lockoutDays")
    private int lockoutDays;

    @JacksonXmlProperty(localName = "observationPeriodShiftApplies")
    private boolean observationPeriodShiftApplies;

    @JacksonXmlProperty(localName = "paymentLagDays")
    private int paymentLagDays;

    @JacksonXmlProperty(localName = "ccrRoundingPrecision")
    private double ccrRoundingPrecision;

    @JacksonXmlProperty(localName = "dealRid")
    private String dealRid;

    @JacksonXmlProperty(localName = "dealAlias")
    private String dealAlias;

    @JacksonXmlProperty(localName = "dealName")
    private String dealName;

    @JacksonXmlProperty(localName = "dealTrackingNumber")
    private String dealTrackingNumber;

    @JacksonXmlProperty(localName = "facilityRid")
    private String facilityRid;

    @JacksonXmlProperty(localName = "facilityName")
    private String facilityName;

    @JacksonXmlProperty(localName = "facilityType")
    private String facilityType;

    @JacksonXmlProperty(localName = "facilityControlNumber")
    private String facilityControlNumber;

    @JacksonXmlProperty(localName = "borrowerRid")
    private String borrowerRid;

    @JacksonXmlProperty(localName = "borrowerShortName")
    private String borrowerShortName;

    @JacksonXmlProperty(localName = "borrowerFullName")
    private String borrowerFullName;

    @JacksonXmlProperty(localName = "originalAmount")
    private double originalAmount;

    @JacksonXmlProperty(localName = "currentAmountDisplay")
    private double currentAmountDisplay;

    @JacksonXmlProperty(localName = "hostBankGrossAmount")
    private double hostBankGrossAmount;

    @JacksonXmlProperty(localName = "hostBankNetAmount")
    private double hostBankNetAmount;

    @JacksonXmlProperty(localName = "currency")
    private String currency;

    @JacksonXmlProperty(localName = "scheduleBalanceAmount")
    private double scheduleBalanceAmount;

    @JacksonXmlProperty(localName = "accrueOnScheduleBalanceIndicator")
    private boolean accrueOnScheduleBalanceIndicator;

    @JacksonXmlProperty(localName = "globalYtdChargeOffLegalAmount")
    private double globalYtdChargeOffLegalAmount;

    @JacksonXmlProperty(localName = "hostBankNetAllAmount")
    private double hostBankNetAllAmount;

    @JacksonXmlProperty(localName = "maturityDate")
    private String maturityDate;

    @JacksonXmlProperty(localName = "actualDueDate")
    private String actualDueDate;
    
    @JacksonXmlProperty(localName = "accrualEndDate")
    private String accrualEndDate;
    
    @JacksonXmlProperty(localName = "adjustedDueDate")
    private String adjustedDueDate;

    @JacksonXmlProperty(localName = "repricingFrequency")
    private String repricingFrequency;

    @JacksonXmlProperty(localName = "sublimitName")
    private String sublimitName;

    @JacksonXmlProperty(localName = "riskTypeDescription")
    private String riskTypeDescription;

    @JacksonXmlProperty(localName = "effectiveDate")
    private String effectiveDate;

    @JacksonXmlProperty(localName = "currentBusinessDate")
    private String currentBusinessDate;

    @JacksonXmlProperty(localName = "repricingDate")
    private String repricingDate;

    @JacksonXmlProperty(localName = "borrowerLabel")
    private String borrowerLabel;

    @JacksonXmlProperty(localName = "alias")
    private String alias;

    @JacksonXmlProperty(localName = "pricingOption")
    private String pricingOption;

    @JacksonXmlProperty(localName = "pricingoptiondesc")
    private String pricingoptiondesc;

    @JacksonXmlProperty(localName = "processingAreaDescription")
    private String processingAreaDescription;

    @JacksonXmlProperty(localName = "performingStatusDescription")
    private String performingStatusDescription;

    @JacksonXmlProperty(localName = "reserveAssetCostRepricingDate")
    private String reserveAssetCostRepricingDate;

    @JacksonXmlProperty(localName = "racRepricingFrequencyDescription")
    private String racRepricingFrequencyDescription;

    @JacksonXmlProperty(localName = "accrualPeriod")
    private String accrualPeriod;

    @JacksonXmlProperty(localName = "pastDueDisplayText")
    private String pastDueDisplayText;

    @JacksonXmlProperty(localName = "pastDueGraceDays")
    private int pastDueGraceDays;

    @JacksonXmlProperty(localName = "contractID")
    private String contractID;

    @JacksonXmlProperty(localName = "noteDate")
    private String noteDate;

    @JacksonXmlProperty(localName = "propertyName")
    private String propertyName;

    @JacksonXmlProperty(localName = "unpaidDisplayText")
    private String unpaidDisplayText;

    @JacksonXmlProperty(localName = "borrowerServicingGroupName")
    private String borrowerServicingGroupName;

    @JacksonXmlProperty(localName = "repricingAnniversaryDateApplies")
    private boolean repricingAnniversaryDateApplies;

    @JacksonXmlProperty(localName = "repricingAnniversaryDate")
    private String repricingAnniversaryDate;

    @JacksonXmlProperty(localName = "repricingAnniversaryDateEOMRule")
    private String repricingAnniversaryDateEOMRule;

    @JacksonXmlProperty(localName = "interestDueUponRepricing")
    private boolean interestDueUponRepricing;

    @JacksonXmlProperty(localName = "syncPrincipalAndRepricingDueDates")
    private boolean syncPrincipalAndRepricingDueDates;

    @JacksonXmlProperty(localName = "interestScheduleForRepricingDates")
    private boolean interestScheduleForRepricingDates;

    @JacksonXmlProperty(localName = "additionalSpreadsTotal")
    private double additionalSpreadsTotal;

    @JacksonXmlProperty(localName = "penaltySpreadDescription")
    private String penaltySpreadDescription;

    @JacksonXmlProperty(localName = "compoundInterestIndicator")
    private boolean compoundInterestIndicator;

    @JacksonXmlProperty(localName = "allInRateCapHistoryOverriddenDescription")
    private String allInRateCapHistoryOverriddenDescription;

    @JacksonXmlProperty(localName = "allInRateFloorHistoryOverriddenDescription")
    private String allInRateFloorHistoryOverriddenDescription;

    @JacksonXmlProperty(localName = "penaltySpread")
    private double penaltySpread;

    @JacksonXmlProperty(localName = "borrowerRateFloating")
    private boolean borrowerRateFloating;

    @JacksonXmlProperty(localName = "matchFunded")
    private boolean matchFunded;

    @JacksonXmlProperty(localName = "hasRepricingDate")
    private boolean hasRepricingDate;

    @JacksonXmlProperty(localName = "benchmarkAdjApplies")
    private boolean benchmarkAdjApplies;

    @JacksonXmlProperty(localName = "spreadMatrixTotalRateDisplay")
    private double spreadMatrixTotalRateDisplay;

    @JacksonXmlProperty(localName = "spreadAdjMatrixTotalRateDisplay")
    private double spreadAdjMatrixTotalRateDisplay;

    @JacksonXmlProperty(localName = "remittanceMethod")
    private String remittanceMethod;

    @JacksonXmlElementWrapper(useWrapping = false)
    @JacksonXmlProperty(localName = "accountType")
    private List<AccountType> accountType;

    @JacksonXmlProperty(localName = "arrPricingOptionDesc")
    private String arrPricingOptionDesc;

    private List<String> allPricingOptions;
    
    private Boolean fabAccountAvailable;
    
    private int rateBasisDays;
}

