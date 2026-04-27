//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : NoticePassword					          //
//     Company                          : FINEXCORE Software Solutions                //
//     Written by                       : G Kishore Kumar                             //
//     Written on                       : 18 June 2024                                //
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

@Data
@Entity
@Table(name = "TLS_NOTICES_PASSWORD")
public class NoticePassword implements Serializable, GenericEntity<NoticePassword> {

	private static final long serialVersionUID = 4980689726092960542L;

	@Transient
	private String busObjectCode = "NOP";

	@Id
	@Column(name = "NOP_RID_PASSWORD", length = 25)
	private String noticePasswordRid;

	@Column(name = "NOP_CDE_PASSWORD", length = 10)
	private String noticePasswordCode;

	@Column(name = "NOP_NME_PASSWORD", length = 256)
	private String noticePasswordName;

	@Column(name = "NOP_DSC_PASSWORD", length = 1024)
	private String noticePasswordDescription;

	@Column(name = "NOP_IND_ACTIVE", length = 1)
	private String isActive;

	@Column(name = "NOP_TXT_PASSWORD_FORMAT", length = 256)
	private String passwordFormat;

	@Column(name = "NOP_RID_REC_CREATE_USER", length = 25)
	private String createUserId;

	@Column(name = "NOP_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	private LocalDateTime createTimestamp;

	@Column(name = "NOP_CDE_REC_CREATE_COUNTRY", length = 2)
	private String createCountry;

	@Column(name = "NOP_CDE_REC_CREATE_LOCATION", length = 3)
	private String createLocation;

	@Column(name = "NOP_TXT_REC_CREATE_IP", length = 16)
	private String createIP;

	@Column(name = "NOP_RID_REC_UPDATE_USER", length = 25)
	private String updateUserId;

	@Column(name = "NOP_TSP_REC_UPDATE_TIMESTAMP")
	private LocalDateTime updateTimestamp;

	@Column(name = "NOP_CDE_REC_UPDATE_COUNTRY", length = 2)
	private String updateCountry;

	@Column(name = "NOP_CDE_REC_UPDATE_LOCATION", length = 3)
	private String updateLocation;

	@Column(name = "NOP_TXT_REC_UPDATE_IP", length = 16)
	private String updateIP;

	@Override
	public void update(NoticePassword source) {

		this.noticePasswordCode = source.getNoticePasswordCode();
		this.noticePasswordName = source.getNoticePasswordName();
		this.noticePasswordDescription = source.getNoticePasswordDescription();
		this.isActive = source.getIsActive();
		this.passwordFormat = source.getPasswordFormat();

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
		return this.getNoticePasswordRid();
	}

	@Override
	public NoticePassword createNewInstance() {
		NoticePassword newInstance = new NoticePassword();
		String rid = UniqueIDGenerator.generateID("001", this.getBusObjectCode());
		newInstance.setNoticePasswordRid(rid);
		newInstance.update(this);
		return newInstance;
	}

}
