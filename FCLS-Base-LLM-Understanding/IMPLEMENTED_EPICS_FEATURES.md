# FCLS-Base Implemented Epics and Features

## 1) Scope
This file lists implemented epics and major features based on current controllers, services, entities, and utilities in this repository.

## 2) Epic summary
| Epic | Status | Core capabilities |
|---|---|---|
| Event Framework and Lifecycle | Implemented | Event initiation, step action, eligibility, cancel/abort/delete, event inquiry |
| Workflow Engine | Implemented | Step progression, approval/reject handling, workflow status projection |
| Rule Engine | Implemented | Rule definition/condition evaluation, datatype function/operator handling |
| Outcome and Output Engine | Implemented | Outcome identification, output generation/refresh, event output inquiry |
| Approval Matrix | Implemented | Sequential/non-sequential approval policy and rank-based eligibility |
| Auto-save and Draft Recovery | Implemented | Auto-save create/update, discard, resume detection in event flows |
| Reference and Field-Code Platform | Implemented | Field code metadata, data type function/operator resolution, reference generation |
| Messaging and Communication | Implemented | Event messages, notices, PDF/QR, email/sms/whatsapp/fax integration points |
| Configuration and Master Data | Implemented | Module/submodule/event setup, global parameters, labels, status/config masters |
| Security, Session, and Audit | Implemented | JWT filter, permission checks, session/user-context-driven actions |
| Multi-user Collaboration and Access Control | Implemented | User-scoped eligibility, role/rank approvals, data-access validation, session-linked actions |
| Generic CRUD and Utility APIs | Implemented | Shared generic controllers and reusable fetch/query endpoints |

## 3) Epic details

### 3.1) Event Framework and Lifecycle
Implemented features:
1. Initiate event lifecycle for business objects.
2. Execute event step actions with workflow bridge.
3. Eligibility checks before initiation/action.
4. Event data inquiry for integration and UI use.
5. Cancel eligibility and cancel event.
6. Abort and delete event lifecycle operations.
7. Submodule/business object data retrieval for external callers.

Primary APIs/classes:
1. `EventFrameworkController` (`/event/v2/*`)
2. `EventFrameworkServiceImpl`
3. `EventFrameworkUtils`
4. `EventDriverController`, `EventDriverServiceImpl`

### 3.2) Workflow Engine
Implemented features:
1. Workflow action processing (`approve`, `reject`, auto-complete paths).
2. Workflow status inquiry with step/action projections.
3. Dynamic workflow initialization and active workflow binding.
4. Step progression with pending/approved/rejected action history.
5. User eligibility checks for step actions.

Primary APIs/classes:
1. `WorkflowEngineController`
2. `WorkflowEngineServiceImpl`
3. `WorkflowsController`, `WorkflowsServiceImpl`
4. Entities: `Workflows`, `WorkflowSteps`, `EventWorkflowDetails`, `EventStepAction`

### 3.3) Rule Engine
Implemented features:
1. Rule definition and condition evaluation.
2. Condition expression composition using logical operators.
3. Datatype-aware evaluation (string, number, date, list, timestamp).
4. Function and operator compatibility by datatype.
5. Output attribute mapping for satisfied rules.

Primary APIs/classes:
1. `RuleDefinitionController`, `RuleDefinitionNewController`
2. `RuleEngineServiceImpl`
3. Entities: `RuleDefinitionNew`, `RuleConditionNew`, `RuleOutputAttribute`
4. Evaluators: `NumberFunctionEvaluator`, `StringFunctionEvaluator`, `DateFunctionEvaluator`, `ListFunctionEvaluator`, `TimestampFunctionEvaluator`

### 3.4) Outcome and Output Engine
Implemented features:
1. Outcome identification during workflow progression.
2. Output generation/refresh for event and step context.
3. Output retrieval for object/event tracking.
4. Notice header/detail creation and communication linkage.

Primary APIs/classes:
1. `OutcomeController`, `OutcomeCategoryController`
2. `OutputController`, `OutputEngineController`
3. `OutcomeServiceImpl`, `OutputServiceImpl`, `OutputEngineServiceImpl`
4. Entities: `EventOutput`, `NoticeHeader`, `NoticeDetail`

### 3.5) Approval Matrix
Implemented features:
1. Approval matrix definition per workflow step.
2. Approver rank/sequence configuration.
3. Sequential and non-sequential approval handling.
4. Creator/processor approval policy enforcement.

Primary APIs/classes:
1. `ApprovalMatrixController`, `ApproverRanksController`
2. `ApprovalMatrixServiceImpl`, `ApproverRanksServiceImpl`
3. Entities: `ApprovalMatrix`, `ApproverRanks`

### 3.6) Auto-save and Draft Recovery
Implemented features:
1. Auto-save create/update for in-progress payloads.
2. Auto-save discard by event header.
3. Event flow checks for existing auto-saved drafts.
4. Cleanup of auto-saved data on terminal transitions.

Primary APIs/classes:
1. `AutoSaveDataController` (`/autoSaveData/create`, `/autoSaveData/discard`)
2. `AutoSaveDataServiceImpl`
3. `AutoSaveDataRepository`
4. `CommonUtils.autoSaveBeforeAction`, `EventFrameworkUtils.autoSaveBeforeAction`

### 3.7) Reference and Field-Code Platform
Implemented features:
1. Field code metadata management and lookup.
2. List vs non-list field type resolution via hierarchy.
3. Datatype function/operator listing based on field code.
4. Event reference generation and formatting support.

Primary APIs/classes:
1. `FieldCodeController`, `DataTypeFunctionController`, `DataTypeOperatorController`, `ReferenceFormatController`
2. `FieldCodeServiceImpl`, `FieldCodeEntityServiceImpl`
3. `DataTypeFunctionServiceImpl`, `DataTypeOperatorServiceImpl`
4. `GenerateReferenceServiceImpl`

### 3.8) Messaging and Communication
Implemented features:
1. Event message lifecycle and acknowledgement gating.
2. Template and notice setup.
3. PDF and QR generation endpoints.
4. Communication channel services (email/sms/whatsapp/fax).

Primary APIs/classes:
1. `EventMessagesController`, `MessageController`, `NoticeTempController`, `NoticeSubTempController`
2. `PDFGenController`, `QRCodeController`, `WhatsAppController`
3. `MessageServiceImpl`, `EmailServiceImpl`, `SmsServiceImpl`, `WhatsAppServiceImpl`

### 3.9) Configuration and Master Data
Implemented features:
1. Module/submodule/event/step setup.
2. Global parameter and constant data management.
3. Status and application parameter maintenance.
4. Label dictionary and metadata support.
5. Domain masters (account type, calendar type, prefixes, template categories/types).

Primary APIs/classes:
1. `ModuleController`, `SubModuleController`, `EventsController`, `EventStepsController`, `StepsController`, `WorkflowStepController`
2. `GlobalParameterController`, `ConstantDataController`, `StatusController`, `ApplicationParametersController`
3. `LabelDictionaryController`, `AccountTypeController`, `CalendarTypeController`, `UserPrefixController`, `TempCategoryController`, `TempTypeController`

### 3.10) Security, Session, and Audit
Implemented features:
1. JWT request filtering and security configuration.
2. Permission-key based endpoint access checks.
3. User/session context usage in service orchestration.
4. Audited service operations and audit field propagation.

Primary APIs/classes:
1. `SecurityConfig`, `JwtAuthenticationFilter`, `IpLocationAuditFilter`
2. `UserContextHolder`, `@PreAuthorize` usage in controllers
3. `@Audited` usage in service implementations

### 3.11) Multi-user Collaboration and Access Control
Implemented features:
1. User-context-aware business actions (create/process/approve/reject).
2. Data-access management checks against user-entity associations.
3. Role/rank-based approval eligibility per workflow step.
4. User-scoped auto-save draft behavior and resume handling.
5. Session-aware tracking for in-flight actions.

Primary APIs/classes:
1. `EventFrameworkUtils.validateDataAccessManagement(...)`
2. `WorkflowEngineServiceImpl` eligibility methods (`checkUserEligibilityForAction`, `getEligibleApprovalCount`)
3. `ApprovalMatrixServiceImpl`, `ApproverRanksServiceImpl`
4. `UserContextHolder`, `UserEntityAssocView`-based validations
5. `AutoSaveDataRepository` user/event scoped queries

### 3.12) Generic CRUD and Utility APIs
Implemented features:
1. Generic CRUD endpoint patterns for common entities.
2. Shared fetch APIs and reusable utility service methods.
3. Common response wrapper handling (`ResponseDTO`, status messages, validation errors).

Primary APIs/classes:
1. `GenericController`, `CommonFetchController`
2. `CommonFetchServiceImpl`, `CommonUtils`

## 4) Notes for planning
1. This list represents implemented platform capabilities, not a release roadmap.
2. Some features are framework-level and reused across many modules; changes should be impact-assessed end-to-end.
3. For release tracking, map each epic above to tickets/sprints in your project management tool.

## 5) Business logic by epic

### 5.1) Event Framework and Lifecycle
1. Trigger: Client calls event APIs (`initiateEvent`, `eventStepAction`, eligibility/cancel/abort/delete).
2. Core logic:
   - validate mandatory references (module/submodule/event/business object/header).
   - resolve business-object context and data-access permissions.
   - enforce event constraints (initial/amend/reversal, group/multiple-event rules).
   - orchestrate event header/details/messages updates.
   - call workflow/output bridges when state must progress.
3. Output:
   - `ResponseDTO` with status/message payload.
   - persisted event state and history records.

### 5.2) Workflow Engine
1. Trigger: Workflow action/status API or event framework step-action bridge.
2. Core logic:
   - load active workflow for event header (or initialize if required).
   - identify current pending step from action history.
   - validate actor eligibility and approval counts.
   - process approve/reject/auto-complete branches.
   - write `EventStepAction` history and next pending step when applicable.
3. Output:
   - updated workflow step state (`PEND`/`APRVD`/`REJCD`).
   - workflow status projection for UI/integration.

### 5.3) Rule Engine
1. Trigger: Rule evaluation requested by workflow/output/outcome flows.
2. Core logic:
   - load rule definition and its conditions.
   - resolve left/right operands from field codes, specific values, or payload context.
   - apply functions and datatype-specific operator evaluators.
   - combine condition results with logical operators (`AND`/`OR`) into final boolean.
3. Output:
   - pass/fail decision per rule.
   - derived rule output attributes for downstream processing.

### 5.4) Outcome and Output Engine
1. Trigger: Step progression or explicit output APIs (`identify`, `generate`, `refresh`).
2. Core logic:
   - determine applicable outcomes/outputs for current event step.
   - rerun decision rules for selected output categories/types.
   - prune or regenerate downstream outputs after step changes.
   - persist output and notice communication structures.
3. Output:
   - `EventOutput` records and linked notice/communication entries.
   - output status summary in response.

### 5.5) Approval Matrix
1. Trigger: Workflow approval step evaluation during action processing.
2. Core logic:
   - load matrix by workflow step.
   - evaluate creator/processor restrictions.
   - evaluate rank-based eligibility and sequence windows.
   - compare approvals completed vs `noOfApprovers`.
3. Output:
   - decision: user eligible or not.
   - decision: step can move next or remain pending.

### 5.6) Auto-save and Draft Recovery
1. Trigger: Auto-save API call or framework helper invocation before action transitions.
2. Core logic:
   - lookup existing draft by event header (fallback by user+event when object is null).
   - update existing payload/session metadata or create new draft row.
   - compare saved payload with current payload in inquiry/eligibility flows.
   - delete auto-save on discard or terminal lifecycle outcomes.
3. Output:
   - durable draft payload in `TLS_AUTO_SAVE_DATA`.
   - resume indicators/flags returned in eligibility/inquiry responses.

### 5.7) Reference and Field-Code Platform
1. Trigger: Rule validation/evaluation, function/operator discovery, reference generation.
2. Core logic:
   - resolve field metadata by RID and hierarchy.
   - derive effective datatype and list/non-list behavior.
   - filter valid functions/operators by datatype compatibility.
   - build references using configured format conditions and field values.
3. Output:
   - validated field-code-aware rule definitions.
   - generated identifiers/references and typed operand values.

### 5.8) Messaging and Communication
1. Trigger: Validation/business events, output generation, communication dispatch flows.
2. Core logic:
   - create/update event messages and message history.
   - enforce acknowledgement/read gates for progression.
   - resolve notice templates and channel-specific communication details.
   - generate artifacts (PDF/QR) where required.
3. Output:
   - message lists in response payloads.
   - notice/communication records for downstream delivery.

### 5.9) Configuration and Master Data
1. Trigger: Admin/config APIs for platform and domain setup.
2. Core logic:
   - validate entity uniqueness and reference integrity.
   - maintain active/inactive status codes and metadata consistency.
   - expose lookup/master datasets for runtime and UI use.
3. Output:
   - persisted configuration entities.
   - stable reference data consumed by event/rule/workflow engines.

### 5.10) Security, Session, and Audit
1. Trigger: Every inbound request through security filters and protected controllers.
2. Core logic:
   - parse/validate JWT and populate user context.
   - enforce permission keys on endpoint methods.
   - stamp audit fields for create/update actions.
3. Output:
   - authorized request context for services.
   - auditable data mutation trail.

### 5.11) Multi-user Collaboration and Access Control
1. Trigger: Any request where multiple actors can operate on the same business event/object.
2. Core logic:
   - load active user context from token/session.
   - validate endpoint permission and data-access scope for that user.
   - enforce role/rank eligibility when action is approval-driven.
   - preserve user-specific drafts (auto-save) and resolve resume ownership.
   - block actions when actor is not eligible for current event/step state.
3. Output:
   - user-scoped action authorization decision.
   - controlled state transitions with traceable acting user identity.

### 5.12) Generic CRUD and Utility APIs
1. Trigger: Generic endpoints and shared service utility calls.
2. Core logic:
   - parse generic payloads and apply common validations.
   - standardize success/failure message building.
   - execute repository operations through shared helper patterns.
3. Output:
   - consistent response structure across modules.
   - reduced duplicate code for repeated patterns.
