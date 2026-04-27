declare function facilityAdditional(){
    <liqInfo>
        {for $data in LIQ.BO.GetBOByRID("Loan",$param1)
          return
           <facilityAdditionalData>

{for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$data/getFacilityId)][LIQ.XQS.EQUAL(@name,"FACILITY TYPE - PRE-ADVICE")] 
                return <facilityType>{$additionalField/oea/valueString}</facilityType>}
           
            {for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$data/getFacilityId)][LIQ.XQS.EQUAL(@name,"LEGACY FACILITY REFERENCE NUMBER")] 
                return <legacyFacilityReferenceNumber>{$additionalField/oea/valueString}</legacyFacilityReferenceNumber>}

            {for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$data/getFacilityId)][LIQ.XQS.EQUAL(@name,"LEGACY FACILITY LINE CODE")] 
                return <legacyFacilityLineCode>{$additionalField/oea/valueString}</legacyFacilityLineCode>}

            {for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$data/getFacilityId)][LIQ.XQS.EQUAL(@name,"OVERDRAFT ACCOUNT NUMBER")] 
                return <overdraftAccountNumber>{$additionalField/oea/valueString}</overdraftAccountNumber>}

            {for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$data/getFacilityId)][LIQ.XQS.EQUAL(@name,"PROGRAM ID")] 
                return <programId>{$additionalField/oea/valueString}</programId>}

            {for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$data/getFacilityId)][LIQ.XQS.EQUAL(@name,"MIGRATED Y/N")] 
                return <migratedYN>{$additionalField/oea/valueString}</migratedYN>}

            {for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$data/getFacilityId)][LIQ.XQS.EQUAL(@name,"COMMERCIAL CREDIT CARD ACCOUNT NUMBER")] 
                return <commercialCreditCardAccountNumber>{$additionalField/oea/valueString}</commercialCreditCardAccountNumber>}

            {for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$data/getFacilityId)][LIQ.XQS.EQUAL(@name,"PROVISION RATE")] 
                return <provisionRate>{$additionalField/oea/valueString}</provisionRate>}

            {for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$data/getFacilityId)][LIQ.XQS.EQUAL(@name,"ADVISE_INDICATOR")] 
                return <adviseIndicator>{$additionalField/oea/valueString}</adviseIndicator>}

            {for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$data/getFacilityId)][LIQ.XQS.EQUAL(@name,"DESCRIPTION")] 
                return <description>{$additionalField/oea/valueString}</description>}

            {for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$data/getFacilityId)][LIQ.XQS.EQUAL(@name,"ORIGINAL FACILITY EXPIRY DATE")] 
                return <originalFacilityExpiryDate>{$additionalField/oea/valueString}</originalFacilityExpiryDate>}

            {for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$data/getFacilityId)][LIQ.XQS.EQUAL(@name,"ISLAMIC OVERDRAFT ACCOUNT NUMBER")] 
                return <islamicOverdraftAccountNumber>{$additionalField/oea/valueString}</islamicOverdraftAccountNumber>}

            {for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$data/getFacilityId)][LIQ.XQS.EQUAL(@name,"DAYLIGHT PRODUCT")] 
                return <daylightProduct>{$additionalField/oea/valueString}</daylightProduct>}

            {for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$data/getFacilityId)][LIQ.XQS.EQUAL(@name,"FACILITY EXTENSION NUMBER OF DAYS")] 
                return <facilityExtensionNumberOfDays>{$additionalField/oea/valueString}</facilityExtensionNumberOfDays>}

            {for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$data/getFacilityId)][LIQ.XQS.EQUAL(@name,"ORIGINAL FACILITY AVAILABILITY END DATE")] 
                return <originalFacilityAvailabilityEndDate>{$additionalField/oea/valueString}</originalFacilityAvailabilityEndDate>}
                
            {for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$data/getFacilityId)][LIQ.XQS.EQUAL(@name,"AGREEMENT DETAILS")]
                return <agreementDetails>{$additionalField/oea/valueString}</agreementDetails>}
                
            {for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$data/getFacilityId)][LIQ.XQS.EQUAL(@name,"CLAUSE - CHOICE OF INTEREST PERIOD")]
                return <clauseInterest>{$additionalField/oea/valueString}</clauseInterest>}
                
            {for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$data/getFacilityId)][LIQ.XQS.EQUAL(@name,"CLAUSE - TILL REPAYMENT DATE")]
                return <clauseRepayment>{$additionalField/oea/valueString}</clauseRepayment>}

        </facilityAdditionalData>
    }
    </liqInfo>
};
