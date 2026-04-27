declare function replayment_script(){
<liqInfo>
<LiqRepaymentDetails>
  {for $data in LIQ.BO.GetBOByRID("Loan", $param1)
  return
	{for $o1 in $data/getSchedule/getScheduleItems return 
	<RepaymentSchedule>
		<payment>{PSG.XQ.UTIL.DecimalFormatting($data/currency, $o1/payment)}</payment>
		<interest>{PSG.XQ.UTIL.DecimalFormatting($data/currency, $o1/interest)}</interest>
        <unpaidInterest>{PSG.XQ.UTIL.DecimalFormatting($data/currency, $o1/unpaidInterestAmount/amount)}</unpaidInterest>
		<principal>{PSG.XQ.UTIL.DecimalFormatting($data/currency, $o1/principal)}</principal>
		<unpaidPrincipal>{PSG.XQ.UTIL.DecimalFormatting($data/currency, $o1/unpaidPrincipalAmount/amount)}</unpaidPrincipal>
		<actualDueDate>{$o1/actualDueDate}</actualDueDate>
		<adjustedDueDate>{$o1/effectiveDate}</adjustedDueDate>
		<remainingPrincipalBalance>{PSG.XQ.UTIL.DecimalFormatting($data/currency, $o1/remainingPrincipalBalance)}</remainingPrincipalBalance>
		<hostBankPayment>{PSG.XQ.UTIL.DecimalFormatting($data/currency, $o1/hostNetPaymentAmount/amount)}</hostBankPayment>
		<hostBankInterest>{PSG.XQ.UTIL.DecimalFormatting($data/currency, $o1/hostNetInterestAmount)}</hostBankInterest>
		<hostBankUnpaidInterest>{PSG.XQ.UTIL.DecimalFormatting($data/currency, $o1/hostNetUnpaidInterestAmount/amount)}</hostBankUnpaidInterest>
		<hostBankPrincipal>{PSG.XQ.UTIL.DecimalFormatting($data/currency, $o1/hostNetPrincipalAmount)}</hostBankPrincipal>
		<hostBankUnpaidPrincipal>{PSG.XQ.UTIL.DecimalFormatting($data/currency, $o1/hostNetUnpaidPrincipalAmount/amount)}</hostBankUnpaidPrincipal>
		<hostBankRemaining>{PSG.XQ.UTIL.DecimalFormatting($data/currency, $o1/hostRemainingNetAmount)}</hostBankRemaining>
		<principalBilled>{PSG.XQ.UTIL.DecimalFormatting($data/currency, $o1/principalBilledAmount)}</principalBilled>
		<consolidationType>{$o1/consolidatedBillingOption}</consolidationType>
	</RepaymentSchedule>
     }
 }
</LiqRepaymentDetails>
</liqInfo>
};


