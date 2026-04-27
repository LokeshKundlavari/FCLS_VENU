package com.finexcore.fcls.usc.data.model;

import lombok.Data;

@Data
public class LiqAdditionalData {

    private LiqLoanAdditionalData loanAdditionalData;

    private LiqFacilityAdditionalData facilityAdditionalData;
}
