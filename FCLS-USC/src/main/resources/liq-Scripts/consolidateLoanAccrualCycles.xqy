declare function consolidateLoanAccrualCycles(){
<liqInfo>
<LoanAccrualCycle>
  {for $parentLoan in LIQ.BO.GetBOByRID("Loan",$param1)
  return
		
		{for $loan in $parentLoan/getFacility/getOutstandings/getLoans
	 	return
		<loan>
			<loanRid>{$loan/id}</loanRid>
			<effectiveDate>{$loan/effectiveDate}</effectiveDate>
			<repricingDate>{$loan/repricingDate}</repricingDate>
			<pricingOptions>{$loan/pricingOption}</pricingOptions>
 			<currency>{$loan/currency}</currency>
 			<currentAmountDisplay>{PSG.XQ.UTIL.DecimalFormatting($loan/currency,$loan/currentAmountDisplay)}</currentAmountDisplay>
 			{for $rate in $loan/getRates return
			<currentRate>{$rate/baseRate}</currentRate>
			<spreadRate>{$rate/spread}</spreadRate>
			<spreadAdjestment>{$rate/benchmarkDisplay}</spreadAdjestment>
			}
			<alias>{$loan/alias}</alias>
			
			{for $accrualDetails in $loan/localAccrualBehavior/allCycles
	 		return
					{for $lineItem in $accrualDetails/lineItems
	 				return
			<ConsolidationType>
					<amountBalance>{PSG.XQ.UTIL.DecimalFormatting($loan/currency,$lineItem/amountBalance)}</amountBalance>
					<startDate>{$lineItem/startDate}</startDate>
					<currentRate>{$lineItem/rate}</currentRate>
					<spreadRate>{$lineItem/spread}</spreadRate>
					<endDate>{$lineItem/endDate}</endDate>
					<numberOfDays>{$lineItem/numberOfDays}</numberOfDays>
					<allInRate>{$lineItem/allInRate}</allInRate>
					<amountAccrued>{PSG.XQ.UTIL.DecimalFormatting($loan/currency,$lineItem/amountAccrued)}</amountAccrued>
					<accrualDueDate>{$accrualDetails/adjustedDueDate}</accrualDueDate>
			</ConsolidationType>
		}
		}	
	  </loan>	
	}
}
	</LoanAccrualCycle>
</liqInfo>
};