package com.finexcore.fcls.usc.data.model;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import lombok.Data;

@Data
@XmlAccessorType(XmlAccessType.FIELD)
public class LiqLenderIntrestDTO {
	
	    @JacksonXmlProperty(localName = "lenderRid")
	    private String lenderRid;

	    @JacksonXmlProperty(localName = "intrestAmount")
	    private double intrestAmount;
	    
	    @JacksonXmlProperty(localName = "accrualDueDate")
	    private String accrualDueDate;

	    @JacksonXmlProperty(localName = "lenderLocation")
		private String lenderLocation;
	    

}
