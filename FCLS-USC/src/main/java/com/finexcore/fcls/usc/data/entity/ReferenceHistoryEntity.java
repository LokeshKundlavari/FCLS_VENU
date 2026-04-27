//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : ReferenceHistoryEntity					  //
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
@Table(name = "TLS_REFERENCE_HISTORY")
public class ReferenceHistoryEntity implements Serializable, GenericEntity<ReferenceHistoryEntity> {
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1765288185309380733L;
	
	@Id
	@Column(name = "REH_RID_REF_HISTORY", length = 25)
	private String ridReferenceHistory;

	@Column(name = "REH_RID_REFERENCE", length = 25)
	private String ridReference;

	@Column(name = "REH_TXT_REFERENCE", length = 36)
	private String referenceNumber;
	
	@Column(name = "REH_NUM_SEQUENCE_NUMBER", length = 10)
	private int sequenceNumber;

	@Column(name = "REH_IND_REF_USED", length = 100)
	private String isUsed;

	@Column(name = "REH_RID_REC_CREATE_USER", length = 25)
	private String createUserId;

	@Column(name = "REH_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	private LocalDateTime createTimestamp;

	@Column(name = "REH_CDE_REC_CREATE_COUNTRY", length = 2)
	private String createCountry;

	@Column(name = "REH_CDE_REC_CREATE_LOCATION", length = 3)
	private String createLocation;

	@Column(name = "REH_TXT_REC_CREATE_IP", length = 16)
	private String createIP;

	@Column(name = "REH_RID_REC_UPDATE_USER", length = 25)
	private String updateUserId;

	@Column(name = "REH_TSP_REC_UPDATE_TIMESTAMP")
	private LocalDateTime updateTimestamp;

	@Column(name = "REH_CDE_REC_UPDATE_COUNTRY", length = 2)
	private String updateCountry;

	@Column(name = "REH_CDE_REC_UPDATE_LOCATION", length = 3)
	private String updateLocation;

	@Column(name = "REH_TXT_REC_UPDATE_IP", length = 16)
	private String updateIP;

	

	@Override
	public void update(ReferenceHistoryEntity source) {
		// TODO Auto-generated method stub
		this.ridReference = source.getRidReference();
		this.referenceNumber = source.getReferenceNumber();
		this.sequenceNumber = source.getSequenceNumber();
		this.isUsed = source.getIsUsed();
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
		return this.getRidReference();
	}

	@Override
	public ReferenceHistoryEntity createNewInstance() {
		ReferenceHistoryEntity newInstance = new ReferenceHistoryEntity();
		String rid = UniqueIDGenerator.generateID("001", "REH");
		newInstance.setRidReferenceHistory(rid);
		newInstance.update(this);
		return newInstance;
	}

}
