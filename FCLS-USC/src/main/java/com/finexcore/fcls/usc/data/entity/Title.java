//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : Title								  		  //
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

@Data
@Entity
@Table(name = "TLS_TITLES")
public class Title implements Serializable, GenericEntity<Title> {
	
	private static final long serialVersionUID = -624448366371148697L;

	@Transient
	private String busObjectCode="TIT";
	
	@Id
	@Column(name="TIT_RID_TITLE",length=25)
	private String titleRid;
	
	@Column(name="TIT_RID_CONFIGURATION",length=25)
	private String configurationRid;

	@Column(name="TIT_CDE_TITLE",length=10)
	private String titleCode;
	
	@Column(name="TIT_NME_TITLE",length=256)
	private String titleName;
	
	@Column(name="TIT_DSC_TITLE",length=1024)
	private String titleDescription;
	
	@Column(name="TIT_IND_ACTIVE",length=1)
	private String isActive;
	
	@Column(name="TIT_IND_STATUS",length=10)
	private String status;
	
	@Column(name = "TIT_RID_REC_CREATE_USER", length = 25)
	private String createUserId;

	@Column(name = "TIT_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	private LocalDateTime createTimestamp;

	@Column(name = "TIT_CDE_REC_CREATE_COUNTRY", length = 2)
	private String createCountry;

	@Column(name = "TIT_CDE_REC_CREATE_LOCATION", length = 3)
	private String createLocation;

	@Column(name = "TIT_TXT_REC_CREATE_IP", length = 16)
	private String createIP;

	@Column(name = "TIT_RID_REC_UPDATE_USER", length = 25)
	private String updateUserId;

	@Column(name = "TIT_TSP_REC_UPDATE_TIMESTAMP")
	private LocalDateTime updateTimestamp;

	@Column(name ="TIT_CDE_REC_UPDATE_COUNTRY", length = 2)
	private String updateCountry;

	@Column(name = "TIT_CDE_REC_UPDATE_LOCATION", length = 3)
	private String updateLocation;

	@Column(name = "TIT_TXT_REC_UPDATE_IP", length = 16)
	private String updateIP;

	
	@Override
	public void update(Title source) {
		
		this.configurationRid=source.getConfigurationRid();
		this.titleCode=source.getTitleCode();
		this.titleName=source.getTitleName();
		this.titleDescription=source.getTitleDescription();
		
		this.isActive=source.getIsActive();
		this.status=source.getStatus();
		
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
		return this.getTitleRid();
	}

	@Override
	public Title createNewInstance() {
		Title newInstance=new Title();
		String rid=UniqueIDGenerator.generateID("001",this.getBusObjectCode());
		newInstance.setTitleRid(rid);
		newInstance.update(this);
		return newInstance;
	}

}
