package com.finexcore.fcls.usc.data.model;
 
import java.util.List;
 
import lombok.Data;
@Data
public class LiqLoanDTO {
	String loanFclsRid;
	String loanRid;
	String fclsLoanReferenceNumber;
	String maturingFacilityLoanRids;
	List<String> consolidatedRids;
	List<String> maturingFacilityFclsRids;
	LiqLoanGeneralDTO loanGeneralDetails;
    List<LiqFacilityRepricingFrequenciesList> frequencies;
    List<LiqLenderShareLineItems> lenderLineItems;
	List<LiqRepaymentDTO> repaymentDetails;
	List<LiqAccrualCycleDTO> accrualCycleDetails;
	List<LiqLenderDTO> lenderDetails;
	LiqBaseRateDetails baseRateDetails;
	LiqConsolidateAccrualCycle consolidateAccrualCycle;
	LiqBorrowerDTO borrowerDetails;
	LiqLoanRates ratesDetails;
	LiqLoanCodes codesDetails;
	LiqAdditionalData additionalData;
	LiqLenderRepaymentConsolidationDTO lenderRepaymentConsolidation;
	List<LiqLenderShareDetailsDTO> lenderShareDetails;
}
 