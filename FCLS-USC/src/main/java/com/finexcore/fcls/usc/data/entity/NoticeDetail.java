//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : NoticeDetail						          //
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
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.Data;

@Data
@Entity
@Table(name = "TLS_NOTICE_DETAILS")
public class NoticeDetail implements Serializable, GenericEntity<NoticeDetail> {

	private static final long serialVersionUID = 3565084425247208547L;

	@Transient
	private String busObjectCode = "NOD";

	@Id
	@Column(name = "NOD_RID_NOTICE_DETAILS", length = 25)
	private String noticeDetailRid;

	@Column(name = "NOD_RID_NOTICE_HEADER", length = 25)
	private String noticeHeaderRid;

	@Lob
	@Column(name = "NOD_TXT_NOTICE_HTML")
	private String noticeHtml;

	@Column(name = "NOD_CDE_VERSION", length = 10)
	private String noticeVersion;

	@Column(name = "NOD_IND_BASE_VERSION", length = 1)
	private String isBaseVersion;

	@Column(name = "NOD_IND_FINAL_VERSION", length = 1)
	private String isFinalVersion;

	@Column(name = "NOD_IND_WAIVED_VERSION", length = 1)
	private String isWaivedVersion;

	@Column(name = "NOD_RID_REC_CREATE_USER", length = 25)
	private String createUserId;

	@Column(name = "NOD_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	private LocalDateTime createTimestamp;

	@Column(name = "NOD_CDE_REC_CREATE_COUNTRY", length = 2)
	private String createCountry;

	@Column(name = "NOD_CDE_REC_CREATE_LOCATION", length = 3)
	private String createLocation;

	@Column(name = "NOD_TXT_REC_CREATE_IP", length = 16)
	private String createIP;

	@Column(name = "NOD_RID_REC_UPDATE_USER", length = 25)
	private String updateUserId;

	@Column(name = "NOD_TSP_REC_UPDATE_TIMESTAMP")
	private LocalDateTime updateTimestamp;

	@Column(name = "NOD_CDE_REC_UPDATE_COUNTRY", length = 2)
	private String updateCountry;

	@Column(name = "NOD_CDE_REC_UPDATE_LOCATION", length = 3)
	private String updateLocation;

	@Column(name = "NOD_TXT_REC_UPDATE_IP", length = 16)
	private String updateIP;

	@Override
	public void update(NoticeDetail source) {

		this.noticeHeaderRid = source.getNoticeHeaderRid();
		this.noticeHtml = source.getNoticeHtml();
		this.noticeVersion = source.getNoticeVersion();
		this.isBaseVersion = source.getIsBaseVersion();
		this.isFinalVersion = source.getIsFinalVersion();
		this.isWaivedVersion = source.getIsWaivedVersion();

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
		return this.getNoticeDetailRid();
	}

	@Override
	public NoticeDetail createNewInstance() {
		NoticeDetail newInstance = new NoticeDetail();
		String rid = UniqueIDGenerator.generateID("001", this.getBusObjectCode());
		newInstance.setNoticeDetailRid(rid);
		newInstance.update(this);
		return newInstance;
	}

}
