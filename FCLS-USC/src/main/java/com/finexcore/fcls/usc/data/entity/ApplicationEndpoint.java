//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : ApplicationEndpoint	                      //
//     Company                          : FINEXCORE Software Solutions                //
//     Written by                       : G Kishore Kumar                             //
//     Written on                       : 28 Dec 2023                                 //
//     Code Review by                   : Charm Bautista                              //
//     Code Review on                   :  ?                                          //
//     Description                      : Declaration of objects to validate the table//
//  									  in database and to create/read data in JSON //
//										  format to perform database transaction      // 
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
@Table(name = "TLS_APPLICATION_ENDPOINTS")
public class ApplicationEndpoint implements Serializable, GenericEntity<ApplicationEndpoint> {

	private static final long serialVersionUID = 6675172534251972358L;

	@Transient
	private String busObjectCode = "APE";

	@Id
	@Column(name = "APE_RID_APPLICATION_ENDPOINT", length = 25)
	private String applicationEndpointRid;

	@Column(name = "APE_RID_CONFIGURATION", length = 25)
	private String configurationRid;

	@Column(name = "APE_CDE_ENDPOINT", length = 10)
	private String endpointCode;

	@Column(name = "APE_TXT_ENDPOINT_PATH", length = 256)
	private String endpointPath;

	@Column(name = "APE_TXT_ENDPOINT_NAME", length = 256)
	private String endpointName;

	@Column(name = "APE_TXT_ENDPOINT_DES", length = 1024)
	private String endpointDescription;

	@Column(name = "APE_RID_REC_CREATE_USER", length = 25)
	private String createUserId;

	@Column(name = "APE_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	private LocalDateTime createTimestamp;

	@Column(name = "APE_CDE_REC_CREATE_COUNTRY", length = 2)
	private String createCountry;

	@Column(name = "APE_CDE_REC_CREATE_LOCATION", length = 3)
	private String createLocation;

	@Column(name = "APE_TXT_REC_CREATE_IP", length = 16)
	private String createIP;

	@Column(name = "APE_RID_REC_UPDATE_USER", length = 25)
	private String updateUserId;

	@Column(name = "APE_TSP_REC_UPDATE_TIMESTAMP")
	private LocalDateTime updateTimestamp;

	@Column(name = "APE_CDE_REC_UPDATE_COUNTRY", length = 2)
	private String updateCountry;

	@Column(name = "APE_CDE_REC_UPDATE_LOCATION", length = 3)
	private String updateLocation;

	@Column(name = "APE_TXT_REC_UPDATE_IP", length = 16)
	private String updateIP;

	@Override
	public void update(ApplicationEndpoint source) {

		this.configurationRid = source.getConfigurationRid();
		this.endpointCode = source.getEndpointCode();
		this.endpointDescription = source.getEndpointDescription();
		this.endpointName = source.getEndpointName();
		this.endpointPath = source.getEndpointPath();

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
		return this.getApplicationEndpointRid();
	}

	@Override
	public ApplicationEndpoint createNewInstance() {
		ApplicationEndpoint newInstance = new ApplicationEndpoint();
		String rid = UniqueIDGenerator.generateID("001", this.getBusObjectCode());
		newInstance.setApplicationEndpointRid(rid);
		newInstance.update(this);
		return newInstance;
	}
}
