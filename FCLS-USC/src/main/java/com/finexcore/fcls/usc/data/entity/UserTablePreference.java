//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : UserTablePreference					      //
//     Company                          : FINEXCORE Software Solutions                //
//     Written by                       : G Kishore Kumar                             //
//     Written on                       : 01 Jan 2024                                 //
//     Code Review by                   : Charm Bautista                              //
//     Code Review on                   :  ?                                          //
//     Description                      : Declaration of objects to validate the table//
//  									  in database and to create/read data in JSON //
//										  format to perform database transaction	  // 
//                                                                                    //  
//************************************************************************************//
package com.finexcore.fcls.usc.data.entity;

import java.io.Serializable;
import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.finexcore.fcls.usc.data.model.GenericEntity;
import com.finexcore.fcls.usc.utils.UniqueIDGenerator;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.Data;

@Data
@Entity
@Table(name = "TLS_USER_TABLE_PREFERENCES")
public class UserTablePreference implements Serializable, GenericEntity<UserTablePreference> {

	private static final long serialVersionUID = -5139877404627668460L;

	@Transient
	private String busObjectCode = "UTP";

	@Id
	@Column(name = "UTP_RID_USER_TABLE_PREFERENCE", length = 25)
	private String userTablePreferenceRid;

	@Column(name = "UTP_RID_CONFIGURATION", length = 25)
	private String configurationRid;

	@Column(name = "UTP_RID_USER_TABLE_FILTER", length = 25)
	private String userTableFilterRid;

	@Column(name = "UTP_TXT_FIELD_CODE", length = 50)
	private String fieldCode;

	@Column(name = "UTP_RID_REC_CREATE_USER", length = 25)
	private String createUserId;

	@Column(name = "UTP_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	private LocalDateTime createTimestamp;

	@Column(name = "UTP_CDE_REC_CREATE_COUNTRY", length = 2)
	private String createCountry;

	@Column(name = "UTP_CDE_REC_CREATE_LOCATION", length = 3)
	private String createLocation;

	@Column(name = "UTP_TXT_REC_CREATE_IP", length = 16)
	private String createIP;

	@Column(name = "UTP_RID_REC_UPDATE_USER", length = 25)
	private String updateUserId;

	@UpdateTimestamp
	@Column(name = "UTP_TSP_REC_UPDATE_TIMESTAMP")
	private LocalDateTime updateTimestamp;

	@Column(name = "UTP_CDE_REC_UPDATE_COUNTRY", length = 2)
	private String updateCountry;

	@Column(name = "UTP_CDE_REC_UPDATE_LOCATION", length = 3)
	private String updateLocation;

	@Column(name = "UTP_TXT_REC_UPDATE_IP", length = 16)
	private String updateIP;

	@Override
	public void update(UserTablePreference source) {
		
		this.configurationRid=source.getConfigurationRid();
		this.userTableFilterRid = source.getUserTableFilterRid();
		this.fieldCode = source.getFieldCode();
		
		this.createUserId = source.getCreateUserId();
		this.createTimestamp = source.getCreateTimestamp();
		this.createCountry = source.getCreateCountry();
		this.createLocation = source.getCreateLocation();
		this.createIP = source.getCreateIP();
		this.updateUserId = source.getUpdateUserId();
		this.updateTimestamp = source.getUpdateTimestamp();
		this.updateCountry = source.getUpdateCountry();
		this.updateLocation = source.getUpdateLocation();
		this.updateIP=source.getUpdateIP();

	}

	@JsonIgnore
	@Override
	public String getId() {
		return this.getUserTablePreferenceRid();
	}

	@Override
	public UserTablePreference createNewInstance() {
		UserTablePreference newInstance = new UserTablePreference();
		String rid = UniqueIDGenerator.generateID("001", this.getBusObjectCode());
		newInstance.setUserTablePreferenceRid(rid);
		newInstance.update(this);
		return newInstance;
	}

}
