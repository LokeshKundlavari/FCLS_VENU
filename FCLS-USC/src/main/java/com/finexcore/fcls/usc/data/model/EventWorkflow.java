/**
 * 
 */
package com.finexcore.fcls.usc.data.model;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Id;
import lombok.Data;

/**
 * 
 */
//@Entity
@Data
//@Table(schema = "fcls", name = "TLS_EVENT_WORKFLOW")
public class EventWorkflow implements Serializable, GenericEntity<EventWorkflow> {

	/**
	 * 
	 */
	private static final long serialVersionUID = 5889353878410162807L;
	@Id
	@Column(name = "EVW_RID_EVENT_WORKFLOW", length = 20)
	private String eventWorkflowRid;

	@Column(name = "EVW_RID_EVENT", length = 20)
	private String eventRid;

	@Column(name = "EVW_RID_OBJECT", length = 20)
	private String objectRid;

	@Column(name = "EVW_CDE_STATUS", length = 5)
	private String status;

	@Column(name = "EVW_CDE_STEP_STATUS", length = 5)
	private String stepStatus;

	@Override
	public void update(EventWorkflow source) {
		this.eventWorkflowRid = source.getEventWorkflowRid();
		this.eventRid = source.getEventRid();
		this.objectRid = source.getObjectRid();
		this.status = source.getStatus();
		this.stepStatus = source.getStepStatus();
	}

	@JsonIgnore
	@Override
	public String getId() {
		return this.getEventWorkflowRid();
	}

	@Override
	public EventWorkflow createNewInstance() {
		EventWorkflow newInstance = new EventWorkflow();
		newInstance.update(this);
		return newInstance;
	}

}
