declare function Frequency(){
<liqInfo>

  {for $data in LIQ.BO.GetBOByRID("Loan",$param1)
  return
		<facilityRepricingFrequency>
		{for $o1 in $data/getDeal/interestPricingOptions[LIQ.XQS.EQUAL(@option, $data/interestPricingOption/option)]
	 	return
		{for $o2 in $o1/repricingFrequencySelections
	 		return
		<frequencies>
				<frequency>{$o2/frequencyCode}</frequency>
		</frequencies>
		}
		}
</facilityRepricingFrequency>


 }
</liqInfo>
};
