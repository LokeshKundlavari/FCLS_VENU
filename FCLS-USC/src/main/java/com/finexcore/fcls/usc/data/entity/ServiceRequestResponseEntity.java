//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : ServiceRequestResponseEntity				  //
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

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.finexcore.fcls.usc.utils.UniqueIDGenerator;
import com.finexcore.fcls.usc.data.model.GenericEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import java.io.Serializable;
import java.time.LocalDateTime;


@Entity
@Data
@Table(name = "TLS_SERVICE_REQUEST_RESPONSE")
public class ServiceRequestResponseEntity implements Serializable, GenericEntity<ServiceRequestResponseEntity>
{

	private static final long serialVersionUID = 4998736138196984156L;

	@Id
	@Column(name = "SRR_RID_SERVICE_REQ_RESP", length = 25)
	private String svcReqResRid;
	
	@Column(name = "SRR_RID_CONFIGURATION",length = 25)
	private String configurationRid;

	@Column(name = "SRR_RID_SERVICE",length=25)
	private String serviceRid;
	
	@Column(name = "SRR_RID_OWNER", length = 25)
	private String ownerRid;
	
	@Column(name = "SRR_CDE_OWNER_TYPE",length = 5)
	private String ownerType;
	
	@Column(name = "SRR_TXT_REQUEST", length = 10000)
	private String request;
	
	@Column(name = "SRR_TXT_RESPONSE", length = 10000)
	private String response;

	
	@Column(name = "SRR_RID_REC_CREATE_USER", length = 25)
	private String createUserId;
	
	@Column(name = "SRR_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	private LocalDateTime createTimestamp;
	
	@Column(name = "SRR_CDE_REC_CREATE_COUNTRY", length = 2)
	private String createCountry;
	
	@Column(name = "SRR_CDE_REC_CREATE_LOCATION", length = 3)
	private String createLocation;
	
	@Column(name = "SRR_TXT_REC_CREATE_IP", length = 16)
	private String createIP;
	
	@Column(name = "SRR_RID_REC_UPDATE_USER", length = 25)
	private String updateUserId;
	
	@Column(name = "SRR_TSP_REC_UPDATE_TIMESTAMP")
	private LocalDateTime updateTimestamp;
	
	@Column(name = "SRR_CDE_REC_UPDATE_COUNTRY", length = 2)
	private String updateCountry;
	
	@Column(name = "SRR_CDE_REC_UPDATE_LOCATION", length = 3)
	private String updateLocation;
	
	@Column(name = "SRR_TXT_REC_UPDATE_IP", length = 16)
	private String updateIP;

	@Override
	public void update(ServiceRequestResponseEntity source) {
		this.svcReqResRid = source.getSvcReqResRid();
		this.configurationRid = source.getConfigurationRid();
		this.serviceRid = source.getServiceRid();
		this.ownerRid = source.getOwnerRid();
		this.ownerType = source.getOwnerType();
		this.request = source.getRequest();
		this.response = source.getResponse();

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
	public String getId()
	{
		return this.getSvcReqResRid();
	}

	@Override
	public ServiceRequestResponseEntity createNewInstance()
	{
		ServiceRequestResponseEntity newInstance = new ServiceRequestResponseEntity();
		String rid = UniqueIDGenerator.generateID("001","SRR");
		newInstance.setSvcReqResRid(rid);
		newInstance.update(this);
		return newInstance;
	}

}
