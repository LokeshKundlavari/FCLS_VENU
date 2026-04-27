//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : StepOutputCategory				          //
//     Company                          : FINEXCORE Software Solutions                //
//     Written by                       : Aravindu		                              //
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
@Table(name = "TLS_STEP_OUTPUT_CATEGORIES")
public class StepOutputCategory implements Serializable, GenericEntity<StepOutputCategory> {

	private static final long serialVersionUID = -2400117251746294337L;

	@Transient
	private String busObjectCode = "SOC";

	@Id
	@Column(name = "SOC_RID_STEP_OUTPUT_CATEGORY", length = 25)
	private String stepOutputCategoryRid;

	@Column(name = "SOC_CDE_OUTPUT_CATEGORY", length = 10)
	private String outputCategoryCode;

	@Column(name = "SOC_NME_OUTPUT_CATEGORY", length = 256)
	private String outputCategoryName;

	@Column(name = "SOC_DSC_OUTPUT_CATEGORY", length = 1024)
	private String outputCategoryDescription;

	@Column(name = "SOC_RID_REC_CREATE_USER", length = 25)
	private String createUserId;

	@Column(name = "SOC_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	private LocalDateTime createTimestamp;

	@Column(name = "SOC_CDE_REC_CREATE_COUNTRY", length = 2)
	private String createCountry;

	@Column(name = "SOC_CDE_REC_CREATE_LOCATION", length = 3)
	private String createLocation;

	@Column(name = "SOC_TXT_REC_CREATE_IP", length = 16)
	private String createIP;

	@Column(name = "SOC_RID_REC_UPDATE_USER", length = 25)
	private String updateUserId;

	@Column(name = "SOC_TSP_REC_UPDATE_TIMESTAMP")
	private LocalDateTime updateTimestamp;

	@Column(name = "SOC_CDE_REC_UPDATE_COUNTRY", length = 2)
	private String updateCountry;

	@Column(name = "SOC_CDE_REC_UPDATE_LOCATION", length = 3)
	private String updateLocation;

	@Column(name = "SOC_TXT_REC_UPDATE_IP", length = 16)
	private String updateIP;

	@Override
	public void update(StepOutputCategory source) {
		this.outputCategoryCode = source.outputCategoryCode;
		this.outputCategoryName = source.outputCategoryName;
		this.outputCategoryDescription = source.outputCategoryDescription;
		this.createUserId = source.createUserId;
		this.createTimestamp = source.createTimestamp;
		this.createCountry = source.createCountry;
		this.createLocation = source.createLocation;
		this.createIP = source.createIP;
		this.updateUserId = source.updateUserId;
		this.updateTimestamp = source.updateTimestamp;
		this.updateCountry = source.updateCountry;
		this.updateLocation = source.updateLocation;
		this.updateIP = source.updateIP;
	}

	@JsonIgnore
	@Override
	public String getId() {
		return this.getStepOutputCategoryRid();
	}

	@Override
	public StepOutputCategory createNewInstance() {
		StepOutputCategory newInstance = new StepOutputCategory();
		String rid = UniqueIDGenerator.generateID("001", this.getBusObjectCode());
		newInstance.setStepOutputCategoryRid(rid);
		newInstance.update(this);
		return newInstance;
	}

}
