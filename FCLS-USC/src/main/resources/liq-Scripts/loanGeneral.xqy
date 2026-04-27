declare function loanDetails(){
	<liqInfo>
		<LoanGeneralDTO>
	  {for $data in LIQ.BO.GetBOByRID("Loan",$param1)
	  return
	  	 <loanStatus>{$data/objectStateCode}</loanStatus>
		 <currentBusinessDate>{$data/currentBusinessDate}</currentBusinessDate>
		 <repricingDate>{$data/repricingDate}</repricingDate>
		 <dealRid>{$data/dealId}</dealRid>
		 <dealAlias>{$data/getDeal/alias}</dealAlias>
		 <dealName>{$data/getDeal/dealName}</dealName>
		 <dealTrackingNumber>{$data/getDeal/getTrackingNumber}</dealTrackingNumber>
		 
		<facilityRid>{$data/facilityId}</facilityRid>
		<facilityName>{$data/getFacility/facilityName}</facilityName>
		<facilityControlNumber>{$data/getFacility/controlNumber}</facilityControlNumber>
	 	<facilityType>{$data/getFacility/facilityType}</facilityType>
	   	<borrowerRid>{$data/borrowerId}</borrowerRid>
		<borrowerShortName>{$data/getBorrower/shortname}</borrowerShortName>
		<borrowerFullName>{$data/getBorrower/fullname}</borrowerFullName>
	
	    <originalAmount>{PSG.XQ.UTIL.DecimalFormatting($data/currency, $data/currentAmountDisplay)}</originalAmount>
	    <currentAmountDisplay>{PSG.XQ.UTIL.DecimalFormatting($data/currency, $data/originalAmount)}</currentAmountDisplay>
	    <hostBankGrossAmount>{PSG.XQ.UTIL.DecimalFormatting($data/currency, $data/hostBankGrossAmount)}</hostBankGrossAmount>
	    <hostBankNetAmount>{PSG.XQ.UTIL.DecimalFormatting($data/currency, $data/hostBankNetAmount)}</hostBankNetAmount>
	    <currency>{$data/currency}</currency>
	    <scheduleBalanceAmount>{PSG.XQ.UTIL.DecimalFormatting($data/currency, $data/scheduleBalanceAmount)}</scheduleBalanceAmount>
	    <accrueOnScheduleBalanceIndicator>{$data/accrueOnScheduleBalanceIndicator}</accrueOnScheduleBalanceIndicator>
	    <globalYtdChargeOffLegalAmount>{PSG.XQ.UTIL.DecimalFormatting($data/currency, $data/globalYtdChargeOffLegalAmount)}</globalYtdChargeOffLegalAmount>
	    <hostBankNetAllAmount>{PSG.XQ.UTIL.DecimalFormatting($data/currency, $data/hostBankNetAllAmount)}</hostBankNetAllAmount>
	    <maturityDate>{$data/maturityDate}</maturityDate>
		<actualDueDate>{$data/getActualDueDate}</actualDueDate>
		<accrualEndDate>{$data/getAccrualBehavior/endDate}</accrualEndDate>
		<adjustedDueDate>{$data/adjustedDueDate}</adjustedDueDate>
	    <repricingFrequency>{$data/repricingFrequency}</repricingFrequency>
	    <sublimitName>{$data/sublimitName}</sublimitName>
	    <riskTypeDescription>{$data/riskTypeDescription}</riskTypeDescription>
	    <effectiveDate>{$data/effectiveDate}</effectiveDate>
	    <borrowerLabel>{$data/borrowerLabel}</borrowerLabel>
	    <alias>{$data/alias}</alias>
	    {for $o in $data/getBorrower/getRemittanceInstructions return
	    	    <accountType>
	     <remittanceMethod>{$o/remittanceMethod}</remittanceMethod>
	    	    </accountType>
	    
	    }
	    <pricingOption>{$data/pricingOption}</pricingOption>
			
			{for $pricingOption in /InterestPricingOption[LIQ.XQS.EQUAL(@option, $data/pricingOption)] return		
				<pricingoptiondesc>{$pricingOption/ipo/optionDescription}</pricingoptiondesc>
		    }
		<processingAreaDescription>{$data/processingAreaDescription}</processingAreaDescription>
	    <performingStatusDescription>{$data/performingStatusDescription}</performingStatusDescription>
	    <reserveAssetCostRepricingDate>{$data/reserveAssetCostRepricingDate}</reserveAssetCostRepricingDate>
	    <racRepricingFrequencyDescription>{$data/racRepricingFrequencyDescription}</racRepricingFrequencyDescription>
	    <accrualPeriod>{$data/accrualPeriod}</accrualPeriod>
	    <pastDueDisplayText>{$data/pastDueDisplayText}</pastDueDisplayText>
	    <pastDueGraceDays>{$data/pastDueGraceDays}</pastDueGraceDays>
	    <contractID>{$data/contractID}</contractID>
	    <noteDate>{$data/noteDate}</noteDate>
	    <propertyName>{$data/propertyName}</propertyName>
	    <unpaidDisplayText>{$data/unpaidDisplayText}</unpaidDisplayText>
	    <borrowerServicingGroupName>{$data/getDeal/getBorrower/servicingGroup/name}</borrowerServicingGroupName>
	    <repricingAnniversaryDateApplies>{$data/repricingAnniversaryDateApplies}</repricingAnniversaryDateApplies>
	    <repricingAnniversaryDate>{$data/repricingAnniversaryDate}</repricingAnniversaryDate>
	    <repricingAnniversaryDateEOMRule>{$data/repricingAnniversaryDateEOMRule}</repricingAnniversaryDateEOMRule>
	    <interestDueUponRepricing>{$data/interestDueUponRepricing}</interestDueUponRepricing>
	    <syncPrincipalAndRepricingDueDates>{$data/syncPrincipalAndRepricingDueDates}</syncPrincipalAndRepricingDueDates>
	    <interestScheduleForRepricingDates>{$data/interestScheduleForRepricingDates}</interestScheduleForRepricingDates>
	    <additionalSpreadsTotal>{$data/additionalSpreadsTotal}</additionalSpreadsTotal>
	    <penaltySpreadDescription>{$data/penaltySpreadDescription}</penaltySpreadDescription>
	    <compoundInterestIndicator>{$data/compoundInterestIndicator}</compoundInterestIndicator>
	    <allInRateCapHistoryOverriddenDescription>{$data/allInRateCapHistoryOverriddenDescription}</allInRateCapHistoryOverriddenDescription>
	    <allInRateFloorHistoryOverriddenDescription>{$data/allInRateFloorHistoryOverriddenDescription}</allInRateFloorHistoryOverriddenDescription>
	    <penaltySpread>{$data/penaltySpread}</penaltySpread>
	    <borrowerRateFloating>{$data/isBorrowerRateFloating}</borrowerRateFloating>
	    <matchFunded>{$data/isMatchFunded}</matchFunded>
	    <hasRepricingDate>{$data/hasRepricingDate}</hasRepricingDate>
	    <benchmarkAdjApplies>{$data/benchmarkAdjApplies}</benchmarkAdjApplies>
	    <alternateReferenceRatesCalcMethod>{$data/alternateReferenceRatesCalcMethod}</alternateReferenceRatesCalcMethod>
	    <lookbackDays>{$data/lookbackDays}</lookbackDays>
	    <lockoutDays>{$data/lockoutDays}</lockoutDays>
	    <observationPeriodShiftApplies>{$data/isOPSApplies}</observationPeriodShiftApplies>
	    <paymentLagDays>{$data/paymentLagDays}</paymentLagDays>
	    <ccrRoundingPrecision>{$data/ccrRoundingPrecision}</ccrRoundingPrecision>
	    {for $o in $data/spreadMatrixList return <spreadMatrixList>{$o}</spreadMatrixList>}
	    <spreadMatrixTotalRateDisplay>{$data/spreadMatrixTotalRateDisplay}</spreadMatrixTotalRateDisplay>
	    {for $o in $data/spreadAdjMatrixList return <spreadAdjMatrixList>{$o}</spreadAdjMatrixList>}
	    <spreadAdjMatrixTotalRateDisplay>{$data/spreadAdjMatrixTotalRateDisplay}</spreadAdjMatrixTotalRateDisplay>
	    
	 }
	</LoanGeneralDTO>
	</liqInfo>
	};
