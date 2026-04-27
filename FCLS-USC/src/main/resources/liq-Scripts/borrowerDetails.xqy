declare function borrowerDetails(){
<liqInfo>
	<Borrower>
  {for $data in LIQ.BO.GetBOByRID("Loan", $param1)
  return

  <borrowerRid>{$data/borrowerId}</borrowerRid>
	<borrowerShortName>{$data/getBorrower/shortname}</borrowerShortName>
	<borrowerFullName>{$data/getBorrower/fullname}</borrowerFullName>
	<zipCode>{$data/getBorrower/zipCode}</zipCode>
	<borrowerLocation>{$data/getBorrowerServicingGroup/locationDescription}</borrowerLocation>
	<borrowerAddressLine1>{$data/getBorrower/legalAddr/addressLine1}</borrowerAddressLine1>
	<borrowerAddressLine2>{$data/getBorrower/legalAddr/addressLine2}</borrowerAddressLine2>
	<borrowerAddressLine3>{$data/getBorrower/legalAddr/addressLine3}</borrowerAddressLine3>
	<borrowerAddressLine4>{$data/getBorrower/legalAddr/addressLine4}</borrowerAddressLine4>
	<borrowerAddressLine5>{$data/getBorrower/legalAddr/addressLine5}</borrowerAddressLine5>
	<borrowerAddressLine6>{$data/getBorrower/legalAddr/addressLine6}</borrowerAddressLine6>
	<city>{$data/getBorrower/legalAddr/city}</city>
	<province>{$data/getBorrower/legalAddr/province}</province>
	<stateCode>{$data/getBorrower/legalAddr/stateCode}</stateCode>
	<country>{$data/getBorrower/legalAddr/countryDescription}</country>
	{for $contact in $data/getBorrowerServicingGroup/getContacts
			
				return 
			<contact>
					

					<nameFirst>{$contact/nameFirst} {$contact/nameMiddle} </nameFirst>
					<nameMiddle>{$contact/nameMiddle}</nameMiddle>
					<nameLast>{$contact/nameLast}</nameLast>
					<language>{$contact/language}</language>
					<primaryBusinessPhone>{$contact/primaryBusinessPhone}</primaryBusinessPhone>
					<secondaryBusinessPhone>{$contact/secondaryBusinessPhone}</secondaryBusinessPhone>
					<primaryFaxId>{$contact/getContact/primaryFaxId}</primaryFaxId>
					<secondaryFaxId>{$contact/secondaryFaxId}</secondaryFaxId>
					<purpose>{$contact/purpose}</purpose>
					<loanProductIndicator>{$contact/loanProductIndicator}</loanProductIndicator>
					<sblcProductIndicator>{$contact/sblcProductIndicator}</sblcProductIndicator>
					<principalIndicator>{$contact/principalIndicator}</principalIndicator>
					<feesIndicator>{$contact/feesIndicator}</feesIndicator>
					<interestIndicator>{$contact/feesIndicator}</interestIndicator>
					<homeFaxNumber>{$contact/homeFaxNumber}</homeFaxNumber>
					<homePhoneNumber>{$contact/homePhoneNumber}</homePhoneNumber>
					
					{for $noticeMethod in $contact/getContact/getNoticeMethods[LIQ.XQS.EQUAL(@noticeMethodCode, "EMAIL")]
					return
						<noticeMethod>
						<noticeMethodCode>{$noticeMethod/noticeMethodCode}</noticeMethodCode>
						<noticeEmailAddress>{$noticeMethod/getEmailAddress}</noticeEmailAddress>
						</noticeMethod>	
				}
			{for $noticeMethod in $contact/getContact/getNoticeMethods[LIQ.XQS.EQUAL(@noticeMethodCode, "FAX")]
					return
						<noticeMethod>
						<noticeMethodCode>{$noticeMethod/noticeMethodCode}</noticeMethodCode>
						<faxNumbers>{$contact/getContact/getPrimaryFaxNumber}, { $contact/getContact/getSecondaryFaxNumber}</faxNumbers>
						</noticeMethod>
				}
					
				  </contact>	
		
}		

<remittanceInstructions>		
     

{for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$data/getDeal/getAdminAgentId)][LIQ.XQS.EQUAL(@name,"PRE-ADVICE - REMITTANCE INSTRUCTIONS - USD")] 
                return <preAdviceRiUsd>{$additionalField/oea/valueString}</preAdviceRiUsd>}
                
{for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$data/getDeal/getAdminAgentId)][LIQ.XQS.EQUAL(@name,"PRE-ADVICE - REMITTANCE INSTRUCTIONS - AED")] 
                return <preAdviceRiAed>{$additionalField/oea/valueString}</preAdviceRiAed>}
                
{for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$data/getDeal/getAdminAgentId)][LIQ.XQS.EQUAL(@name,"Pre-Advice - Remittance Instructions - AUD")] 
                return <preAdviceRiAud>{$additionalField/oea/valueString}</preAdviceRiAud>}
                
{for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$data/getDeal/getAdminAgentId)][LIQ.XQS.EQUAL(@name,"PRE-ADVICE - REMITTANCE INSTRUCTIONS - BHD")] 
                return <preAdviceRiBhd>{$additionalField/oea/valueString}</preAdviceRiBhd>}
                
{for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$data/getDeal/getAdminAgentId)][LIQ.XQS.EQUAL(@name,"PRE-ADVICE - REMITTANCE INSTRUCTIONS - CAD")] 
                return <preAdviceRiCad>{$additionalField/oea/valueString}</preAdviceRiCad>}
                
{for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$data/getDeal/getAdminAgentId)][LIQ.XQS.EQUAL(@name,"PRE-ADVICE - REMITTANCE INSTRUCTIONS - CHF")] 
                return <preAdviceRiChf>{$additionalField/oea/valueString}</preAdviceRiChf>}

{for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$data/getDeal/getAdminAgentId)][LIQ.XQS.EQUAL(@name,"PRE-ADVICE - REMITTANCE INSTRUCTIONS - DKK")] 
                return <preAdviceRiDkk>{$additionalField/oea/valueString}</preAdviceRiDkk>}
                
{for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$data/getDeal/getAdminAgentId)][LIQ.XQS.EQUAL(@name,"PRE-ADVICE - REMITTANCE INSTRUCTIONS - DZD")] 
                return <preAdviceRiDzd>{$additionalField/oea/valueString}</preAdviceRiDzd>}
                
{for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$data/getDeal/getAdminAgentId)][LIQ.XQS.EQUAL(@name,"PRE-ADVICE - REMITTANCE INSTRUCTIONS - EGP")] 
                return <preAdviceRiEgp>{$additionalField/oea/valueString}</preAdviceRiEgp>}
                
{for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$data/getDeal/getAdminAgentId)][LIQ.XQS.EQUAL(@name,"PRE-ADVICE - REMITTANCE INSTRUCTIONS - EUR")] 
                return <preAdviceRiEur>{$additionalField/oea/valueString}</preAdviceRiEur>}
                
{for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$data/getDeal/getAdminAgentId)][LIQ.XQS.EQUAL(@name,"PRE-ADVICE - REMITTANCE INSTRUCTIONS - GBP")] 
                return <preAdviceRiGbp>{$additionalField/oea/valueString}</preAdviceRiGbp>}
                
{for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$data/getDeal/getAdminAgentId)][LIQ.XQS.EQUAL(@name,"PRE-ADVICE - REMITTANCE INSTRUCTIONS - HKD")] 
                return <preAdviceRiHkd>{$additionalField/oea/valueString}</preAdviceRiHkd>}
                
{for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$data/getDeal/getAdminAgentId)][LIQ.XQS.EQUAL(@name,"PRE-ADVICE - REMITTANCE INSTRUCTIONS - JOD")] 
                return <preAdviceRiJod>{$additionalField/oea/valueString}</preAdviceRiJod>}
                
{for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$data/getDeal/getAdminAgentId)][LIQ.XQS.EQUAL(@name,"PRE-ADVICE - REMITTANCE INSTRUCTIONS - JPY")] 
                return <preAdviceRiJpy>{$additionalField/oea/valueString}</preAdviceRiJpy>}

{for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$data/getDeal/getAdminAgentId)][LIQ.XQS.EQUAL(@name,"PRE-ADVICE - REMITTANCE INSTRUCTIONS - KRW")] 
                return <preAdviceRiKrw>{$additionalField/oea/valueString}</preAdviceRiKrw>}
                
{for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$data/getDeal/getAdminAgentId)][LIQ.XQS.EQUAL(@name,"PRE-ADVICE - REMITTANCE INSTRUCTIONS - KWD")] 
                return <preAdviceRiKwd>{$additionalField/oea/valueString}</preAdviceRiKwd>}
                
{for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$data/getDeal/getAdminAgentId)][LIQ.XQS.EQUAL(@name,"PRE-ADVICE - REMITTANCE INSTRUCTIONS - MYR")] 
                return <preAdviceRiMyr>{$additionalField/oea/valueString}</preAdviceRiMyr>}
                
{for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$data/getDeal/getAdminAgentId)][LIQ.XQS.EQUAL(@name,"PRE-ADVICE - REMITTANCE INSTRUCTIONS - NOK")] 
                return <preAdviceRiNok>{$additionalField/oea/valueString}</preAdviceRiNok>}
                
{for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$data/getDeal/getAdminAgentId)][LIQ.XQS.EQUAL(@name,"PRE-ADVICE - REMITTANCE INSTRUCTIONS - NZD")] 
                return <preAdviceRiNzd>{$additionalField/oea/valueString}</preAdviceRiNzd>}
                
{for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$data/getDeal/getAdminAgentId)][LIQ.XQS.EQUAL(@name,"PRE-ADVICE - REMITTANCE INSTRUCTIONS - OMR")] 
                return <preAdviceRiOmr>{$additionalField/oea/valueString}</preAdviceRiOmr>}
                
{for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$data/getDeal/getAdminAgentId)][LIQ.XQS.EQUAL(@name,"PRE-ADVICE - REMITTANCE INSTRUCTIONS - QAR")] 
                return <preAdviceRiQar>{$additionalField/oea/valueString}</preAdviceRiQar>}
                
{for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$data/getDeal/getAdminAgentId)][LIQ.XQS.EQUAL(@name,"PRE-ADVICE - REMITTANCE INSTRUCTIONS - SAR")] 
                return <preAdviceRiSar>{$additionalField/oea/valueString}</preAdviceRiSar>}

{for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$data/getDeal/getAdminAgentId)][LIQ.XQS.EQUAL(@name,"PRE-ADVICE - REMITTANCE INSTRUCTIONS - SEK")] 
                return <preAdviceRiSek>{$additionalField/oea/valueString}</preAdviceRiSek>}
                
{for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$data/getDeal/getAdminAgentId)][LIQ.XQS.EQUAL(@name,"PRE-ADVICE - REMITTANCE INSTRUCTIONS - SGD")] 
                return <preAdviceRiSgd>{$additionalField/oea/valueString}</preAdviceRiSgd>}
                

            
</remittanceInstructions>
   
 }

</Borrower>
</liqInfo>

};
