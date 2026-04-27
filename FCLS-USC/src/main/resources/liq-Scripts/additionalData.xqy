declare function loanDetails(){
    <liqInfo>
        <loanAdditionalData>
        
        	{for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$param1)][LIQ.XQS.EQUAL(@name,"RI REFERENCE")] 
                return <riReference>{$additionalField/oea/valueString}</riReference>}
                
            {for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$param1)][LIQ.XQS.EQUAL(@name,"BOOKING_DATE")] 
                return <bookingDate>{$additionalField/oea/valueString}</bookingDate>}
            
            {for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$param1)][LIQ.XQS.EQUAL(@name,"LOAN_ORIGINAL_MATURITY_DATE")] 
                return <loanOriginalMaturityDate>{$additionalField/oea/valueString}</loanOriginalMaturityDate>}
                
            {for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$param1)][LIQ.XQS.EQUAL(@name,"BASE_EXCHANGE_RATE")] 
                return <baseExchangeRate>{$additionalField/oea/valueString}</baseExchangeRate>}
                
            {for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$param1)][LIQ.XQS.EQUAL(@name,"LOAN_MX_START_DATE")] 
                return <loanMxStartDate>{$additionalField/oea/valueString}</loanMxStartDate>}
                
            {for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$param1)][LIQ.XQS.EQUAL(@name,"LEGACY LOAN REFERENCE NUMBER")] 
                return <legacyLoanReferenceNumber>{$additionalField/oea/valueString}</legacyLoanReferenceNumber>}
                
            {for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$param1)][LIQ.XQS.EQUAL(@name,"DEPARTMENT_SEQUENCE")] 
                return <departmentSequence>{$additionalField/oea/valueString}</departmentSequence>}
                
            {for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$param1)][LIQ.XQS.EQUAL(@name,"PENALTY_ON_PRINCIPAL")] 
                return <penaltyOnPrincipal>{$additionalField/oea/valueString}</penaltyOnPrincipal>}
                
            {for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$param1)][LIQ.XQS.EQUAL(@name,"LOAN_CURRENT_STATUS")] 
                return <loanCurrentStatus>{$additionalField/oea/valueString}</loanCurrentStatus>}
                
            {for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$param1)][LIQ.XQS.EQUAL(@name,"SOURCE SYSTEM MASTER REFERENCE")] 
                return <sourceSystemMasterReference>{$additionalField/oea/valueString}</sourceSystemMasterReference>}
                
            {for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$param1)][LIQ.XQS.EQUAL(@name,"LOAN_DELINQUENCY_START_DATE")] 
                return <loanDelinquencyStartDate>{$additionalField/oea/valueString}</loanDelinquencyStartDate>}
                
            {for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$param1)][LIQ.XQS.EQUAL(@name,"MATURITYDATE")] 
                return <maturityDate>{$additionalField/oea/valueString}</maturityDate>}
                
            {for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$param1)][LIQ.XQS.EQUAL(@name,"COMMODITY TYPE")] 
                return <commodityType>{$additionalField/oea/valueString}</commodityType>}
                
            {for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$param1)][LIQ.XQS.EQUAL(@name,"SOURCE SYSTEM ID")] 
                return <sourceSystemId>{$additionalField/oea/valueString}</sourceSystemId>}
                
            {for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$param1)][LIQ.XQS.EQUAL(@name,"LOAN_DELINQUENCY_AGING")] 
                return <loanDelinquencyAging>{$additionalField/oea/valueString}</loanDelinquencyAging>}
                
            {for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$param1)][LIQ.XQS.EQUAL(@name,"FILED 26T - TRANSACTION TYPE")] 
                return <filed26TTransactionType>{$additionalField/oea/valueString}</filed26TTransactionType>}
                
            {for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$param1)][LIQ.XQS.EQUAL(@name,"NON-LOANPURPOSE")] 
                return <nonLoanPurpose>{$additionalField/oea/valueString}</nonLoanPurpose>}
                
            {for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$param1)][LIQ.XQS.EQUAL(@name,"MIGRATEDY/N")] 
                return <migratedYN>{$additionalField/oea/valueString}</migratedYN>}
                
            {for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$param1)][LIQ.XQS.EQUAL(@name,"SOURCE SYSTEM EVENT REFERENCE")] 
                return <sourceSystemEventReference>{$additionalField/oea/valueString}</sourceSystemEventReference>}
                
            {for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$param1)][LIQ.XQS.EQUAL(@name,"PENALTY_ON_INTEREST")] 
                return <penaltyOnInterest>{$additionalField/oea/valueString}</penaltyOnInterest>}
                
            {for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$param1)][LIQ.XQS.EQUAL(@name,"ADVANCE PAYMENT")] 
                return <advancePayment>{$additionalField/oea/valueString}</advancePayment>}
                
            {for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$param1)][LIQ.XQS.EQUAL(@name,"LOAN_INTEREST_DUE_AMOUNT")] 
                return <loanInterestDueAmount>{$additionalField/oea/valueString}</loanInterestDueAmount>}
                
            {for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$param1)][LIQ.XQS.EQUAL(@name,"LOAN_ORIGINAL_START_DATE")] 
                return <loanOriginalStartDate>{$additionalField/oea/valueString}</loanOriginalStartDate>}
                
            {for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$param1)][LIQ.XQS.EQUAL(@name,"LIQUIDATION_MODE")] 
                return <liquidationMode>{$additionalField/oea/valueString}</liquidationMode>}
                
            {for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$param1)][LIQ.XQS.EQUAL(@name,"FIELD 77B - PURPOSE TYPE")] 
                return <field77BPurposeType>{$additionalField/oea/valueString}</field77BPurposeType>}
                
            {for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$param1)][LIQ.XQS.EQUAL(@name,"AGREEMENT DATE")] 
                return <agreementDate>{$additionalField/oea/valueString}</agreementDate>}
                
            {for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$param1)][LIQ.XQS.EQUAL(@name,"GIB PORTION OF BROKER FEE")] 
                return <gibPortionOfBrokerFee>{$additionalField/oea/valueString}</gibPortionOfBrokerFee>}
                
            {for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$param1)][LIQ.XQS.EQUAL(@name,"DESCRIPTION")] 
                return <description>{$additionalField/oea/valueString}</description>}
                
            {for $additionalField in /LiqPersistentObjectExtensionAttribute[LIQ.XQS.EQUAL(@ownerId,$param1)][LIQ.XQS.EQUAL(@name,"PROVISION RATE")] 
                return <provisionRate>{$additionalField/oea/valueString}</provisionRate>}
        </loanAdditionalData>
    </liqInfo>
};