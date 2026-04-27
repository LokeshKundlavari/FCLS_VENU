declare function BaseRateDetails(){
<liqInfo>
<baseRateDetails>

  {for $data in LIQ.BO.GetBOByRID("Loan",$param1)
  
  return
     	{for $cycle in $data/getAccrualBehavior/allCycles return

{for $item1 in $cycle/getAccrualCycle[LIQ.XQS.EQUAL(@adjustedDueDate, $data/repricingDate)] return
		{for $o2 in $item1/lineItems
		 		return 
<baseRateDetail>
<startDate>{$o2/startDate}</startDate>
<endDate>{$o2/endDate}</endDate>
<currency>{$o2/getCurrency}</currency>
<amount>{PSG.XQ.UTIL.DecimalFormatting($data/currency,$o2/amountAccrued)}</amount>
<balance>{PSG.XQ.UTIL.DecimalFormatting($data/currency,$o2/getAmountBalance)}</balance>
<numberOfDays>{$o2/numberOfDays}</numberOfDays>
<allInRate>{$o2/getAllInRate}</allInRate>
</baseRateDetail>
     		}
{PSG.XQ.UTIL.BASERATELINEITEMSACCRUALCYCLE($item1/id)}
 }
}
	

}
</baseRateDetails>

</liqInfo>
};
