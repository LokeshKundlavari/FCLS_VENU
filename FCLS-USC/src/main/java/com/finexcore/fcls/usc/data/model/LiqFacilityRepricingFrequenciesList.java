package com.finexcore.fcls.usc.data.model;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;

import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import lombok.Data;

@Data
@XmlRootElement(name = "frequencies")
public class LiqFacilityRepricingFrequenciesList {
    
	@JacksonXmlProperty(localName = "frequency")
    private String frequency;
}

