//************************************************************************************//
//                                                                                    //
//		Program/Class/Routine Name      : EventsEntity.java                           //
//		Company                         : FINEXCORE Software Solutions                //
//		Written by                      : Charm Bautista                              //
//		Written on                      : 15Dec2023                                   //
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
@Table(name = "TLS_EVENTS")
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonFormat(with = JsonFormat.Feature.ACCEPT_CASE_INSENSITIVE_PROPERTIES)
public class EventsEntity implements GenericEntity<EventsEntity> {

	@JsonIgnore
	@Transient
	private String busObjectCode = "EVE";

	@Id
	@Column(name = "EVE_RID_EVENT", length = 25)
	private String ridEvent;

	// TODO: To join column the MODULE entity once ready
	@Column(name = "EVE_RID_MODULE", length = 25)
	private String ridModule;
	
	@Column(name = "EVE_RID_SUB_MODULE", length = 25)
	private String ridSubModule;
	
	//FIXME: to apply this @Charm 19Feb2024
//	@JoinColumn(name = "EVE_RID_MODULE")
//	@ManyToOne(fetch = FetchType.EAGER, targetEntity = Modules.class)
//	@JsonProperty("module")
//	@Schema(name = "module", description = "Module RID related to this entity", example = "MOD00000001")
//	private Modules module;
//	
//	@JoinColumn(name = "EVE_RID_SUB_MODULE")
//	@ManyToOne(fetch = FetchType.EAGER, targetEntity = SubModules.class)
//	@JsonProperty("subModule")
//	@Schema(name = "subModule", description = "Sub-Module RID related to this entity", example = "SUM00000001")
//	private SubModules subModule;

	@JoinColumn(name = "EVE_RID_CONFIGURATION")
	@ManyToOne(fetch = FetchType.EAGER, targetEntity = ConfigHeader.class)
	private ConfigHeader ridConfig;

	@Column(name = "EVE_CDE_EVENT", length = 3)
	private String eventCode;

	@Column(name = "EVE_NME_EVENT", length = 256)
	private String eventName;

	@Column(name = "EVE_DSC_EVENT", length = 1024)
	private String eventDescription;

	@Column(name = "EVE_IND_INITIAL_EVENT", length = 1)
	private String eventInitial;

	@Column(name = "EVE_IND_CUSTOM_EVENT", length = 1)
	private String eventCustom;

	@Column(name = "EVE_RID_REC_CREATE_USER", length = 25)
	@JsonProperty("createUserId")
	@Schema(name = "createUserId", description = "Create User Id", example = "USER")
	private String createUserId;

	@Column(name = "EVE_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	@JsonProperty("createTimeStamp")
	@Schema(name = "createTimeStamp", description = "Date Created Format yyyy-MM-dd HH:mm:ss.SSSSSS", example = "2023-08-30 21:30:52.5310000")
	private LocalDateTime createTimeStamp;

	@Column(name = "EVE_CDE_REC_CREATE_COUNTRY", length = 2)
	@JsonProperty("createCountry")
	@Schema(name = "createCountry", description = "Country code created", example = "AE")
	private String createCountry;

	@Column(name = "EVE_CDE_REC_CREATE_LOCATION", length = 3)
	@JsonProperty("createLocation")
	@Schema(name = "createLocation", description = "Location code created", example = "DU")
	private String createLocation;

	@Column(name = "EVE_TXT_REC_CREATE_IP", length = 16)
	@JsonProperty("createIP")
	@Schema(name = "createIP", description = "IP where it is created", example = "test")
	private String createIP;

	@Column(name = "EVE_RID_REC_UPDATE_USER", length = 25)
	@JsonProperty("updateUserId")
	@Schema(name = "updateUserId", description = "Update User Id", example = "USER2")
	private String updateUserId;

	@Column(name = "EVE_TSP_REC_UPDATE_TIMESTAMP")
	@UpdateTimestamp
	@JsonProperty("updateTimeStamp")
	@Schema(name = "updateTimeStamp", description = "Date Updated Format yyyy-MM-dd HH:mm:ss.SSSSSS", example = "2023-08-30 21:30:52.5310000")
	private LocalDateTime updateTimeStamp;

	@Column(name = "EVE_CDE_REC_UPDATE_COUNTRY", length = 2)
	@JsonProperty("updateCountry")
	@Schema(name = "updateCountry", description = "Country code updated", example = "AE")
	private String updateCountry;

	@Column(name = "EVE_CDE_REC_UPDATE_LOCATION", length = 3)
	@JsonProperty("updateLocation")
	@Schema(name = "updateLocation", description = "Location code updated", example = "DU")
	private String updateLocation;

	@Column(name = "EVE_TXT_REC_UPDATE_IP", length = 16)
	@JsonProperty("updateIP")
	@Schema(name = "updateIP", description = "IP where it is updated", example = "test")
	private String updateIP;

	@Override
	public void update(EventsEntity source) {
		//this.ridEvent = source.getRidEvent();
		this.ridModule = source.getRidModule();
		this.ridSubModule=source.getRidSubModule();
		this.ridConfig = source.getRidConfig();
		this.eventCode = source.getEventCode();
		this.eventName = source.getEventName();
		this.eventDescription = source.getEventDescription();
		this.eventInitial = source.getEventInitial();
		this.eventCustom = source.getEventCustom();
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
		return this.getRidEvent();
	}

	@Override
	public EventsEntity createNewInstance() {
		EventsEntity newInstance = new EventsEntity();
		newInstance.setRidEvent(UniqueIDGenerator.generateID(Constants.RID_CONFIG, this.getBusObjectCode()));
		newInstance.update(this);
		return newInstance;
	}

}