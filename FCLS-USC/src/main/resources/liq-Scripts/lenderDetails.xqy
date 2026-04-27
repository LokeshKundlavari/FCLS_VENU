declare function lenderDetails(){
<liqInfo>
 <LenderDTO>

	  {for $data in LIQ.BO.GetBOByRID("Loan",$param1)
  return
 				 
	    {for $lender in $data/getShares/affectedServicingGroupShares
			return 
				<Lender>
			    <lenderRid>{$lender/getLenderId}</lenderRid>
				<lenderSharePercent>{$lender/getPercent}</lenderSharePercent>
				<lenderFullName>{$lender/getLender/fullname}</lenderFullName>
				<lenderShortName>{$lender/getLender/shortname}</lenderShortName>
				<lenderShareAmount>{PSG.XQ.UTIL.DecimalFormatting($data/currency,$lender/getAmount)}</lenderShareAmount>
				<lenderLocation>{$lender/lenderLocationDescription}</lenderLocation> 
				{for $contact in $lender/getServicingGroup/getContacts
				return 
				<contact>
					<nameFirst>{$contact/getContact/nameFirst}</nameFirst>
					<nameMiddle>{$contact/getContact/nameMiddle}</nameMiddle>
					<nameLast>{$contact/getContact/nameLast}</nameLast>
					<language>{$contact/getContact/language}</language>
					<primaryBusinessPhone>{$contact/getContact/primaryBusinessPhone}</primaryBusinessPhone>
					<secondaryBusinessPhone>{$contact/getContact/secondaryBusinessPhone}</secondaryBusinessPhone>
					<primaryFaxId>{$contact/getContact/primaryFaxId}</primaryFaxId>
					<secondaryFaxId>{$contact/getContact/secondaryFaxId}</secondaryFaxId>
					<purpose>{$contact/getContact/purpose}</purpose>
					<loanProductIndicator>{$contact/getContact/loanProductIndicator}</loanProductIndicator>
					<sblcProductIndicator>{$contact/getContact/sblcProductIndicator}</sblcProductIndicator>
					<principalIndicator>{$contact/getContact/principalIndicator}</principalIndicator>
					<feesIndicator>{$contact/getContact/feesIndicator}</feesIndicator>
					<interestIndicator>{$contact/getContact/feesIndicator}</interestIndicator>
					<homeFaxNumber>{$contact/getContact/homeFaxNumber}</homeFaxNumber>
					<homePhoneNumber>{$contact/getContact/homePhoneNumber}</homePhoneNumber>
					
					{for $noticeMethod in $contact/getContact/getNoticeMethods
					return
						<noticeMethod>
						<noticeMethodCode>{$noticeMethod/noticeMethodCode}</noticeMethodCode>
						<noticeEmailAddress>{$noticeMethod/getEmailAddress}</noticeEmailAddress>
						</noticeMethod>
					}	
				</contact>
				}	
<remittanceInstructions>		
     

{for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$data/getBorrowerId)][LIQ.XQS.EQUAL(@name,"PRE-ADVICE - REMITTANCE INSTRUCTIONS - USD")] 
                return <preAdviceRiUsd>{$additionalField/oea/valueString}</preAdviceRiUsd>}
                
{for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$data/getBorrowerId)][LIQ.XQS.EQUAL(@name,"PRE-ADVICE - REMITTANCE INSTRUCTIONS - AED")] 
                return <preAdviceRiAed>{$additionalField/oea/valueString}</preAdviceRiAed>}
                
{for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$data/getBorrowerId)][LIQ.XQS.EQUAL(@name,"Pre-Advice - Remittance Instructions - AUD")] 
                return <preAdviceRiAud>{$additionalField/oea/valueString}</preAdviceRiAud>}
                
{for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$data/getBorrowerId)][LIQ.XQS.EQUAL(@name,"PRE-ADVICE - REMITTANCE INSTRUCTIONS - BHD")] 
                return <preAdviceRiBhd>{$additionalField/oea/valueString}</preAdviceRiBhd>}
                
{for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$data/getBorrowerId)][LIQ.XQS.EQUAL(@name,"PRE-ADVICE - REMITTANCE INSTRUCTIONS - CAD")] 
                return <preAdviceRiCad>{$additionalField/oea/valueString}</preAdviceRiCad>}
                
{for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$data/getBorrowerId)][LIQ.XQS.EQUAL(@name,"PRE-ADVICE - REMITTANCE INSTRUCTIONS - CHF")] 
                return <preAdviceRiChf>{$additionalField/oea/valueString}</preAdviceRiChf>}

{for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$data/getBorrowerId)][LIQ.XQS.EQUAL(@name,"PRE-ADVICE - REMITTANCE INSTRUCTIONS - DKK")] 
                return <preAdviceRiDkk>{$additionalField/oea/valueString}</preAdviceRiDkk>}
                
{for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$data/getBorrowerId)][LIQ.XQS.EQUAL(@name,"PRE-ADVICE - REMITTANCE INSTRUCTIONS - DZD")] 
                return <preAdviceRiDzd>{$additionalField/oea/valueString}</preAdviceRiDzd>}
                
{for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$data/getBorrowerId)][LIQ.XQS.EQUAL(@name,"PRE-ADVICE - REMITTANCE INSTRUCTIONS - EGP")] 
                return <preAdviceRiEgp>{$additionalField/oea/valueString}</preAdviceRiEgp>}
                
{for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$data/getBorrowerId)][LIQ.XQS.EQUAL(@name,"PRE-ADVICE - REMITTANCE INSTRUCTIONS - EUR")] 
                return <preAdviceRiEur>{$additionalField/oea/valueString}</preAdviceRiEur>}
                
{for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$data/getBorrowerId)][LIQ.XQS.EQUAL(@name,"PRE-ADVICE - REMITTANCE INSTRUCTIONS - GBP")] 
                return <preAdviceRiGbp>{$additionalField/oea/valueString}</preAdviceRiGbp>}
                
{for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$data/getBorrowerId)][LIQ.XQS.EQUAL(@name,"PRE-ADVICE - REMITTANCE INSTRUCTIONS - HKD")] 
                return <preAdviceRiHkd>{$additionalField/oea/valueString}</preAdviceRiHkd>}
                
{for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$data/getBorrowerId)][LIQ.XQS.EQUAL(@name,"PRE-ADVICE - REMITTANCE INSTRUCTIONS - JOD")] 
                return <preAdviceRiJod>{$additionalField/oea/valueString}</preAdviceRiJod>}
                
{for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$data/getBorrowerId)][LIQ.XQS.EQUAL(@name,"PRE-ADVICE - REMITTANCE INSTRUCTIONS - JPY")] 
                return <preAdviceRiJpy>{$additionalField/oea/valueString}</preAdviceRiJpy>}

{for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$data/getBorrowerId)][LIQ.XQS.EQUAL(@name,"PRE-ADVICE - REMITTANCE INSTRUCTIONS - KRW")] 
                return <preAdviceRiKrw>{$additionalField/oea/valueString}</preAdviceRiKrw>}
                
{for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$data/getBorrowerId)][LIQ.XQS.EQUAL(@name,"PRE-ADVICE - REMITTANCE INSTRUCTIONS - KWD")] 
                return <preAdviceRiKwd>{$additionalField/oea/valueString}</preAdviceRiKwd>}
                
{for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$data/getBorrowerId)][LIQ.XQS.EQUAL(@name,"PRE-ADVICE - REMITTANCE INSTRUCTIONS - MYR")] 
                return <preAdviceRiMyr>{$additionalField/oea/valueString}</preAdviceRiMyr>}
                
{for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$data/getBorrowerId)][LIQ.XQS.EQUAL(@name,"PRE-ADVICE - REMITTANCE INSTRUCTIONS - NOK")] 
                return <preAdviceRiNok>{$additionalField/oea/valueString}</preAdviceRiNok>}
                
{for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$data/getBorrowerId)][LIQ.XQS.EQUAL(@name,"PRE-ADVICE - REMITTANCE INSTRUCTIONS - NZD")] 
                return <preAdviceRiNzd>{$additionalField/oea/valueString}</preAdviceRiNzd>}
                
{for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$data/getBorrowerId)][LIQ.XQS.EQUAL(@name,"PRE-ADVICE - REMITTANCE INSTRUCTIONS - OMR")] 
                return <preAdviceRiOmr>{$additionalField/oea/valueString}</preAdviceRiOmr>}
                
{for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$data/getBorrowerId)][LIQ.XQS.EQUAL(@name,"PRE-ADVICE - REMITTANCE INSTRUCTIONS - QAR")] 
                return <preAdviceRiQar>{$additionalField/oea/valueString}</preAdviceRiQar>}
                
{for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$data/getBorrowerId)][LIQ.XQS.EQUAL(@name,"PRE-ADVICE - REMITTANCE INSTRUCTIONS - SAR")] 
                return <preAdviceRiSar>{$additionalField/oea/valueString}</preAdviceRiSar>}

{for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$data/getBorrowerId)][LIQ.XQS.EQUAL(@name,"PRE-ADVICE - REMITTANCE INSTRUCTIONS - SEK")] 
                return <preAdviceRiSek>{$additionalField/oea/valueString}</preAdviceRiSek>}
                
{for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$data/getBorrowerId)][LIQ.XQS.EQUAL(@name,"PRE-ADVICE - REMITTANCE INSTRUCTIONS - SGD")] 
                return <preAdviceRiSgd>{$additionalField/oea/valueString}</preAdviceRiSgd>}
                

            
</remittanceInstructions>
   
						
				</Lender>
	}


}
 </LenderDTO>


	</liqInfo>
};
