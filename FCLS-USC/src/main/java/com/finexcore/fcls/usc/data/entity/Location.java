//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : Location.java                         	  //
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
@Table(name = "TLS_LOCATION", schema = "fcls")
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonFormat(with = JsonFormat.Feature.ACCEPT_CASE_INSENSITIVE_PROPERTIES)
public class Location implements GenericEntity<Location> {

	@JsonIgnore
	@Transient
	private String busObjectCode = "LOC";

	@Id
	@Column(name = "LOC_RID_LOCATION", length = 25)
	@JsonProperty("ridLocation")
	@Schema(name = "ridLocation", description = "A system generated id", example = "LOC00000001")
	private String ridLocation;

	@Column(name = "LOC_CDE_LOCATION", length = 10)
	@JsonProperty("locationCode")
	@Schema(name = "locationCode", description = "Unique value of Location Code", example = "DU")
	private String locationCode;

	@Column(name = "LOC_DSC_LOCATION", length = 256)
	@JsonProperty("locationDesc")
	@Schema(name = "locationDesc", description = "Location description", example = "United Arab Emirates")
	private String locationDesc;
	
	@Column(name = "LOC_CDE_COUNTRY", length = 10)
	@JsonProperty("countryCode")
	@Schema(name = "countryCode", description = "Country Code for the location", example = "DU")
	private String countryCode;
	
	@Column(name = "LOC_CDE_STATE", length = 10)
	@JsonProperty("stateCode")
	@Schema(name = "stateCode", description = "Unique value of State Code", example = "DU")
	private String stateCode;

	@Column(name = "LOC_IND_ACTIVE", length = 1)
	@JsonProperty("isActive")
	@Schema(name = "isActive", description = "Active indicator: Y or N", example = "Y")
	private String isActive;

	@Column(name = "LOC_DSC_SHORTNAME", length = 100)
	@JsonProperty("locationShortName")
	@Schema(name = "locationShortName", description = "Location Short Name", example = "Dubai")
	private String locationShortName;

	@Column(name = "LOC_RID_REC_CREATE_USER", length = 25)
	@JsonProperty("createUserId")
	@Schema(name = "createUserId", description = "Create User Rid", example = "USER")
	private String createUserId;

	@Column(name = "LOC_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	@JsonProperty("createTimeStamp")
	@Schema(name = "createTimeStamp", description = "Date Created Format yyyy-MM-dd HH:mm:ss.SSSSSS", example = "2023-08-30 21:30:52.5310000")
	private LocalDateTime createTimeStamp;

	@Column(name = "LOC_CDE_REC_CREATE_COUNTRY", length = 2)
	@JsonProperty("createCountry")
	@Schema(name = "createCountry", description = "Country code created", example = "AE")
	private String createCountry;

	@Column(name = "LOC_CDE_REC_CREATE_LOCATION", length = 3)
	@JsonProperty("createLocation")
	@Schema(name = "createLocation", description = "Location code created", example = "DU")
	private String createLocation;

	@Column(name = "LOC_TXT_REC_CREATE_IP", length = 16)
	@JsonProperty("createIP")
	@Schema(name = "createIP", description = "IP where it is created", example = "192.168.1.1")
	private String createIP;

	@Column(name = "LOC_RID_REC_UPDATE_USER", length = 25)
	@JsonProperty("updateUserId")
	@Schema(name = "updateUserId", description = "Update User Id", example = "USER2")
	private String updateUserId;

	@Column(name = "LOC_TSP_REC_UPDATE_TIMESTAMP")
	@UpdateTimestamp
	@JsonProperty("updateTimeStamp")
	@Schema(name = "updateTimeStamp", description = "Date Updated Format yyyy-MM-dd HH:mm:ss.SSSSSS", example = "2023-08-30 21:30:52.5310000")
	private LocalDateTime updateTimeStamp;

	@Column(name = "LOC_CDE_REC_UPDATE_COUNTRY", length = 2)
	@JsonProperty("updateCountry")
	@Schema(name = "updateCountry", description = "Country code updated", example = "AE")
	private String updateCountry;

	@Column(name = "LOC_CDE_REC_UPDATE_LOCATION", length = 3)
	@JsonProperty("updateLocation")
	@Schema(name = "updateLocation", description = "Location code updated", example = "DU")
	private String updateLocation;

	@Column(name = "LOC_TXT_REC_UPDATE_IP", length = 16)
	@JsonProperty("updateIP")
	@Schema(name = "updateIP", description = "IP where it is updated", example = "192.168.1.1")
	private String updateIP;

	@Override
	public void update(Location source) {
		this.ridLocation = source.getRidLocation();
		this.locationCode = source.getLocationCode();
		this.locationDesc = source.getLocationDesc();
		this.countryCode = source.getCountryCode();
		this.stateCode = source.getStateCode();
		this.isActive = source.getIsActive();
		this.locationShortName = source.getLocationShortName();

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
		return this.getRidLocation();
	}

	@Override
	public Location createNewInstance() {
		Location newInstance = new Location();
		newInstance.setRidLocation(UniqueIDGenerator.generateID(Constants.RID_CONFIG, this.getBusObjectCode()));
		newInstance.update(this);
		return newInstance;
	}

}
