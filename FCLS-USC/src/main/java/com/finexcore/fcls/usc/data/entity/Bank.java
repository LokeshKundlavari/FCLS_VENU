//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : Bank					                      //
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

import com.finexcore.fcls.usc.data.model.GenericEntity;
import com.finexcore.fcls.usc.utils.UniqueIDGenerator;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.Data;

@Entity
@Data
@Table(name = "TLS_BANK")
public class Bank implements Serializable, GenericEntity<Bank> {

	private static final long serialVersionUID = -6047895224977134048L;

	@Transient
	private String busObjectCode = "BAN";

	@Id
	@Column(name = "BAN_RID_BANK", length = 25)
	private String bankRid;

	@Column(name = "BAN_RID_CONFIGURATION", length = 25)
	private String configurationRid;

	@Column(name = "BAN_CDE_BANK", length = 10)
	private String bankCode;

	@Column(name = "BAN_NME_BANK", length = 256)
	private String bankName;

	@Column(name = "BAN_DSC_BANK", length = 1024)
	private String bankDescription;

	@Column(name = "BAN_CDE_MAIN_STATUS", length = 5)
	private String mainStatus;

	@Column(name = "BAN_CDE_SUB_STATUS", length = 5)
	private String subStatus;

	@Column(name = "BAN_RID_REC_CREATE_USER", length = 25)
	private String createUserId;

	@Column(name = "BAN_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	private LocalDateTime createTimestamp;

	@Column(name = "BAN_CDE_REC_CREATE_COUNTRY", length = 2)
	private String createCountry;

	@Column(name = "BAN_CDE_REC_CREATE_LOCATION", length = 3)
	private String createLocation;

	@Column(name = "BAN_TXT_REC_CREATE_IP", length = 16)
	private String createIP;

	@Column(name = "BAN_RID_REC_UPDATE_USER", length = 25)
	private String updateUserId;

	@Column(name = "BAN_TSP_REC_UPDATE_TIMESTAMP")
	private LocalDateTime updateTimestamp;

	@Column(name = "BAN_CDE_REC_UPDATE_COUNTRY", length = 2)
	private String updateCountry;

	@Column(name = "BAN_CDE_REC_UPDATE_LOCATION", length = 3)
	private String updateLocation;

	@Column(name = "BAN_TXT_REC_UPDATE_IP", length = 16)
	private String updateIP;

	@Override
	public void update(Bank source) {
		this.configurationRid = source.getConfigurationRid();
		this.bankCode = source.getBankCode();
		this.bankName = source.getBankName();
		this.bankDescription = source.getBankDescription();

		this.mainStatus = source.getMainStatus();
		this.subStatus = source.getSubStatus();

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
		return this.getBankRid();
	}

	@Override
	public Bank createNewInstance() {
		Bank newInstance = new Bank();
		String rid = UniqueIDGenerator.generateID("001", this.getBusObjectCode());
		newInstance.setBankRid(rid);
		newInstance.update(this);
		return newInstance;
	}

}
