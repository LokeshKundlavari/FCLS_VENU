//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : ReferenceFormatEntity						  //
//     Company                          : FINEXCORE Software Solutions                //
//     Written by                       : Lakshit Sharma                 		      //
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
import lombok.Data;

@Entity
@Data
@Table(name = "TLS_REFERENCE_FORMAT")
public class ReferenceFormatEntity implements Serializable, GenericEntity<ReferenceFormatEntity>  {/**
	 * 
	 */
	private static final long serialVersionUID = -4221780330685230232L;
	
	@Id
	@Column(name = "REF_RID_REFERENCE", length = 25)
	private String ridReferenceFormat;

	@Column(name = "REF_RID_MODULE", length = 25)
	private String ridModule;

	@Column(name = "REF_RID_SUBMODULE", length = 25)
	private String ridSubModule;

	@Column(name = "REF_RID_CONFIGURATION", length = 25)
	private String ridConfiguration;
	
	@Column(name = "REF_CDE_REFERENCE", length = 10)
	private String codeReference;
	
	@Column(name = "REF_NME_REFERENCE", length = 256)
	private String nameReference;
	
	@Column(name = "REF_DSC_REFERENCE", length = 1024)
	private String descReference;


	@Column(name = "REF_CDE_REF_TYPE", length = 10)
	private String referenceType;

	@Column(name = "REF_IND_ACTIVE", length = 1)
	private String active;

	@Column(name = "REF_TXT_REFERENCE_FORMAT", length = 1024)
	private String referenceFormat;

	@Column(name = "REF_NUM_SEQUENCE_START", length = 10)
	private String startingSequence;

	@Column(name = "REF_NUM_SEQUENCE_MAX", length = 102)
	private String endingSequence;

	@Column(name = "REF_NUM_SEQUENCE_INCREMENT", length = 10)
	private int increamentSequence;

	@Column(name = "REF_NUM_WARN_BEFORE", length = 10)
	private String warningBefore;

	@Column(name = "REF_IND_DEFAULT", length = 1)
	private String isDefault;
	
	@Column(name = "REF_TXT_CONDITION_PAYLOAD", length = 1)
	private String conditionPayload;

	@Column(name = "REF_CDE_MAIN_STATUS")
	private String mainStatus;

	@Column(name = "REF_CDE_SUB_STATUS")
	private String subStatus;

	@Column(name = "REF_RID_REC_CREATE_USER", length = 25)
	private String createUserId;

	@Column(name = "REF_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	private LocalDateTime createTimestamp;

	@Column(name = "REF_CDE_REC_CREATE_COUNTRY", length = 2)
	private String createCountry;

	@Column(name = "REF_CDE_REC_CREATE_LOCATION", length = 3)
	private String createLocation;

	@Column(name = "REF_TXT_REC_CREATE_IP", length = 16)
	private String createIP;

	@Column(name = "REF_RID_REC_UPDATE_USER", length = 25)
	private String updateUserId;

	@Column(name = "REF_TSP_REC_UPDATE_TIMESTAMP")
	private LocalDateTime updateTimestamp;

	@Column(name = "REF_CDE_REC_UPDATE_COUNTRY", length = 2)
	private String updateCountry;

	@Column(name = "REF_CDE_REC_UPDATE_LOCATION", length = 3)
	private String updateLocation;

	@Column(name = "REF_TXT_REC_UPDATE_IP", length = 16)
	private String updateIP;

	@Override
	public void update(ReferenceFormatEntity source) {
		// TODO Auto-generated method stub
		this.ridModule = source.getRidModule();
		this.ridSubModule = source.getRidSubModule();
		this.ridConfiguration = source.getRidConfiguration();
		this.codeReference = source.getCodeReference();
		this.nameReference = source.getNameReference();
		this.descReference = source.getDescReference();
		this.referenceType = source.getReferenceType();
		this.referenceFormat = source.getReferenceFormat();
		this.startingSequence = source.getStartingSequence();
		this.endingSequence = source.getEndingSequence();
		this.warningBefore = source.getWarningBefore();
		this.increamentSequence = source.getIncreamentSequence();
		this.isDefault = source.getIsDefault();
		this.active  =source.getActive();
		this.conditionPayload = source.getConditionPayload();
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
		// TODO Auto-generated method stub
		return this.getRidReferenceFormat();
	}

	@Override
	public ReferenceFormatEntity createNewInstance() {
		// TODO Auto-generated method stub
		ReferenceFormatEntity newInstance = new ReferenceFormatEntity();
		String rid = UniqueIDGenerator.generateID("001", "REF");
		newInstance.setRidReferenceFormat(rid);
		newInstance.update(this);
		return newInstance;
	}

}
