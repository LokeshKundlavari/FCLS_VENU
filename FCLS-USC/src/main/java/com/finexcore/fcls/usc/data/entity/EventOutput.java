//************************************************************************************//
//                                                                                    //
//     Program/Class/Routine Name       : EventOutput						          //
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
@Table(name = "TLS_EVENT_OUTPUTS")
public class EventOutput implements Serializable, GenericEntity<EventOutput> {

	private static final long serialVersionUID = -1758250645509130816L;

	@Transient
	private String busObjectCode = "EHO";

	@Id
	@Column(name = "EHO_RID_EVENT_HEADER_OUTPUT", length = 25)
	private String eventOutputRid;

	@Column(name = "EHO_RID_EVENT_HEADER", length = 25)
	private String eventHeaderRid;

	@Column(name = "EHO_RID_OUTPUT_CATEGORY", length = 25)
	private String outputCategoryRid;

	@Column(name = "EHO_RID_OUTPUT", length = 25)
	private String outputRid;

	@Column(name = "EHO_RID_WORKFLOW_STEP", length = 25)
	private String workflowStepRid;

	@Column(name = "EHO_IND_WAIVED_OUTPUT", length = 1)
	private String isWaivedOutput;

	@Column(name = "EHO_IND_CARRY_FORWARD", length = 1)
	private String isCarryForward;

	@Column(name = "EHO_RID_REC_CREATE_USER", length = 25)
	private String createUserId;

	@Column(name = "EHO_TSP_REC_CREATE_TIMESTAMP")
	@CreationTimestamp
	private LocalDateTime createTimestamp;

	@Column(name = "EHO_CDE_REC_CREATE_COUNTRY", length = 2)
	private String createCountry;

	@Column(name = "EHO_CDE_REC_CREATE_LOCATION", length = 3)
	private String createLocation;

	@Column(name = "EHO_TXT_REC_CREATE_IP", length = 16)
	private String createIP;

	@Column(name = "EHO_RID_REC_UPDATE_USER", length = 25)
	private String updateUserId;

	@Column(name = "EHO_TSP_REC_UPDATE_TIMESTAMP")
	private LocalDateTime updateTimestamp;

	@Column(name = "EHO_CDE_REC_UPDATE_COUNTRY", length = 2)
	private String updateCountry;

	@Column(name = "EHO_CDE_REC_UPDATE_LOCATION", length = 3)
	private String updateLocation;

	@Column(name = "EHO_TXT_REC_UPDATE_IP", length = 16)
	private String updateIP;

	@Override
	public void update(EventOutput source) {

		this.eventHeaderRid = source.getEventHeaderRid();
		this.outputCategoryRid = source.getOutputCategoryRid();
		this.outputRid = source.getOutputRid();
		this.workflowStepRid = source.getWorkflowStepRid();
		this.isWaivedOutput = source.getIsWaivedOutput();
		this.isCarryForward = source.getIsCarryForward();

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
		return this.getEventOutputRid();
	}

	@Override
	public EventOutput createNewInstance() {
		EventOutput newInstance = new EventOutput();
		String rid = UniqueIDGenerator.generateID("001", this.getBusObjectCode());
		newInstance.setEventOutputRid(rid);
		newInstance.update(this);
		return newInstance;
	}

}
