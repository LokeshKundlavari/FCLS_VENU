declare function lenderConsolidation(){

<liqInfo>
   <LenderRepaymentConsolidation>{for $parentLoan in LIQ.BO.GetBOByRID("Loan",$param1)
  return
       <repricingDate>{$parentLoan/repricingDate}</repricingDate>
		{for $loan in $parentLoan/getFacility/getOutstandings/getLoans
	 	return

       <LoanLenderRepayment>
           <loanRid>{$loan/id}</loanRid>
           <subPricingOption>{$loan/pricingOption}</subPricingOption>
           <loanCurrency>{$loan/currency}</loanCurrency>
            {for $lender in $loan/getShares/affectedServicingGroupShares
			return

           <LenderShareDetails>
               <lenderRid>{$lender/getLenderId}</lenderRid>
               <lenderSharePercent>{$lender/percentOfGlobal}</lenderSharePercent>
               <lenderLocation>{$lender/lenderLocationDescription}</lenderLocation>
               <lenderFullName>{$lender/getLender/fullname}</lenderFullName>
           </LenderShareDetails>
            }
		    {for $o1 in $loan/getSchedule/allScheduleItems return

           <LoanRepayment>
               <unpaidPrincipal>{PSG.XQ.UTIL.DecimalFormatting($loan/currency,$o1/unpaidPrincipalAmount/amount)}</unpaidPrincipal>
               <effectiveDate>{$o1/effectiveDate}</effectiveDate>
               <remainingBalance>{PSG.XQ.UTIL.DecimalFormatting($loan/currency,$o1/remainingPrincipalBalance)}</remainingBalance>
           </LoanRepayment>
			 }
 
{for $accrualItem in $loan/localAccrualBehavior/allCycles
	 	return
	{for $lender in $accrualItem/getShares/getSharesList
	    return
           <LenderInterestDetails>
               <lenderRid>{$lender/getLenderId}</lenderRid>
               <intrestAmount>{PSG.XQ.UTIL.DecimalFormatting($loan/currency,$lender/amountProjectedAccrual)}</intrestAmount>
                <lenderLocation>{$lender/lenderLocationDescription}</lenderLocation>
				<accrualDueDate>{$accrualItem/adjustedDueDate}</accrualDueDate>
           </LenderInterestDetails>
		  }
	}

       </LoanLenderRepayment>
	}
}

   </LenderRepaymentConsolidation>
</liqInfo>
};