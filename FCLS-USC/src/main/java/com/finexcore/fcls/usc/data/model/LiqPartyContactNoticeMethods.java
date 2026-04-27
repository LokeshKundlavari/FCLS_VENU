package com.finexcore.fcls.usc.data.model;

import java.util.List;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.finexcore.fcls.usc.config.StringListDeserializer;

import lombok.Data;

@Data
public class LiqPartyContactNoticeMethods {
	
	 @JacksonXmlProperty(localName = "noticeMethodCode")
     private String noticeMethodCode;

     @JacksonXmlProperty(localName = "noticeEmailAddress")
     private String noticeEmailAddress;
     
//     @JacksonXmlProperty(localName = "noticeFaxNumber")
//     private String noticeFaxNumber;
     
     @JacksonXmlProperty(localName = "faxNumbers")
	 @JsonDeserialize(using = StringListDeserializer.class)
     private List<String> faxNumbers;
     
//     @JacksonXmlProperty(localName = "faxNumbers")
//     private List<LiqFaxNumber> faxNumbers;

}
