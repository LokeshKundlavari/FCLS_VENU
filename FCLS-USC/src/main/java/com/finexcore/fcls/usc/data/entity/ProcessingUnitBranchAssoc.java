//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : ProcessingUnitBranchAssoc					  //
//     Company                          : FINEXCORE Software Solutions                //
//     Written by                       : Raudha Ahmed                 		          //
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
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.Data;

@Entity
@Data
@Table(name = "TLS_PROC_BRANCH_ASSOC")
public class ProcessingUnitBranchAssoc implements Serializable, GenericEntity<ProcessingUnitBranchAssoc> {

	private static final long serialVersionUID = 1949348461234567809L;

	@Transient
	private String busObjectCode = "PBA";
	
	
	@Id
	@Column(name = "PBA_RID_PROCESSING_BRANCH", length = 25)
	private String processingBranchRid;

	@JoinColumn(name = "PBA_RID_PROCESSING_UNIT")
	@ManyToOne(fetch=FetchType.EAGER,targetEntity = ProcessingUnit.class)
	private ProcessingUnit processingUnitRid;
	
	@JoinColumn(name = "PBA_RID_BRANCH")
	@ManyToOne(fetch=FetchType.EAGER,targetEntity = Branch.class)
	private Branch branchRid;

	@Column(name = "PBA_RID_CONFIGURATION", length = 25)
	private String configurationRid;

	@Column(name = "PBA_IND_ACTIVE", length = 1)
	private String isActive;

	@Column(name = "PBA_RID_REC_CREATE_USER", length = 25)
	private String createUserId;

	@Column(name = "PBA_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	private LocalDateTime createTimestamp;

	@Column(name = "PBA_CDE_REC_CREATE_COUNTRY", length = 2)
	private String createCountry;

	@Column(name = "PBA_CDE_REC_CREATE_LOCATION", length = 3)
	private String createLocation;

	@Column(name = "PBA_TXT_REC_CREATE_IP", length = 16)
	private String createIP;

	@Column(name = "PBA_RID_REC_UPDATE_USER", length = 25)
	private String updateUserId;

	@Column(name = "PBA_TSP_REC_UPDATE_TIMESTAMP")
	private LocalDateTime updateTimestamp;

	@Column(name = "PBA_CDE_REC_UPDATE_COUNTRY", length = 2)
	private String updateCountry;

	@Column(name = "PBA_CDE_REC_UPDATE_LOCATION", length = 3)
	private String updateLocation;

	@Column(name = "PBA_TXT_REC_UPDATE_IP", length = 16)
	private String updateIP;

	@Override
	public void update(ProcessingUnitBranchAssoc source) {
		this.configurationRid = source.getConfigurationRid();
		this.branchRid = source.getBranchRid();
		this.processingUnitRid = source.getProcessingUnitRid();
		this.isActive= source.getIsActive();
		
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
		return this.getProcessingBranchRid();
	}

	@Override
	public ProcessingUnitBranchAssoc createNewInstance() {
		ProcessingUnitBranchAssoc newInstance = new ProcessingUnitBranchAssoc();
		String rid = UniqueIDGenerator.generateID("001", this.getBusObjectCode());
		newInstance.setProcessingBranchRid(rid);
		newInstance.update(this);
		return newInstance;
	}

}
