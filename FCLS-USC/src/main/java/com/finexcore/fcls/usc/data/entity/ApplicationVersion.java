//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : ApplicationVersion					      //
//     Company                          : FINEXCORE Software Solutions                //
//     Written by                       : G Kishore Kumar                             //
//     Written on                       : 01 Jan 2024                                 //
//     Code Review by                   : Charm Bautista                              //
//     Code Review on                   :  ?                                          //
//     Description                      : Declaration of objects to validate the table//
//  									  in database and to create/read data in JSON //
//										  format to perform database transaction 	  // 
//                                                                                    //  
//************************************************************************************//

package com.finexcore.fcls.usc.data.entity;

import java.io.Serializable;
import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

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
@Table(name = "TLS_APPLICATION_VERSIONS")
public class ApplicationVersion implements Serializable, GenericEntity<ApplicationVersion> {

	private static final long serialVersionUID = -580621207970620386L;

	@Transient
	private String busObjectCode = "APV";

	@Id
	@Column(name = "APV_RID_VERSION", length = 25)
	private String applicationVersionRid;

	@Column(name = "APV_TXT_APPLICATION_VERSION", length = 10)
	private String applicationVersion;

	@Column(name = "APV_TXT_APPLICATION_VERSION_DETAILS", length = 1024)
	private String applicationVersionDetails;

	@Column(name = "APV_TXT_DB_VERSION", length = 10)
	private String dbVersion;

	@Column(name = "APV_TXT_DB_VERSION_DETAILS", length = 1024)
	private String dbVersionDetails;

	@Column(name = "APV_IND_CURRENT_VERSION", length = 1)
	private String isCurrentVersion;

	@Column(name = "APV_TSP_VERSION_RELEASE_DATE")
	private LocalDateTime versionReleaseDate;

	@Column(name = "APV_RID_REC_CREATE_USER", length = 25)
	private String createUserId;

	@Column(name = "APV_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	private LocalDateTime createTimestamp;

	@Column(name = "APV_CDE_REC_CREATE_COUNTRY", length = 2)
	private String createCountry;

	@Column(name = "APV_CDE_REC_CREATE_LOCATION", length = 3)
	private String createLocation;

	@Column(name = "APV_TXT_REC_CREATE_IP", length = 16)
	private String createIP;

	@Column(name = "APV_RID_REC_UPDATE_USER", length = 25)
	private String updateUserId;

	@Column(name = "APV_TSP_REC_UPDATE_TIMESTAMP")
	private LocalDateTime updateTimestamp;

	@Column(name = "APV_CDE_REC_UPDATE_COUNTRY", length = 2)
	private String updateCountry;

	@Column(name = "APV_CDE_REC_UPDATE_LOCATION", length = 3)
	private String updateLocation;

	@Column(name = "APV_TXT_REC_UPDATE_IP", length = 16)
	private String updateIP;

	@Override
	public void update(ApplicationVersion source) {

		this.applicationVersion = source.getApplicationVersion();
		this.applicationVersionDetails = source.getApplicationVersionDetails();
		this.dbVersion = source.getDbVersion();
		this.dbVersionDetails = source.getDbVersionDetails();
		this.isCurrentVersion = source.getIsCurrentVersion();
		this.versionReleaseDate = source.getVersionReleaseDate();

		this.createUserId = source.getCreateUserId();
		this.createTimestamp = source.getCreateTimestamp();
		this.createCountry = source.getCreateCountry();
		this.createLocation = source.getCreateLocation();
		this.createIP = source.getCreateIP();
		this.updateUserId = source.getUpdateUserId();
		this.updateTimestamp = source.getUpdateTimestamp();
		this.updateCountry = source.getUpdateCountry();
		this.updateLocation = source.getUpdateLocation();
		this.updateIP = source.getUpdateIP();

	}

	@Override
	public String getId() {
		return this.getApplicationVersionRid();
	}

	@Override
	public ApplicationVersion createNewInstance() {
		ApplicationVersion newInstance = new ApplicationVersion();
		String rid = UniqueIDGenerator.generateID("001", this.getBusObjectCode());
		newInstance.setApplicationVersionRid(rid);
		newInstance.update(this);
		return newInstance;
	}

}
