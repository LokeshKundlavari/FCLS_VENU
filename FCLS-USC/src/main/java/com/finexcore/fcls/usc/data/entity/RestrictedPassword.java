//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : RestrictedPassword						  //
//     Company                          : FINEXCORE Software Solutions                //
//     Written by                       : G Kishore Kumar                             //
//     Written on                       : 28 Dec 2023                                 //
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

import com.finexcore.fcls.usc.utils.UniqueIDGenerator;
import com.finexcore.fcls.usc.data.model.GenericEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.Data;

@Entity
@Data
@Table(name = "TLS_RESTRICTED_PASSWORDS")
public class RestrictedPassword implements Serializable, GenericEntity<RestrictedPassword> {

	private static final long serialVersionUID = -8021619696401542537L;

	@Transient
	private String busObjectCode = "REP";

	@Id
	@Column(name = "REP_RID_RESTRICTED_PASSWORD", length = 25)
	private String restrictedPasswordRid;

	@Column(name = "REP_RID_CONFIGURATION", length = 25)
	private String configurationRid;

	@Column(name = "REP_TXT_RESTRICTED_KEYWORD_LIST", length = 7500)
	private String restrictedKeywordList;
	
	@Column(name = "REP_RID_PARENT", length = 25)
	private String parentRid;
	
	@Column(name = "REP_NUM_SEQUENCE", length = 2)
	private int sequenceNumber;
	
	@Column(name = "REP_TXT_FILE_NAME", length = 100)
	private String fileName;

	@Column(name = "REP_IND_ACTIVE", length = 1)
	private String isActive;

	@Column(name = "REP_RID_REC_CREATE_USER", length = 25)
	private String createUserId;

	@Column(name = "REP_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	private LocalDateTime createTimestamp;

	@Column(name = "REP_CDE_REC_CREATE_COUNTRY", length = 2)
	private String createCountry;

	@Column(name = "REP_CDE_REC_CREATE_LOCATION", length = 3)
	private String createLocation;

	@Column(name = "REP_TXT_REC_CREATE_IP", length = 16)
	private String createIP;

	@Column(name = "REP_RID_REC_UPDATE_USER", length = 25)
	private String updateUserId;

	@Column(name = "REP_TSP_REC_UPDATE_TIMESTAMP")
	private LocalDateTime updateTimestamp;

	@Column(name = "REP_CDE_REC_UPDATE_COUNTRY", length = 2)
	private String updateCountry;

	@Column(name = "REP_CDE_REC_UPDATE_LOCATION", length = 3)
	private String updateLocation;

	@Column(name = "REP_TXT_REC_UPDATE_IP", length = 16)
	private String updateIP;

	@Override
	public void update(RestrictedPassword source) {

		this.configurationRid = source.getConfigurationRid();
		this.restrictedKeywordList = source.getRestrictedKeywordList();
		this.fileName=source.getFileName();
		this.parentRid=source.getParentRid();
		this.sequenceNumber=source.getSequenceNumber();
		this.isActive = source.getIsActive();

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

	@Override
	public String getId() {
		return this.getRestrictedPasswordRid();
	}

	@Override
	public RestrictedPassword createNewInstance() {
		RestrictedPassword newInstance = new RestrictedPassword();
		String rid = UniqueIDGenerator.generateID("001", this.getBusObjectCode());
		newInstance.setRestrictedPasswordRid(rid);
		newInstance.update(this);
		return newInstance;
	}

}
