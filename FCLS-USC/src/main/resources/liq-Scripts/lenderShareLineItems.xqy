declare function lenderShareLineItems(){
<liqInfo>
<lenderShares>
  {for $data in LIQ.BO.GetBOByRID("Loan",$param1)
  return
	
	{for $o1 in $data/localAccrualBehavior/getCurrentCycle return

		{for $o2 in $o1/getShares/affectedServicingGroupShares
		 	return 
	<lenderLineItems>
			{for $o3 in $o2/lineItems
		 		return 
			<lineItems>
					<numberOfDays>{$o3/numberOfDays}</numberOfDays>
			</lineItems>
}
</lenderLineItems>
		}		
     }
 }
 </lenderShares>
</liqInfo>
};
