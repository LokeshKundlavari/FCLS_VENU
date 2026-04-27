# FCLS-Base Codebase Overview

## 1) What this project is
`fcls-base` is a Spring Boot service module for core platform capabilities (workflow, rules, outputs, communication, configuration, and common reference data).

It is part of a larger multi-module setup (inherits from `FCLS-superpom` in `pom.xml`).

## 2) High-level architecture
The code is organized in a layered monolith:

1. `web/` controllers
2. `service/` and `service/impl/` business logic
3. `repository/` Spring Data JPA repositories
4. `data/entity/` JPA entities and DB views
5. `data/model/` request/response DTOs
6. `config/` and `filter/` cross-cutting concerns (security, cache, mapping, thread pools, etc.)
7. `utils/` shared utility helpers and constants

Main application entry point:
- `src/main/java/com/finexcore/fcls/base/FclsBaseApplication.java`

## 3) Key package map

### `com.finexcore.fcls.base.web`
Contains REST endpoints. Most controllers delegate directly to a service method.

Examples:
- `WorkflowEngineController`
- `WorkflowsController`
- `RuleDefinitionController`
- `OutcomeController`
- `OutputController`

### `com.finexcore.fcls.base.service.impl`
Contains business flows.

Important classes:
- `WorkflowEngineServiceImpl` (workflow action/status engine)
- `WorkflowsServiceImpl` (workflow configuration lifecycle)
- `RuleEngineServiceImpl` (rule execution integration)
- `OutcomeServiceImpl` and `OutputServiceImpl`

### `com.finexcore.fcls.base.repository`
Spring Data repositories for entities and DB views (derived query methods + some custom queries).

### `com.finexcore.fcls.base.data.entity`
JPA entities + view entities. This project relies heavily on view-backed entities for read APIs.

### `com.finexcore.fcls.base.filter`
Security/session processing:
- `SecurityConfig`
- `JwtAuthenticationFilter`
- `IpLocationAuditFilter`

## 4) Workflow engine flow (important)
Primary file:
- `src/main/java/com/finexcore/fcls/base/service/impl/WorkflowEngineServiceImpl.java`

Primary APIs:
1. `workflowAction(Object)`:
   - validates input
   - resolves active workflow for event
   - initializes workflow if required
   - processes action path:
     - auto-complete
     - custom reject route
     - manual approve/reject

2. `workflowStatus(Object)`:
   - validates event header
   - fetches workflow status from workflow-action view data
   - returns per-step status + logs + approver eligibility

Supporting responsibilities in same class:
- current step progression (`processPendStep`)
- user eligibility checks (`checkUserEligibilityForAction`, `getEligibleApprovalCount`)
- reject-step validation (`validateRejectStep`)
- step-wise status projection (`updateWorkflowSteps`)

### 4.1) Workflow deep dive
Core entities involved in runtime workflow processing:
- `EventHeaderNew` or `EventHeader`: business event envelope
- `EventWorkflowDetails`: which workflow is active for an event header
- `WorkflowSteps`: configured steps in workflow definition
- `EventStepAction`: runtime step-action history (PEND/APRVD/REJCD, actor, timestamps)
- `WorkflowStepDetailsView` and `WorfklowActionDetailsView`: read-optimized views for status APIs

Runtime lifecycle in `WorkflowEngineServiceImpl`:
1. `workflowAction` validates request + event header.
2. Resolves active workflow (`EventWorkflowDetails`) by event header.
3. If no active workflow (or event is in initial step), calls `IdentifyAndInitializeWorkflow`.
4. Action execution path:
   - manual approve/reject
   - auto-complete progression
   - custom auto-reject step
5. `processPendStep` updates current `EventStepAction` and creates next PEND action row.
6. `outcomeService.identifyOutcomes(...)` is called during step progression to trigger downstream effects.

Key behavior assumptions:
- “Current step” is identified by latest PEND action.
- Approvals can be sequential or non-sequential depending on matrix config.
- Rejection can redirect to configured reject step.

### 4.2) Approval Matrix deep dive
Approval matrix controls who can approve at a workflow step and how many approvals are needed.

Primary model classes:
- `ApprovalMatrix`
- `ApproverRanks`

Primary repository:
- `ApprovalMatrixRepository`

Where it is enforced:
- `WorkflowEngineServiceImpl.checkUserEligibilityForAction(...)`
- `WorkflowEngineServiceImpl.getEligibleApprovalCount(...)`

Main fields interpreted by engine:
- `isSequentialApproval`
- `noOfApprovers`
- `isCreatorApprove`
- `isProcessorApprove`
- approver rank sequence from `ApproverRanks`

Decision logic summary:
1. Detect if current user has creator/processor role history for the event.
2. Load title/rank of user (`UsersEntity -> Title`).
3. Compute how many approvals are already completed on current step.
4. Sequential mode:
   - only current sequence band can approve (rank window check)
5. Non-sequential mode:
   - user can contribute multiple effective approvals depending on rank and remaining required approvals

### 4.3) Rule Engine deep dive
Primary class:
- `RuleEngineServiceImpl`

Goal:
- Evaluate rule definitions and produce outcome/output decisions based on event data + business object data + field codes.

Core flow (simplified):
1. Load `RuleDefinitionNew`.
2. Load its `RuleConditionNew` list.
3. Evaluate each condition (`evaluateRuleCondition(...)`).
4. Build boolean expression with AND/OR and evaluate via Spring SpEL parser.
5. For satisfied rules, fetch `RuleOutputAttribute` and map into engine output payload.

Data sources used by rule engine:
- Event header and event detail repositories
- field code repositories
- datatype function/operator repositories
- external business service provider (`EventBizServiceProvider`) for business object data

Important note:
- Rule Engine is a shared dependency for both workflow-driven decisions and output/outcome generation.

### 4.4) Outputs deep dive
Primary class:
- `OutputServiceImpl`

Goal:
- Identify, persist, and expose event outputs (notice, communication, and other channel outputs) for a given event + workflow step.

Entry points:
- `identifyOutputs(Object)`
- `generateOutput(Object)`
- `refreshOutputs(Object)`
- `fetchAllEventOutputsOfBusinessObject(...)` (via controller path)

High-level output flow:
1. Validate request/common fields.
2. Resolve event header and workflow step context.
3. If event already completed, return previously generated outputs.
4. Else:
   - reset or prune downstream outputs after current step
   - invoke rule engine for output categories/types
   - persist `EventOutput` records
   - populate notice/communication structures (`NoticeHeader`, `NoticeDetail`, attachments, delivery tracks)
5. Return output summary + identifiers.

Important integrations:
- `RuleEngineService` for decisioning
- communication repositories (email/sms/whatsapp/fax tracks)
- notice repositories for document output lifecycle

### 4.5) Field Codes and business logic deep dive
Field codes are the metadata bridge between raw business payloads and engine logic (rule/workflow/output/reference generation).

Core model and repositories:
1. `FieldCodeEntityN` (`TLS_FIELD_CODES_N`):
   - Stores attribute metadata (`attributeID`, `attributeName`, module/submodule/event linkage).
   - Supports hierarchy through `isParentRid` (parent field code).
2. `FieldCodeType`:
   - Classifies field code type (for example list vs non-list) and maps to `DataType`.
3. `FieldCodeEntityNRepository`:
   - Resolves datatype by field code (`findDataTypeByFieldCodeRid`).
   - Resolves hierarchy/type snapshot (`findFieldCodeInfo`).

Where field codes are used in business logic:
1. Rule evaluation (`RuleEngineServiceImpl`):
   - Rule conditions use left/right field-code references (`RuleConditionNew`).
   - Engine fetches datatype and applies datatype-specific evaluators (number/string/date/list/timestamp).
   - Operator/function applicability is constrained by datatype mappings.
2. Rule definition validation (`RuleDefinitionNewServiceImpl`):
   - Validates field code associations before persisting rule conditions.
   - Validates function/operator compatibility against resolved datatype.
3. Function/operator discovery APIs:
   - `DataTypeFunctionServiceImpl` and `DataTypeOperatorServiceImpl` accept `fieldCodeRid` and return allowed functions/operators.
   - Uses `FieldCodeEntityService.getListInfo(...)` to handle list vs non-list behavior.
4. Event framework reference generation (`EventFrameworkUtils.generateEventRef`):
   - Looks up special event reference field code by `attributeID`.
   - Uses reference generator service to build event reference value.

Hierarchy and list/non-list resolution:
1. `FieldCodeEntityServiceImpl.getListInfo(fieldCodeRid)` walks up parent chain (`isParentRid`).
2. If any node in chain is list type, result is `LST`; otherwise `NON-LST`.
3. Returned result includes effective datatype RID used by rule/function/operator services.

Practical implementation notes:
1. Most runtime lookups are RID-driven; incorrect or stale `fieldCodeRid` causes downstream rule/output failures.
2. Field codes are shared infrastructure across modules, so changes should be treated as platform-level change, not local feature change.
3. When introducing a new field code, validate:
   - field type and datatype mapping
   - parent hierarchy (if nested/list)
   - operator/function compatibility
   - any dependency in rule definitions, output logic, or reference formats.

## 5) Data and migration strategy
- Liquibase is enabled.
- Master changelog:
  - `src/main/resources/db/changelog/base-master.xml`
- Large SQL changelog set under:
  - `src/main/resources/db/changelog/`

## 6) Request/response style
- DTO wrappers:
  - `ResponseDTO`
  - `StatusRespDTO`
- Many endpoints accept raw `Object` request payloads and map internally to typed DTOs/entities.

## 7) Typical execution path for a workflow action
1. Controller receives request at `/workflow/workflowEngine`.
2. `WorkflowEngineController` delegates to `WorkflowEngineService`.
3. `WorkflowEngineServiceImpl.workflowAction` validates and fetches event/workflow context.
4. Eligibility + step transitions are evaluated.
5. Event step action history rows are written.
6. Outcome engine is triggered when step progression requires it.

## 7.1) Event Framework APIs for 3rd-party calls
Controller:
- `src/main/java/com/finexcore/fcls/base/driver/EventFrameworkController.java`

Base path:
- `/event/v2`

All endpoints are `POST` and return `ResponseDTO`.

| API | Purpose for 3rd-party integration |
|---|---|
| `/initiateEvent` | Start a new event lifecycle for a business object. Usually the first call. |
| `/eventStepAction` | Perform step-level action on an event and move workflow/event progression. |
| `/abortEvent` | Hard-stop an event that should not continue processing. |
| `/deleteEvent` | Delete an event record (typically admin/cleanup use case). |
| `/getEventData` | Fetch event-linked data for integration screens/services. |
| `/checkEventEligibility` | Validate if event initiation/action is allowed for current context. |
| `/getSubmoduleData` | Fetch submodule-specific metadata/config needed by external callers. |
| `/getBusinessObjectData` | Retrieve business object data used by event/rule/output processing. |
| `/getObjectEvents` | Inquire/list events for a specific business object (tracking/history). |
| `/cancelEligibility` | Check whether current event can be canceled. |
| `/cancelEvent` | Cancel an active event and apply cancellation lifecycle. |

Suggested external integration sequence:
1. `checkEventEligibility`
2. `initiateEvent`
3. `getBusinessObjectData` or `getEventData` (as needed)
4. `eventStepAction` (repeat while event progresses)
5. `cancelEligibility` + `cancelEvent` (if cancellation is required)
6. `getObjectEvents` (final tracking/audit retrieval)

### Sample JSON payload skeletons (Event Framework APIs)
Reusable association object:

```json
{
  "objectIDType": "RID",
  "objectID": "PLACEHOLDER_ID",
  "objectName": "Optional Name"
}
```

`POST /event/v2/initiateEvent`
```json
{
  "autoACKWarnings": "N",
  "submodule": { "objectIDType": "RID", "objectID": "SUBMODULE_RID" },
  "event": { "objectIDType": "RID", "objectID": "EVENT_RID" },
  "eventHeader": { "objectIDType": "RID", "objectID": "EVENT_HEADER_RID_OPTIONAL" },
  "businessObject": { "objectIDType": "RID", "objectID": "BUSINESS_OBJECT_RID" },
  "eventComments": "Initial event creation",
  "methodType": "SUBMIT",
  "content": {}
}
```

`POST /event/v2/eventStepAction`
```json
{
  "autoACKWarnings": "N",
  "eventHeader": { "objectIDType": "RID", "objectID": "EVENT_HEADER_RID" },
  "actionType": "APRVD",
  "stepActionComment": "Approved by integration user"
}
```

`POST /event/v2/abortEvent`
```json
{
  "eventHeader": { "objectIDType": "RID", "objectID": "EVENT_HEADER_RID" }
}
```

`POST /event/v2/deleteEvent`
```json
{
  "eventHeader": { "objectIDType": "RID", "objectID": "EVENT_HEADER_RID" }
}
```

`POST /event/v2/getEventData`
```json
{
  "objectIDType": "RID",
  "objectID": "EVENT_HEADER_RID_OR_ASSOCIATED_ID",
  "objectName": "Optional"
}
```

`POST /event/v2/checkEventEligibility`
```json
{
  "submodule": { "objectIDType": "RID", "objectID": "SUBMODULE_RID" },
  "event": { "objectIDType": "RID", "objectID": "EVENT_RID" },
  "eventHeader": { "objectIDType": "RID", "objectID": "EVENT_HEADER_RID_OPTIONAL" },
  "businessObject": { "objectIDType": "RID", "objectID": "BUSINESS_OBJECT_RID" },
  "businessObjectRid": "BUSINESS_OBJECT_RID"
}
```

`POST /event/v2/getSubmoduleData`
```json
{
  "submodule": { "objectIDType": "RID", "objectID": "SUBMODULE_RID" },
  "page": 0,
  "size": 20,
  "lstFilterConditions": [],
  "moduleRid": "MODULE_RID",
  "subModuleRid": "SUBMODULE_RID"
}
```

`POST /event/v2/getBusinessObjectData`
```json
{
  "submodule": { "objectIDType": "RID", "objectID": "SUBMODULE_RID" },
  "businessObject": { "objectIDType": "RID", "objectID": "BUSINESS_OBJECT_RID" }
}
```

`POST /event/v2/getObjectEvents`
```json
{
  "submodule": { "objectIDType": "RID", "objectID": "SUBMODULE_RID" },
  "businessObject": { "objectIDType": "RID", "objectID": "BUSINESS_OBJECT_RID" },
  "status": "PEND"
}
```

`POST /event/v2/cancelEligibility`
```json
{
  "eventHeader": { "objectIDType": "RID", "objectID": "EVENT_HEADER_RID" }
}
```

`POST /event/v2/cancelEvent`
```json
{
  "eventHeader": { "objectIDType": "RID", "objectID": "EVENT_HEADER_RID" }
}
```

Notes:
1. `objectIDType` is typically `RID` (or `CODE` where supported by API logic).
2. Most derived fields in DTOs are populated server-side and should not be sent by clients.
3. Use `methodType` as `SAVE`, `SUBMIT`, or `VALIDATE` for `initiateEvent` depending on integration flow.

### 7.2) Event Framework business logic map
Primary classes:
1. `EventFrameworkController`: API contract and authorization checks.
2. `EventFrameworkServiceImpl`: orchestration and transaction boundaries.
3. `EventFrameworkUtils`: shared business logic (validation, workflow/output hooks, message handling).
4. `EventBusinessService` implementations (via `EventBizServiceProvider`): submodule-specific behavior.

Separation of responsibilities:
1. Controller:
   - Accept request DTO
   - Enforce permission key (`@PreAuthorize`)
   - Delegate to service
2. Service:
   - Validate request
   - Orchestrate step sequence
   - Persist headers/details/messages
   - Trigger workflow/output integrations
3. Utils:
   - Reusable checks and enrichment
   - Data-access checks
   - Event message lifecycle
   - Workflow and output bridge calls

### 7.3) Core service flows (`EventFrameworkServiceImpl`)

`initiateEvent(CreateEventDTO)` high-level sequence:
1. Validate request (`validateInitiateEvent`).
2. Validate user/object data access (`eventFrameworkUtils.validateDataAccessManagement`).
3. Resolve current workflow step (`eventFrameworkUtils.updateCurrentStepDetails`).
4. Run custom validation via submodule service (`EventBusinessService`).
5. Invoke submodule-specific `initiateEvent`.
6. Persist/update event header + event details/history.
7. Handle event messages + acknowledgement gates.
8. Trigger outputs and workflow action path where applicable.

`eventStepAction(EventStepActionDTO)` high-level sequence:
1. Validate action payload (`validateEventStepAction`).
2. Resolve event header and current step context.
3. Apply action at event framework level.
4. Cascade to workflow action (approve/reject behavior).
5. Refresh messages/output status after transition.

`checkEventEligibility(EventEligibilityDTO)`:
1. Validate submodule/event/business object references.
2. Evaluate event configuration constraints:
   - group-event rules
   - multiple-event allowance
   - initial/amend/reversal conditions
3. Return eligibility with contextual flags for client UX.

`cancelEligibility / cancelEvent`:
1. Verify header and current status.
2. Ensure cancellation rules are satisfied.
3. Apply cancellation status transitions and persist.

`abortEvent / deleteEvent`:
1. Validate allowed status and control flags.
2. Update statuses or remove dependencies (`deleteDependenciesRecords`).
3. Return operation result with IDs/messages.

### 7.4) Permission keys used by Event Framework APIs
These are the permission identifiers used in `@PreAuthorize` checks:

| API | Permission key |
|---|---|
| `/initiateEvent` | `initEvt` |
| `/eventStepAction` | `evtStepAction` |
| `/abortEvent` | `abortEvt` |
| `/deleteEvent` | `delEvt` |
| `/getEventData` | `getEvtData` |
| `/checkEventEligibility` | `chkEvtEligibility` |
| `/getSubmoduleData` | `getSubModData` |
| `/getBusinessObjectData` | `getBOData` |
| `/getObjectEvents` | `inqEvtByObj` |
| `/cancelEligibility` | `cancelElig` |
| `/cancelEvent` | `cancelEvt` |

### 7.5) Event messages and acknowledgement behavior
Event Framework tracks validation/business messages and uses them to gate progression.

Key behaviors:
1. Messages may be regenerated/reset per action (`resetEventMessages`, message history generation).
2. Unacknowledged messages can block submit/progression (`checkMessageAcknowledgement`).
3. Message flow is not only validation output, it is part of workflow control.

Practical impact for 3rd-party clients:
1. Always inspect `ResponseDTO.statusResponse` and message list.
2. Do not assume `HTTP 200` means business success.
3. Include acknowledgement handling in UI/integration workflow where required.

### 7.6) Integration best practices for 3rd parties
1. Treat `eventHeader` RID as the primary correlation key after initiation.
2. Persist returned IDs in your integration layer for retries/reconciliation.
3. Send only required input fields; allow server to derive workflow/event metadata.
4. Implement idempotent retry strategy around network failures:
   - retry read APIs freely
   - retry state-changing APIs only with correlation checks (`getObjectEvents`, `getEventData`)
5. Call `checkEventEligibility` before `initiateEvent` for cleaner UX and fewer failed attempts.
6. For step operations, call `eventStepAction` only after reading latest event status to avoid stale actions.
7. Use permission-key alignment in upstream IAM design (section 7.4).

### 7.7) Common pitfalls
1. Calling `eventStepAction` with stale `eventHeader` state.
2. Ignoring event messages and assuming submission always advances.
3. Sending derived fields in payload (server may overwrite/ignore).
4. Skipping eligibility checks and handling failures late.
5. Treating cancel/abort/delete as interchangeable operations (they are different business actions).

### 7.8) Auto-save and its logic
Auto-save is used to preserve in-progress event payloads before final progression, so users/integrations can resume work safely.

Primary components:
1. Entity: `AutoSaveData` (`TLS_AUTO_SAVE_DATA`)
2. Repository: `AutoSaveDataRepository`
3. API controller: `AutoSaveDataController` (`/autoSaveData/create`, `/autoSaveData/discard`)
4. Core logic locations:
   - `AutoSaveDataServiceImpl`
   - `CommonUtils.autoSaveBeforeAction(...)`
   - `EventFrameworkUtils.autoSaveBeforeAction(...)`

Data captured in auto-save records:
1. Correlation: `eventHeaderRid`, `eventRid`, `objectRid`
2. Ownership: `userRid`, `sessionRid`
3. Payload: serialized JSON in `objectPayload`
4. Audit fields: create/update user and timestamp

Create/update behavior:
1. On auto-save create/update call, system tries lookup by `eventHeaderRid`.
2. If not found, fallback lookup by (`userRid`, `eventRid`, `objectRid is null`) is used.
3. If existing row found:
   - update payload, object RID, session, update audit fields.
4. If no row found:
   - create new auto-save row with generated RID and create audit fields.

Where it influences Event Framework flow:
1. During event initiation/action orchestration, helper methods update auto-save state before progression.
2. Eligibility/inquiry paths can detect auto-saved data and return resume indicators.
3. Cancel-eligibility responses can include auto-save existence flags.

Discard/cleanup behavior:
1. `POST /autoSaveData/discard` validates `eventHeaderRid` and deletes corresponding auto-save row.
2. Auto-save rows are also deleted by core flows after successful terminal transitions (for example completion/abort/delete paths) via `deleteAutoSavedData(...)`.
3. Utility cleanup methods remove stale autosaves for same event/object context where required.

Integration guidance:
1. Treat auto-save as draft state, not as committed business state.
2. Use `eventHeaderRid` as the primary key for resume/discard operations.
3. When resuming, always re-fetch latest event status before sending next `eventStepAction`.

## 8) Entity relationship map (core runtime)
This is a logical map (not full physical ERD) of the key Event Framework + Workflow + Approval + Output entities.

### 8.1) Event core
1. `EventHeaderNew` (`TLS_EVENT_HEADER`):
   - One row per event instance.
   - Holds event/submodule/business-object/status references.
   - Primary correlation ID for most APIs (`eventHeaderRid`).
2. `EventDetails` (`TLS_EVENT_DETAILS`):
   - Payload/details snapshot for an event.
   - Usually one current row per `eventHeaderRid`, with history in event details history table.
3. `EventStepAction` (`TLS_WORKFLOW_STEP_ACTION`):
   - Runtime step-action history for event workflow execution.
   - Multiple rows per `eventHeaderRid`; one active `PEND` row represents current step.

### 8.2) Workflow entities
1. `Workflows`:
   - Workflow definition at event/submodule scope.
2. `WorkflowSteps`:
   - Step definitions for a workflow (order, initial/final/reject successor links).
3. `EventWorkflowDetails`:
   - Binds an event header to currently active workflow definition.
4. Read views:
   - `WorkflowStepDetailsView`
   - `WorfklowActionDetailsView`
   - Used for status APIs and timeline/log projection.

### 8.3) Approval entities
1. `ApprovalMatrix`:
   - Per workflow-step approval policy.
   - Defines sequential/non-sequential mode, creator/processor allowance, number of approvals.
2. `ApproverRanks`:
   - Rank thresholds and sequence slots under an approval matrix.
3. `UsersEntity` + `Title`:
   - User identity and rank context used for approver eligibility checks.

### 8.4) Output entities
1. `EventOutput`:
   - Runtime output records linked to event/workflow step context.
2. `OutputTypes`, `OutputCategory`, `OutputEndpoint`:
   - Output configuration metadata and dispatch targets.
3. Notice/communication output chain:
   - `Notice`, `NoticeHeader`, `NoticeDetail`, attachments
   - Delivery tracks for email/sms/whatsapp/fax.

### 8.5) Logical relationship summary
1. `EventHeaderNew` 1 -> many `EventStepAction`
2. `EventHeaderNew` 1 -> many `EventDetails` versions (current + history)
3. `EventHeaderNew` 1 -> many `EventOutput`
4. `EventHeaderNew` 1 -> many `EventWorkflowDetails` (only one active at a time)
5. `Workflows` 1 -> many `WorkflowSteps`
6. `WorkflowSteps` 1 -> 0..1 `ApprovalMatrix`
7. `ApprovalMatrix` 1 -> many `ApproverRanks`

## 9) State machines

### 9.1) Event status transition model (conceptual)
Common lifecycle states in this project:
1. Pending / Active (event created, still in-progress)
2. Completed (workflow reached final completion)
3. Canceled (business cancellation path)
4. Aborted (hard stop path)
5. Deleted (record cleanup/remove path, subject to rules)

Typical transitions:
1. `initiateEvent` -> Pending/Active
2. `eventStepAction` (successful progression through final step) -> Completed
3. `cancelEligibility` + `cancelEvent` -> Canceled
4. `abortEvent` -> Aborted
5. `deleteEvent` -> Deleted (if allowed)

Notes:
1. Actual allowed transitions are guarded by validations in `EventFrameworkServiceImpl`.
2. Some transitions are blocked by pending/unacknowledged messages or configuration flags.

### 9.2) Workflow step status transition model
Step action statuses in runtime history (`EventStepAction`):
1. `PEND` = current waiting step
2. `APRVD` = approved action logged for step
3. `REJCD` = rejected action logged for step

High-level transition flow:
1. Initialization creates first `PEND` row for initial step.
2. Approve path:
   - Current `PEND` row updated to `APRVD`
   - If approvals complete for step: create next step `PEND`
   - Else: create another `PEND` row for same step (remaining approvals)
3. Reject path:
   - Current `PEND` row updated to `REJCD`
   - Next rejection-target step gets new `PEND` row

### 9.3) Cancel / Abort / Delete rule semantics
These operations are not equivalent:
1. Cancel:
   - Business-level lifecycle action for active event.
   - Requires eligibility check (`cancelEligibility`) before `cancelEvent`.
2. Abort:
   - Operational hard-stop.
   - Used when process must terminate immediately, subject to validation.
3. Delete:
   - Cleanup/removal operation.
   - Usually constrained by status and dependency checks (`deleteDependenciesRecords`).

Recommended client behavior:
1. Always call eligibility endpoint before cancel/delete-like operations when available.
2. Treat abort/delete as privileged admin paths, not normal business flow controls.

## 10) Current limitations
1. API contracts are loosely typed in many flows (`Object` payload mapping), which weakens compile-time validation and API clarity.
2. Event/workflow state logic is distributed across controller, service, and utility layers, making end-to-end behavior harder to trace.
3. Workflow action processing has high branching complexity (auto/manual/reject/sequential approvals), increasing regression risk.
4. Rule, workflow, and output pipelines are tightly coupled; changes in one area can produce side effects in another.
5. Heavy dependence on DB views/repository projections can hide business rules from service-layer code and complicate debugging.
6. Status/method values are largely string-driven (`PEND`, `APRVD`, `REJCD`, `SAVE`, `SUBMIT`), so invalid values are caught late.
7. Business success/failure is often message-driven inside `ResponseDTO`; `HTTP 200` may still represent a business rejection.
8. Endpoint behavior depends on permission keys and configuration flags that are not centrally documented in executable form.
9. Cancel/abort/delete semantics are distinct but easy to misuse by external clients without strict integration guardrails.
10. Large service classes and utility concentration (`CommonUtils`) increase cognitive load and reduce modular testability.

## 11) Testing strategy

### 11.1) Unit test scope
Unit tests should isolate business logic and avoid database/network dependencies.
Focus areas:
1. `service/impl` decision logic:
   - workflow transitions (`PEND`/`APRVD`/`REJCD`)
   - approval eligibility (sequential vs non-sequential)
   - cancel/abort/delete validation branches
2. Utility behavior in `EventFrameworkUtils` and `CommonUtils` where pure logic exists.
3. Controller-level tests only for request mapping + security annotation behavior (not full flow).
4. Rule evaluation units for condition expression building and operator mapping.

Recommended approach:
1. Use JUnit 5 + Mockito (`@ExtendWith(MockitoExtension.class)`).
2. Mock repositories/services and assert side effects:
   - returned `ResponseDTO`
   - repository save/update calls
   - downstream service triggers (`outcomeService`, `outputService`).
3. Prefer one business scenario per test method with explicit given/when/then naming.

### 11.2) Integration test scope
Integration tests should validate wiring, persistence behavior, and cross-layer flows.
Focus areas:
1. Repository integration for critical queries/views used by workflow and event status APIs.
2. End-to-end Event Framework API sequences:
   - `checkEventEligibility` -> `initiateEvent` -> `eventStepAction`
   - `cancelEligibility` -> `cancelEvent`
3. Security + permission checks on key endpoints (`@PreAuthorize` keys).
4. Transaction boundaries and rollback behavior for multi-step updates.

Recommended approach:
1. Use `@SpringBootTest` for full-flow cases; `@DataJpaTest` for repository-only cases.
2. Use deterministic seed data per test class (Liquibase test changelog or SQL fixtures).
3. Keep integration suite smaller and scenario-driven; push branch explosion to unit tests.

### 11.3) Fixture strategy
Adopt reusable fixtures to reduce brittle tests and duplicated setup.
1. Create builder/factory helpers in test sources:
   - `TestEventHeaderFactory`
   - `TestWorkflowStepFactory`
   - `TestApprovalMatrixFactory`
2. Centralize default valid objects and override only scenario-specific fields.
3. Use stable constants for IDs/codes/statuses in one place (for example `TestConstants`).
4. For time-sensitive assertions, inject/fix clock values where possible instead of using system time.
5. Minimize deep mocking chains by composing realistic domain objects.

### 11.4) Test data conventions
Use consistent naming and data semantics across unit/integration suites.
1. ID format:
   - `RID_EVT_001`, `RID_WF_STEP_01`, `RID_USER_MAKER`
2. Status/action constants:
   - `PEND`, `APRVD`, `REJCD`, `SAVE`, `SUBMIT`, `VALIDATE`
3. Test method naming:
   - `method_whenCondition_shouldExpectedOutcome`
4. Scenario naming:
   - `happy_path`, `validation_failure`, `eligibility_denied`, `stale_state`, `message_not_acknowledged`
5. Keep one assertion theme per test (state transition, eligibility, persistence, or response message), then add secondary assertions only when required.

### 11.5) Coverage targets (practical)
1. `service/impl` critical classes: 80%+ line coverage with strong branch coverage on decision-heavy methods.
2. `driver/web` controllers: moderate coverage focusing on mapping/security boundaries.
3. Repositories: cover custom/native queries and view-backed projections.
4. Track mutation-prone zones (workflow action and approval logic) with additional negative tests.

## 12) Known structural characteristics
1. Domain-heavy monolith with many entities/controllers.
2. Service classes with high method/line counts.
3. Strong DB-driven behavior via repository queries and view entities.
4. Significant shared behavior in `CommonUtils` and `Constants`.

## 13) Recommended reading order (for new developers)
1. `pom.xml`
2. `application.properties`
3. `filter/SecurityConfig.java`
4. `filter/JwtAuthenticationFilter.java`
5. `web/WorkflowEngineController.java`
6. `service/impl/WorkflowEngineServiceImpl.java`
7. `repository/*Workflow*` and `repository/*Event*`
8. `data/entity/EventStepAction.java`, `WorkflowSteps.java`, `Workflows.java`
9. `service/impl/OutcomeServiceImpl.java` and `OutputServiceImpl.java`
10. `db/changelog/base-master.xml`

## 14) Data dictionary (core platform)
This is a practical dictionary for the most-used runtime tables/views. It is not a full schema export.

### 14.1) Naming conventions used in DB columns
1. `RID` columns are primary/foreign key identifiers.
2. `CDE` columns store compact status/type codes.
3. `IND` columns are indicators/flags (`Y`/`N` or similar).
4. `NME`, `TXT`, `DSC` represent name/text/description fields.
5. `TSP` columns are timestamps.

### 14.2) Event and workflow runtime
| Entity | Table/View | Key columns (examples) | Business purpose |
|---|---|---|---|
| `EventHeaderNew` | `TLS_EVENT_HEADER_V2` | `EVH_RID_EVENT_HEADER`, `EVH_RID_EVENT`, `EVH_RID_BUSINESS_OBJECT`, `EVH_CDE_MAIN_STATUS` | Master event instance and lifecycle status. |
| `EventDetails` | `TLS_EVENT_DETAILS` | `EVD_RID_EVENT_DETAILS`, `EVD_RID_EVENT_HEADER`, `EVD_RID_EVENT_STEP`, `EVD_TXT_OBJECT_PAYLOAD` | Event payload snapshot and step-level comments/details. |
| `EventDetailsHistory` | `TLS_EVENT_DETAILS_HISTORY` | history RID, event header RID, payload/status fields | Historical versions of event detail payload. |
| `EventStepAction` | `TLS_WORKFLOW_STEP_ACTION` | `WSA_RID_WORKFLOW_STEP_ACTION`, `WSA_RID_EVENT_HEADER`, `WSA_RID_WORKFLOW_STEP`, `WSA_CDE_STEP_ACTION` | Runtime workflow action log (`PEND`/`APRVD`/`REJCD`). |
| `EventWorkflowDetails` | `TLS_EVENT_WORKFLOW_DETAILS` | `EWD_RID_EVENT_WORKFLOW_DETAILS`, `EWD_RID_EVENT_HEADER`, `EWD_RID_WORKFLOW`, `EWD_IND_ACTIVE` | Binds event header to active workflow instance. |
| `Workflows` | `TLS_WORKFLOWS` | `WOR_RID_WORKFLOW`, module/submodule/event RIDs, `WOR_CDE_WORKFLOW` | Workflow definition header. |
| `WorkflowSteps` | `TLS_WORKFLOW_STEPS` | `WOS_RID_WORKFLOW_STEPS`, `WOS_RID_WORKFLOW`, `WOS_NUM_ORDER_NO`, successor/reject step RIDs | Step graph and step ordering inside workflow. |

### 14.3) Approval model
| Entity | Table | Key columns (examples) | Business purpose |
|---|---|---|---|
| `ApprovalMatrix` | `TLS_APPROVAL_MATRIX` | `APM_RID_APPROVAL_MATRIX`, `APM_RID_WORKFLOW_STEP`, `APM_IND_SEQUENTIAL_APPROVALS`, `APM_NUM_APPROVERS` | Approval policy for a workflow step. |
| `ApproverRanks` | `TLS_APPROVER_RANKS` | `APR_RID_APPROVER_RANKS`, `APR_RID_APPROVAL_MATRIX`, `APR_CDE_APPROVER_SEQUENCE`, `APR_NUM_APPROVER_RANK` | Rank/sequence constraints for eligible approvers. |

### 14.4) Rule and field-code metadata
| Entity | Table | Key columns (examples) | Business purpose |
|---|---|---|---|
| `RuleDefinitionNew` | `TLS_RULE_DEFINITION_NEW` | `RUD_RID_RULE_DEFINITION`, `RUD_RID_EVENT_STEP`, `RUD_TXT_RULE_PATTERN` | Rule set definition for step/outcome/output logic. |
| `RuleConditionNew` | `TLS_RULE_CONDITION_NEW` | `RUC_RID_RULE_CONDITION`, left/right field-code/function/operator columns, `RUC_CDE_CONDITION` | Atomic rule conditions and expression linkage. |
| `RuleOutputAttribute` | `TLS_RULE_OUTPUT_ATTRIBUTES` | rule/output mapping keys | Maps satisfied rules to output attributes. |
| `FieldCodeEntityN` | `TLS_FIELD_CODES_N` | `FIC_RID_FIELD_CODES`, `FIC_TXT_ATTR_ID`, `FIC_RID_FIELD_TYPE`, `FIC_RID_PARENT` | Canonical field metadata used by rules/functions/operators. |
| `FieldCodeType` | `TLS_FIELD_CODE_TYPE` | field type RID, data type RID, field type code | Declares list/non-list and data type behavior. |
| `DataTypeFunction` | `TLS_DATA_TYPE_FUNCTION` | datatype/function keys | Allowed functions per data type. |
| `DataTypeOperator` | `TLS_DATA_TYPE_OPERATOR` | datatype/operator keys | Allowed operators per data type/function. |

### 14.5) Output and communication
| Entity | Table | Key columns (examples) | Business purpose |
|---|---|---|---|
| `EventOutput` | `TLS_EVENT_OUTPUTS` | `EVO_RID_EVENT_OUTPUT`, `EVO_RID_EVENT_HEADER`, `EVO_RID_OUTPUT_TYPE`, `EVO_CDE_OUTPUT_STATUS` | Output records generated per event/step. |
| `NoticeHeader` | `TLS_NOTICE_HEADER` | `NOH_RID_NOTICE_HEADER`, `NOH_RID_EVENT_HEADER`, `NOH_RID_OUTPUT_TYPE`, `NOH_CDE_STATUS` | Notice dispatch envelope and recipient/channel routing. |
| `NoticeDetail` | `TLS_NOTICE_DETAIL` | `NOD_RID_NOTICE_DETAIL`, `NOD_RID_NOTICE_HEADER`, `NOD_TXT_BODY_HTML`, `NOD_TXT_SUBJECT` | Notice content/version for delivery. |
| `EmailCommunication` / `SmsCommunicaton` / `WhatsappCommunication` / `FaxCommunicaton` | `TLS_EMAIL_COMMUNICATION` / `TLS_SMS_COMMUNICATION` / `TLS_WHATSAPP_COMMUNICATION` / `TLS_FAX_COMMUNICATION` | channel-specific message keys/status fields | Channel-specific communication payload and status. |

### 14.6) Read-optimized views used by status APIs
| Entity | View | Key columns (examples) | Purpose |
|---|---|---|---|
| `WorkflowStepDetailsView` | `VLS_WORKFLOW_STEP_DETAILS` | workflow step RID, step code/name, order, approval count | Step metadata projection for workflow status responses. |
| `WorfklowActionDetailsView` | `VLS_WORKFLOW_ACTION_DETAILS` | workflow action RID, event header RID, action code, action timestamp | Action-log projection with user/rank context. |
| `EventWorkflowDetailsView` | `VLS_EVENT_WORKFLOW_DETAILS` | event header/workflow linkage columns | Read model for active workflow resolution. |

### 14.7) Audit and lifecycle columns (cross-cutting pattern)
Across most `TLS_*` tables:
1. Create/update user + timestamp fields are present and should be populated by service layer.
2. `mainStatus` / `subStatus` style codes represent lifecycle state.
3. Soft-state transitions are business-driven; deletion is limited to specific flows (`deleteEvent` etc.).
