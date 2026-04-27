//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : Country.java                         		  //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Charm Bautista                              //
//		Written on                      : 24April2024                                 //
//      Code Review by                  : (Code reviewed name)                        //
//      Code Review on                  : (Review on date)                            //
//		Description                     : Declaration of objects to validate the table//
//  									  in database and to create/read data in JSON //
//										  format to perform database transaction	  //
//                                                                                    //
//************************************************************************************//
package com.finexcore.fcls.usc.data.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.finexcore.fcls.usc.data.model.GenericEntity;
import com.finexcore.fcls.usc.utils.Constants;
import com.finexcore.fcls.usc.utils.UniqueIDGenerator;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "TLS_COUNTRY", schema = "fcls")
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonFormat(with = JsonFormat.Feature.ACCEPT_CASE_INSENSITIVE_PROPERTIES)
public class Country implements GenericEntity<Country> {

	@JsonIgnore
	@Transient
	private String busObjectCode = "CTY";

	@Id
	@Column(name = "CTY_RID_COUNTRY", length = 25)
	@JsonProperty("ridCountry")
	@Schema(name = "ridCountry", description = "A system generated id", example = "CTY00000001")
	private String ridCountry;

	@Column(name = "CTY_CDE_COUNTRY", length = 10)
	@JsonProperty("countryCode")
	@Schema(name = "countryCode", description = "Unique value of Country Code", example = "AE")
	private String countryCode;

	@Column(name = "CTY_DSC_COUNTRY", length = 256)
	@JsonProperty("countryDesc")
	@Schema(name = "countryDesc", description = "Country description", example = "United Arab Emirates")
	private String countryDesc;

	@Column(name = "CTY_IND_ACTIVE", length = 1)
	@JsonProperty("isActive")
	@Schema(name = "isActive", description = "Active indicator: Y or N", example = "Y")
	private String isActive;

	@Column(name = "CTY_DSC_SHORTNAME", length = 100)
	@JsonProperty("countryShortName")
	@Schema(name = "countryShortName", description = "Country Short Name", example = "UAE")
	private String countryShortName;

	@Column(name = "CTY_RID_REC_CREATE_USER", length = 25)
	@JsonProperty("createUserId")
	@Schema(name = "createUserId", description = "Create User Rid", example = "USER")
	private String createUserId;

	@Column(name = "CTY_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	@JsonProperty("createTimeStamp")
	@Schema(name = "createTimeStamp", description = "Date Created Format yyyy-MM-dd HH:mm:ss.SSSSSS", example = "2023-08-30 21:30:52.5310000")
	private LocalDateTime createTimeStamp;

	@Column(name = "CTY_CDE_REC_CREATE_COUNTRY", length = 2)
	@JsonProperty("createCountry")
	@Schema(name = "createCountry", description = "Country code created", example = "AE")
	private String createCountry;

	@Column(name = "CTY_CDE_REC_CREATE_LOCATION", length = 3)
	@JsonProperty("createLocation")
	@Schema(name = "createLocation", description = "Location code created", example = "DU")
	private String createLocation;

	@Column(name = "CTY_TXT_REC_CREATE_IP", length = 16)
	@JsonProperty("createIP")
	@Schema(name = "createIP", description = "IP where it is created", example = "192.168.1.1")
	private String createIP;

	@Column(name = "CTY_RID_REC_UPDATE_USER", length = 25)
	@JsonProperty("updateUserId")
	@Schema(name = "updateUserId", description = "Update User Id", example = "USER2")
	private String updateUserId;

	@Column(name = "CTY_TSP_REC_UPDATE_TIMESTAMP")
	@UpdateTimestamp
	@JsonProperty("updateTimeStamp")
	@Schema(name = "updateTimeStamp", description = "Date Updated Format yyyy-MM-dd HH:mm:ss.SSSSSS", example = "2023-08-30 21:30:52.5310000")
	private LocalDateTime updateTimeStamp;

	@Column(name = "CTY_CDE_REC_UPDATE_COUNTRY", length = 2)
	@JsonProperty("updateCountry")
	@Schema(name = "updateCountry", description = "Country code updated", example = "AE")
	private String updateCountry;

	@Column(name = "CTY_CDE_REC_UPDATE_LOCATION", length = 3)
	@JsonProperty("updateLocation")
	@Schema(name = "updateLocation", description = "Location code updated", example = "DU")
	private String updateLocation;

	@Column(name = "CTY_TXT_REC_UPDATE_IP", length = 16)
	@JsonProperty("updateIP")
	@Schema(name = "updateIP", description = "IP where it is updated", example = "192.168.1.1")
	private String updateIP;

	@Override
	public void update(Country source) {
		this.ridCountry = source.getRidCountry();
		this.countryCode = source.getCountryCode();
		this.countryDesc = source.getCountryDesc();
		this.isActive = source.getIsActive();
		this.countryShortName = source.getCountryShortName();

		this.createUserId = source.getCreateUserId();
		this.createTimeStamp = source.getCreateTimeStamp();
		this.createCountry = source.getCreateCountry();
		this.createLocation = source.getCreateLocation();
		this.createIP = source.getCreateIP();
		this.updateUserId = source.getUpdateUserId();
		this.updateTimeStamp = source.getUpdateTimeStamp();
		this.updateCountry = source.getUpdateCountry();
		this.updateLocation = source.getUpdateLocation();
		this.updateIP = source.getUpdateIP();
	}

	@Override
	public String getId() {
		return this.getRidCountry();
	}

	@Override
	public Country createNewInstance() {
		Country newInstance = new Country();
		newInstance.setRidCountry(UniqueIDGenerator.generateID(Constants.RID_CONFIG, this.getBusObjectCode()));
		newInstance.update(this);
		return newInstance;
	}

}
