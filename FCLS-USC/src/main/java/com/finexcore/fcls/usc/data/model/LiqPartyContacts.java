package com.finexcore.fcls.usc.data.model;

import java.util.List;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import lombok.Data;

@Data
@XmlAccessorType(XmlAccessType.FIELD)
public class LiqPartyContacts {
	
	  @JacksonXmlProperty(localName = "nameFirst")
      private String nameFirst;

      @JacksonXmlProperty(localName = "nameMiddle")
      private String nameMiddle;

      @JacksonXmlProperty(localName = "nameLast")
      private String nameLast;

      @JacksonXmlProperty(localName = "language")
      private String language;

      @JacksonXmlProperty(localName = "primaryBusinessPhone")
      private String primaryBusinessPhone;

      @JacksonXmlProperty(localName = "secondaryBusinessPhone")
      private String secondaryBusinessPhone;

      @JacksonXmlProperty(localName = "primaryFaxId")
      private String primaryFaxId;

      @JacksonXmlProperty(localName = "secondaryFaxId")
      private String secondaryFaxId;

      @JacksonXmlProperty(localName = "purpose")
      private String purpose;

      @JacksonXmlProperty(localName = "loanProductIndicator")
      private boolean loanProductIndicator;

      @JacksonXmlProperty(localName = "sblcProductIndicator")
      private boolean sblcProductIndicator;

      @JacksonXmlProperty(localName = "principalIndicator")
      private boolean principalIndicator;

      @JacksonXmlProperty(localName = "feesIndicator")
      private boolean feesIndicator;

      @JacksonXmlProperty(localName = "interestIndicator")
      private boolean interestIndicator;

      @JacksonXmlProperty(localName = "homeFaxNumber")
      private String homeFaxNumber;

      @JacksonXmlProperty(localName = "homePhoneNumber")
      private String homePhoneNumber;

      @JacksonXmlElementWrapper(useWrapping = false)
      @JacksonXmlProperty(localName = "noticeMethod")
      private List<LiqPartyContactNoticeMethods> noticeMethods;
      
      
}
