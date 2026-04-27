package com.finexcore.fcls.usc.data.model;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import lombok.Data;

@Data
@XmlAccessorType(XmlAccessType.FIELD)
public class LiqLenderShareDetailsDTO {

    @JacksonXmlProperty(localName = "lenderRid")
    private String lenderRid;

    @JacksonXmlProperty(localName = "lenderSharePercent")
    private double lenderSharePercent;

    @JacksonXmlProperty(localName = "lenderLocation")
    private String lenderLocation;

    @JacksonXmlProperty(localName = "lenderFullName")
    private String lenderFullName;

    private double totalPrincipalAmount;

    private double totalInterestAmount;

    private double totalRemainingBalance;

}
