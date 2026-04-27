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
//@Table(schema = "fcls", name = "TLS_PARTY_EVENT")
public class PartyEvent implements Serializable, GenericEntity<PartyEvent> {

	/**
	 * 
	 */
	private static final long serialVersionUID = -5300817462974162707L;
	@Id
	@Column(name = "PTE_RID_EVENT", length = 20)
	private String partyEventRid;

	@Column(name = "PTE_RID_OBJECT", length = 20)
	private String partyObjectRid;

	@Column(name = "PAR_XID_PARTY", length = 20)
	private String partyExternalId;

	@Column(name = "PAR_IID_PARTY", length = 20)
	private String partyInternalId;

	@Column(name = "PAR_NME_SHORTNAME", length = 100)
	private String partyShortname;

	@Column(name = "PAR_NME_LONGNAME", length = 256)
	private String partyLongname;

	@Column(name = "PAR_CDE_BRANCH", length = 10)
	private String partyBranch;

	@Column(name = "PAR_CDE_DEPARTMENT", length = 10)
	private String partyDepartment;

	@Column(name = "PAR_CDE_SUB_DEPARTMENT", length = 10)
	private String partySubDepartment;

	@Column(name = "PAR_CDE_STATUS", length = 5)
	private String partyStatus;

	@Override
	public void update(PartyEvent source) {
		this.partyBranch = source.getPartyBranch();
		this.partyDepartment = source.getPartyDepartment();
		this.partyEventRid = source.getPartyEventRid();
		this.partyExternalId = source.getPartyExternalId();
		this.partyInternalId = source.getPartyInternalId();
		this.partyLongname = source.getPartyLongname();
		this.partyObjectRid = source.getPartyObjectRid();
		this.partyShortname = source.getPartyShortname();
		this.partyStatus = source.getPartyStatus();
		this.partySubDepartment = source.getPartySubDepartment();
	}

	@JsonIgnore
	@Override
	public String getId() {
		return this.getPartyEventRid();
	}

	@Override
	public PartyEvent createNewInstance() {
		PartyEvent newInstance = new PartyEvent();
		newInstance.update(this);
		return newInstance;
	}

}
