//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : BlockedSetting		                      //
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
@Table(name = "TLS_BLOCKED_SETTINGS")
public class BlockedSetting implements Serializable, GenericEntity<BlockedSetting> {

	private static final long serialVersionUID = -8893834882693834199L;

	@Transient
	private String busObjectCode = "BLS";

	@Id
	@Column(name = "BLS_RID_BLOCKED_SETTING", length = 25)
	private String blockedSettingRid;

	@Column(name = "BLS_RID_CONFIGURATION", length = 25)
	private String configurationRid;

	@Column(name = "BLS_TXT_PARAMETER", length = 256)
	private String parameter;								

	@Column(name = "BLS_CDE_PARAMETER", length = 5)
	private String parameterType;						// IPA,MAC,CTY,LOC

	@Column(name = "BLS_IND_ACTIVE", length = 1)
	private String isActive;

	@Column(name = "BLS_RID_REC_CREATE_USER", length = 25)
	private String createUserId;

	@Column(name = "BLS_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	private LocalDateTime createTimestamp;

	@Column(name = "BLS_CDE_REC_CREATE_COUNTRY", length = 2)
	private String createCountry;

	@Column(name = "BLS_CDE_REC_CREATE_LOCATION", length = 3)
	private String createLocation;

	@Column(name = "BLS_TXT_REC_CREATE_IP", length = 16)
	private String createIP;

	@Column(name = "BLS_RID_REC_UPDATE_USER", length = 25)
	private String updateUserId;

	@Column(name = "BLS_TSP_REC_UPDATE_TIMESTAMP")
	private LocalDateTime updateTimestamp;

	@Column(name = "BLS_CDE_REC_UPDATE_COUNTRY", length = 2)
	private String updateCountry;

	@Column(name = "BLS_CDE_REC_UPDATE_LOCATION", length = 3)
	private String updateLocation;

	@Column(name = "BLS_TXT_REC_UPDATE_IP", length = 16)
	private String updateIP;

	@Override
	public void update(BlockedSetting source) {
		this.configurationRid = source.getConfigurationRid();
		this.parameter = source.getParameter();
		this.parameterType = source.getParameterType();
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
		return this.getBlockedSettingRid();
	}

	@Override
	public BlockedSetting createNewInstance() {
		BlockedSetting newInstance = new BlockedSetting();
		String rid = UniqueIDGenerator.generateID("001", this.getBusObjectCode());
		newInstance.setBlockedSettingRid(rid);
		newInstance.update(this);
		return newInstance;
	}

}
