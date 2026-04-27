package com.finexcore.fcls.usc.data.model;

import java.util.List;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;

import lombok.Data;

@Data
public class LiqLenderDTO {

    @JacksonXmlProperty(localName = "lenderRid")
    private String lenderRid;

    @JacksonXmlProperty(localName = "lenderSharePercent")
    private String lenderSharePercent;

    @JacksonXmlProperty(localName = "lenderFullName")
    private String lenderFullName;

    @JacksonXmlProperty(localName = "lenderShortName")
    private String lenderShortName;

    @JacksonXmlProperty(localName = "lenderShareAmount")
    private double lenderShareAmount;

    @JacksonXmlProperty(localName = "lenderLocation")
    private String lenderLocation;

    @JacksonXmlElementWrapper(useWrapping = false)
    @JacksonXmlProperty(localName = "contact")
    private List<LiqPartyContacts> contacts;

    @JacksonXmlProperty(localName = "remittanceInstructions")
    private LiqRemittanceInstructions remittanceInstructions;

}
