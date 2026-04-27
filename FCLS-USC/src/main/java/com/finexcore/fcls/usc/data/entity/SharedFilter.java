//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : SharedFilter					              //
//     Company                          : FINEXCORE Software Solutions                //
//     Written by                       : G Kishore Kumar                             //
//     Written on                       : 22 Jan 2024                                 //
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
@Table(name = "TLS_SHARED_FILTER")
public class SharedFilter implements Serializable, GenericEntity<SharedFilter> {

	private static final long serialVersionUID = 4480327379945966420L;

	@Transient
	private String busObjectCode = "SHF";

	@Id
	@Column(name = "SHF_RID_SHARED_FILTER", length = 25)
	private String sharedFilterRid;

	@Column(name = "SHF_RID_CONFIGURATION", length = 25)
	private String configurationRid;

	@Column(name = "SHF_RID_USER_TABLE_FILTER", length = 25)
	private String userTableFilterRid;

	@Column(name = "SHF_RID_SHARED_USER", length = 25)
	private String sharedUserRid;

	@Column(name = "SHF_RID_REC_CREATE_USER", length = 25)
	private String createUserId;

	@Column(name = "SHF_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	private LocalDateTime createTimestamp;

	@Column(name = "SHF_CDE_REC_CREATE_COUNTRY", length = 2)
	private String createCountry;

	@Column(name = "SHF_CDE_REC_CREATE_LOCATION", length = 3)
	private String createLocation;

	@Column(name = "SHF_TXT_REC_CREATE_IP", length = 16)
	private String createIP;

	@Column(name = "SHF_RID_REC_UPDATE_USER", length = 25)
	private String updateUserId;

	@UpdateTimestamp
	@Column(name = "SHF_TSP_REC_UPDATE_TIMESTAMP")
	private LocalDateTime updateTimestamp;

	@Column(name = "SHF_CDE_REC_UPDATE_COUNTRY", length = 2)
	private String updateCountry;

	@Column(name = "SHF_CDE_REC_UPDATE_LOCATION", length = 3)
	private String updateLocation;

	@Column(name = "SHF_TXT_REC_UPDATE_IP", length = 16)
	private String updateIP;

	@Override
	public void update(SharedFilter source) {

		this.configurationRid = source.getConfigurationRid();
		this.userTableFilterRid = source.getUserTableFilterRid();
		this.sharedUserRid = source.getSharedUserRid();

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

	@JsonIgnore
	@Override
	public String getId() {
		return this.getSharedFilterRid();
	}

	@Override
	public SharedFilter createNewInstance() {
		SharedFilter newInstance = new SharedFilter();
		String rid = UniqueIDGenerator.generateID("001", this.getBusObjectCode());
		newInstance.setSharedFilterRid(rid);
		newInstance.update(this);
		return newInstance;
	}

}
