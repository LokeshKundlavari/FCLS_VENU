declare function lenderDetails(){
	<liqInfo>
		<Rates>
  		{for $data in LIQ.BO.GetBOByRID("Loan",$param1)
  			return
			<additionalSpreads>{$data/additionalSpreads}</additionalSpreads>
			{for $rate in $data/getRates return
				<current>{$rate/baseRate}</current>
				<spread>{$rate/spread}</spread>
				<rateBasisDescription>{$rate/rateBasisDescription}</rateBasisDescription>
				<baseRateFloor>{$rate/getBaseRateFloor}</baseRateFloor>
				<legacyBaseRateFloor>{$rate/getLegacyBaseRateFloor}</legacyBaseRateFloor>
			    <baseRateFromPricing>{$rate/baseRateFromPricing}</baseRateFromPricing>
				<spreadFromPricing>{$rate/spreadFromPricing}</spreadFromPricing>
				<allInRate>{$rate/getAllInRate}</allInRate>
				<allInRateCap>{$rate/getAllInRateCap}</allInRateCap>
				<allInRateFloor>{$rate/getAllInRateFloor}</allInRateFloor>
				<baseRateIsFixed>{$rate/baseRateIsFixed}</baseRateIsFixed>
				<racRateIsFixed>{$rate/racRateIsFixed}</racRateIsFixed>
				<floatSpreadStartDate>{$rate/floatSpreadStartDate}</floatSpreadStartDate>
				<penaltySpread>{$rate/penaltySpread}</penaltySpread>
				<penaltySpreadStatus>{$rate/penaltySpreadStatus}</penaltySpreadStatus>
				<penaltySpreadAllInRateCap>{$rate/getPenaltySpreadAllInRateCap}</penaltySpreadAllInRateCap> 
				<penaltySpreadAllInRateFloor>{$rate/getPenaltySpreadAllInRateFloor}</penaltySpreadAllInRateFloor> 	
				<interpolatedRateApplies>{$rate/interpolatedRateApplies}</interpolatedRateApplies>
				<spreadAdjestment>{$rate/benchmarkDisplay}</spreadAdjestment>
			} 
		}
		</Rates>
	</liqInfo>
};