declare function accrualCycleDetails(){
<liqInfo>
  <LoanAccrualCycle>
  {for $data in LIQ.BO.GetBOByRID("Loan",$param1)
  return
	{for $o1 in $data/localAccrualBehavior/allCycles return
		<AccrualInfo> 			
			<cycleNumber>{$o1/cycleNumber}</cycleNumber>
 			<startDate>{$o1/startDate}</startDate>
			<endDate>{$o1/getAccrualCycle/endDate}</endDate>
			<dueDate>{$o1/dueDate}</dueDate>
			<cycleDue>{$o1/cycleDue/amount}</cycleDue>
			<accruedToDate>{$o1/accruedSoFar}</accruedToDate>
			<paidToDate>{$o1/paidSoFar}</paidToDate>
			<adjustment>{$o1/adjustment}</adjustment>
			<manualAccrualAdjustment>{$o1/manualAccrualAdjustment}</manualAccrualAdjustment>
			<amountPriorCycleAdjustment>{$o1/amountPriorCycleAdjustment}</amountPriorCycleAdjustment>
			<billedAmount>{PSG.XQ.UTIL.DecimalFormatting($data/currency,$o1/cycleBilledAmount/amount)}</billedAmount>
			<projectedEocAccrual>{PSG.XQ.UTIL.DecimalFormatting($data/currency,$o1/totalProjectedAccruedAmount/amount)}</projectedEocAccrual>
			<projectedEocDue>{PSG.XQ.UTIL.DecimalFormatting($data/currency,$o1/projectedCycleDue/amount)}</projectedEocDue>
			{for $o2 in $o1/lineItems 
		 		return 
		 		<AccrualLineItem>
				<AccrualLineItems>
  				<amountBalance>{PSG.XQ.UTIL.DecimalFormatting($data/currency,$o2/amountBalance)}</amountBalance>
					<startDate>{$o2/startDate}</startDate>
					<endDate>{$o2/endDate}</endDate>
					<amountAccrued>{PSG.XQ.UTIL.DecimalFormatting($data/currency, $o2/amountAccrued)}</amountAccrued>
					<numberOfDays>{$o2/numberOfDays}</numberOfDays>
					<allInRate>{$o2/accrualRate}</allInRate>
				</AccrualLineItems>
				</AccrualLineItem>
				
     		}
		</AccrualInfo>	
     }
 }
  </LoanAccrualCycle>
</liqInfo>
};