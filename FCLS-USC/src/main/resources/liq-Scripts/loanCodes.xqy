declare function lenderDetails(){
	<liqInfo>
   <codes>
		{for $data in LIQ.BO.GetBOByRID("Loan",$param1)
  			return
				<sicCode>{$data/sicCode}</sicCode>
				<glMappingCLassCode>{$data/glMappingClassCode}</glMappingCLassCode>
				<treasuryReportingAreaCode>{$data/treasuryReportingAreaCode}</treasuryReportingAreaCode>
				<primaryCollateralTypeDisplay>{$data/primaryCollateralTypeDisplay}</primaryCollateralTypeDisplay>
				<purpose>{$data/purpose}</purpose>
				<foreignWithholdingCode>{$data/foreignWithholdingCode}</foreignWithholdingCode>
				<taxExemptCategoryCode>{$data/taxExemptCategoryCode}</taxExemptCategoryCode>
				<lateChargeRuleId>{$data/lateChargeRuleId}</lateChargeRuleId>
					<overageRule>{$data/overageRule}</overageRule>
			<pledgeCode>{$data/pledgeCode}</pledgeCode>
						<unscheduledPrincipalPaymentApplicationMethod>{$data/unscheduledPrincipalPaymentApplicationMethod}</unscheduledPrincipalPaymentApplicationMethod>
	<consolidationType></consolidationType>
	<troubedDebtRestructuringType></troubedDebtRestructuringType>




		}
 </codes>
	</liqInfo>
};
