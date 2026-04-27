# FCLS-Base Architecture & Implementation Guide

## Overview

FCLS-Base is a Spring Boot-based financial services domain framework built by FINEXCORE Software Solutions. It provides a layered architecture for building REST APIs with comprehensive audit trails, history tracking, and business logic management.

---

## 1. Project Structure

### Directory Layout

```
FCLS-Base/
├── src/
│   ├── main/
│   │   ├── java/com/finexcore/fcls/base/
│   │   │   ├── data/
│   │   │   │   ├── entity/        # JPA entities (@Entity)
│   │   │   │   ├── model/         # DTOs and request/response objects
│   │   │   │   └── type/          # Enums and custom annotations
│   │   │   ├── repository/        # Spring Data JPA repositories
│   │   │   ├── service/           # Business logic interfaces
│   │   │   ├── service/impl/      # Business logic implementations
│   │   │   ├── web/               # REST controllers
│   │   │   ├── config/            # Spring configuration classes
│   │   │   ├── filter/            # HTTP filters
│   │   │   ├── utils/             # Utility classes and constants
│   │   │   ├── aspect/            # AOP aspects for cross-cutting concerns
│   │   │   └── exception/         # Custom exceptions
│   │   └── resources/
│   │       ├── application.properties
│   │       ├── db/changelog/      # Liquibase migration scripts (SQL)
│   │       └── postman/           # Postman collection examples
│   └── test/java/                 # Test classes
├── pom.xml                        # Maven configuration
└── scripts/                       # Build and deployment scripts
```

---

## 2. Naming Conventions

### Database & Column Naming

**Table Naming**: `TLS_[BUSINESS_OBJECT_NAME]`
- Example: `TLS_ACCOUNT_TYPE`, `TLS_EVENT_HEADER`, `TLS_NOTES_AND_NARRATIVE`

**Column Naming Pattern**: `[3-4_CHAR_CODE]_[COLUMN_TYPE]_[COLUMN_NAME]`
- `RID` = Record ID (primary key)
- `CDE` = Code
- `NME` = Name
- `DSC` = Description
- `IND` = Indicator (Y/N)
- `NOT` = Note (CLOB)
- `TSP` = Timestamp
- `TXT` = Text field

**Examples**:
- `ACT_RID_TYPE` - AccountType RID (primary key)
- `ACT_CDE_TYPE` - AccountType Code
- `ACT_NME_TYPE_NAME` - AccountType Name
- `ACT_RID_REC_CREATE_USER` - User who created record
- `ACT_TSP_REC_CREATE_TIMESTAMP` - Timestamp of creation

### Java Class Naming

**Entity Classes**: `[BusinessObjectName].java`
- Example: `AccountType.java`, `EventHeader.java`, `NotesNarrative.java`

**Business Object Code** (3-4 character transient field):
- `ACT` = AccountType
- `EVH` = EventHeader
- `EVO` = EventOutput
- `NAN` = NotesNarrative
- `NNH` = NotesNarrativesHistory

**Repository**: `[EntityName]Repository.java`
- Example: `AccountTypeRepository.java`

**Service Interface**: `[EntityName]Service.java` 
- Example: `AccountTypeService.java`

**Service Implementation**: `[EntityName]ServiceImpl.java`
- Example: `AccountTypeServiceImpl.java`

**Controller**: `[EntityName]Controller.java`
- Example: `NotesNarrativesController.java`

**DTOs**: `[EntityName]DTO.java`, `[EntityName]CreateRequest.java`, `[EntityName]UpdateRequest.java`

---

## 3. Entity Modeling with JPA/Hibernate

### Basic Entity Template

```java
@Entity
@Data
@Table(name = "TLS_ENTITY_NAME")
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonFormat(with = JsonFormat.Feature.ACCEPT_CASE_INSENSITIVE_PROPERTIES)
public class EntityName implements Serializable, GenericEntity<EntityName> {
    
    private static final long serialVersionUID = 1L;

    // Business object code - transient, not persisted
    @JsonIgnore
    @Transient
    private final String busObjectCode = "XXX";

    // ============= PRIMARY KEY =============
    @Id
    @Column(name = "XXX_RID_ENTITY_NAME", length = 25)
    private String entityNameRid;

    // ============= BUSINESS FIELDS =============
    @Column(name = "XXX_CDE_CODE", length = 10)
    private String code;

    @Column(name = "XXX_NME_NAME", length = 256)
    private String name;

    @Column(name = "XXX_NOT_DESCRIPTION")
    private String description; // CLOB field

    // ============= AUDIT FIELDS =============
    @Column(name = "XXX_RID_REC_CREATE_USER", length = 25)
    private String createUserId;

    @Column(name = "XXX_TSP_REC_CREATE_TIMESTAMP")
    @CreationTimestamp
    private LocalDateTime createTimestamp;

    @Column(name = "XXX_RID_REC_UPDATE_USER", length = 25)
    private String updateUserId;

    @Column(name = "XXX_TSP_REC_UPDATE_TIMESTAMP")
    @UpdateTimestamp
    private LocalDateTime updateTimestamp;

    // ============= LOCATION/IP TRACKING (TRANSIENT) =============
    @Column(name = "XXX_CDE_REC_CREATE_COUNTRY", length = 2)
    @Transient
    private String createCountry;

    @Column(name = "XXX_CDE_REC_CREATE_LOCATION", length = 3)
    @Transient
    private String createLocation;

    @Column(name = "XXX_TXT_REC_CREATE_IP", length = 40)
    @Transient
    private String createIP;

    @Column(name = "XXX_NME_REC_CREATE_COMPUTER", length = 256)
    @Transient
    private String createComputerName;

    // Similar update fields...

    // ============= INTERFACE IMPLEMENTATIONS =============
    @Override
    public void update(EntityName source) {
        this.code = source.getCode();
        this.name = source.getName();
        this.description = source.getDescription();
        // ... copy all fields including audit
    }

    @Override
    public String getId() {
        return this.getEntityNameRid();
    }

    @Override
    public EntityName createNewInstance() {
        EntityName newInstance = new EntityName();
        String rid = UniqueIDGenerator.generateID("001", this.getBusObjectCode());
        newInstance.setEntityNameRid(rid);
        newInstance.update(this);
        return newInstance;
    }
}
```

### Key Annotations

| Annotation | Purpose |
|-----------|---------|
| `@Entity` | Marks class as JPA entity |
| `@Data` | Lombok: auto-generate getters/setters |
| `@Table` | Database table mapping |
| `@Id` | Primary key |
| `@Column` | Column mapping with constraints |
| `@CreationTimestamp` | Auto-set on insert (Hibernate) |
| `@UpdateTimestamp` | Auto-update on modify (Hibernate) |
| `@Transient` | Don't persist to DB |
| `@JsonIgnore` | Don't include in JSON serialization |
| `@JsonFormat` | Custom JSON formatting |

---

## 4. Repository Pattern

### GenericRepository Base

```java
@NoRepositoryBean
public interface GenericRepository<T extends GenericEntity<T>>
    extends JpaRepository<T, String>, 
            QueryByExampleExecutor<T>, 
            JpaSpecificationExecutor<T> {
}
```

**Capabilities**:
- `JpaRepository<T, String>` - Basic CRUD operations with String ID
- `QueryByExampleExecutor<T>` - Query by example pattern
- `JpaSpecificationExecutor<T>` - Dynamic filtering via Specification

### Repository Implementation Example

```java
@Repository
public interface EntityNameRepository extends GenericRepository<EntityName> {
    
    Optional<EntityName> findByEntityNameRidIgnoreCase(String rid);
    
    Optional<EntityName> findByCodeIgnoreCase(String code);
    
    List<EntityName> findByNameContainingIgnoreCase(String name);
    
    // Custom query for complex logic
    @Query("SELECT e FROM EntityName e WHERE e.status = ?1 AND e.createUserId = ?2")
    List<EntityName> findActiveByUser(String status, String userId);
}
```

**Query Method Naming**:
- `findBy[Field]` - Single result as Optional
- `findAllBy[Field]` - Multiple results as List
- `IgnoreCase` - Case-insensitive comparison
- `Containing` - LIKE search
- Use `@Query` for complex custom queries

---

## 5. Service Layer Design

### Service Interface

```java
public interface EntityNameService {
    ResponseDTO getEntityNames(Object object);
    ResponseDTO createEntityName(Object object);
    ResponseDTO updateEntityName(String rid, Object object);
    ResponseDTO deleteEntityName(String rid);
}
```

### Service Implementation Pattern

```java
@Service
@RequiredArgsConstructor  // Constructor injection via Lombok
@Slf4j
public class EntityNameServiceImpl implements EntityNameService {

    // Dependency injection
    private final CommonUtils commonUtils;
    private final MessageService msgService;
    private final EntityNameRepository repository;

    @Audited  // Marks for audit logging via AOP
    @Override
    public ResponseDTO getEntityNames(Object object) {
        // Step 1: Extract and validate common fields
        CommonFields objCommonField = commonUtils.getCommonFields(object);
        if (!Constants.SUCCESS.equals(objCommonField.getMsg())) {
            MsgConfigResponse objMsgResp = msgService.getMessageByIdSingleParam(
                BaseMsgID.APC_GEN_MSG000000,
                objCommonField.getMsg()
            );
            return CommonUtils.buildFailResponse(
                InternalMsgRespEnum.FAILVAL,
                StatusRespMsgDTO.builder()
                    .msgType(objMsgResp.getMsgType())
                    .msgCodeId(objMsgResp.getId())
                    .msgDisplay(objMsgResp.getDesc())
                    .build()
            );
        }

        // Step 2: Extract request as Map
        Map<String, Object> mapRequest = CommonUtils.getMap(object);
        log.debug("Request: {}", mapRequest);

        // Step 3: Extract and validate filter conditions
        List<FilterCondition> filters = CommonUtils.extractListOfObjects(
            mapRequest.get("conditions"), 
            FilterCondition.class
        );

        List<StatusRespMsgDTO> errors = new ArrayList<>();
        for (FilterCondition filter : filters) {
            if (CommonUtils.checkIfEmpty(filter.getFieldCode())) {
                errors.add(commonUtils.buildError(
                    BaseMsgID.APC_GEN_MSG000007, 
                    "Field Code"
                ));
            }
        }

        if (!errors.isEmpty()) {
            return CommonUtils.buildFailResponseList(
                InternalMsgRespEnum.FAILVAL, 
                errors
            );
        }

        // Step 4: Execute business logic
        List<EntityName> results;
        if (!filters.isEmpty()) {
            FilterEvaluator<EntityName> evaluator = new FilterEvaluator<>(filters);
            results = repository.findAll(evaluator.buildSpecification());
        } else {
            results = repository.findAll();
        }

        // Step 5: Build response
        if (results.isEmpty()) {
            MsgConfigResponse objMsgResponse = msgService.getMessageByIdSingleParam(
                BaseMsgID.APC_GEN_MSG000104,
                "Entity Name"
            );
            return CommonUtils.buildSuccessResponse(
                objMsgResponse.getMsgDisplay(), 
                null
            );
        }

        MsgConfigResponse objMsgResponse = msgService.getMessageByIdSingleParam(
            BaseMsgID.APC_GEN_MSG000027,
            "Entity Name Data"
        );
        return CommonUtils.buildSuccessResponseList(
            objMsgResponse.getDesc(), 
            new ArrayList<>(results)
        );
    }
}
```

### Key Service Patterns

1. **Always validate `CommonFields` first** - Contains userId, audit context
2. **Extract as Map, then convert** - `CommonUtils.getMap(object)` → `CommonUtils.getObject(map, Class)`
3. **Validate all inputs** - Build list of `StatusRespMsgDTO` errors
4. **Return on validation failure** - Use `CommonUtils.buildFailResponseList()`
5. **Use `@Audited` annotation** - AOP will handle audit logging
6. **Log at appropriate levels** - DEBUG for input, INFO for business results, ERROR for exceptions

---

## 6. REST Controller Layer

### Controller Template

```java
@Slf4j
@RestController
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@RequestMapping("/api/v1/entity-names")
@Tag(name = "Entity Names", description = "Operations for entity names")
public class EntityNameController {

    private final EntityNameService entityNameService;

    @PostMapping(
        value = "/list",
        consumes = {MediaType.APPLICATION_JSON_VALUE},
        produces = {MediaType.APPLICATION_JSON_VALUE}
    )
    @Operation(summary = "List all entity names", operationId = "listEntityNames")
    public ResponseEntity<ResponseDTO> listEntityNames(@RequestBody Object object) {
        log.debug("List Entity Names request: {}", object);
        return ResponseEntity.ok(entityNameService.getEntityNames(object));
    }

    @PostMapping(
        value = "/create",
        consumes = {MediaType.APPLICATION_JSON_VALUE},
        produces = {MediaType.APPLICATION_JSON_VALUE}
    )
    @Operation(summary = "Create entity name", operationId = "createEntityName")
    public ResponseEntity<ResponseDTO> createEntityName(@RequestBody Object object) {
        log.debug("Create Entity Name request: {}", object);
        return ResponseEntity.ok(entityNameService.createEntityName(object));
    }

    @GetMapping(
        value = "/{rid}",
        produces = {MediaType.APPLICATION_JSON_VALUE}
    )
    @Operation(summary = "Get entity name by RID")
    public ResponseEntity<ResponseDTO> getEntityName(
        @PathVariable @Parameter(description = "RID") String rid) {
        log.debug("Get Entity Name with RID: {}", rid);
        return ResponseEntity.ok(entityNameService.getEntityName(rid));
    }
}
```

### Endpoint Patterns

**Naming Conventions**:
- Base path: `/api/v1/[resource-name]`
- List: `POST /[resource-name]/list` or `GET /[resource-name]`
- Create: `POST /[resource-name]/create`
- Get: `GET /[resource-name]/{rid}`
- Update: `PUT /[resource-name]/{rid}` (full) or `PATCH /[resource-name]/{rid}` (partial)
- Delete: `DELETE /[resource-name]/{rid}`
- Specific Query: `POST /[resource-name]/[query-name]`

**Response Strategy**:
- Always return `ResponseEntity<ResponseDTO>` with HTTP 200
- HTTP status codes are managed by exception handling, not endpoint logic
- ResponseDTO wrapper contains success/failure status internally

---

## 7. Request/Response Data Transfer Objects

### Response Structure

```java
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ResponseDTO {
    @NotNull
    private StatusRespDTO statusResponse;  // Success/failure with messages
    
    @Nullable
    private List<Object> content;  // Actual data payload
}

@Data
@AllArgsConstructor
@NoArgsConstructor
public class StatusRespDTO {
    @NotNull
    private boolean success;  // true/false
    
    @NotNull
    private String status;  // "SUCCESS", "FAIL", "ERROR", "WARNING"
    
    @Nullable
    private String message;  // Summary message
    
    @Nullable
    private List<StatusRespMsgDTO> errorMsgs;  // Error details
    
    @Nullable
    private List<StatusRespMsgDTO> warnMsgs;  // Warnings
    
    @Nullable
    private List<StatusRespMsgDTO> infoMsgs;  // Info messages
}

@Data
@AllArgsConstructor
@NoArgsConstructor
public class StatusRespMsgDTO {
    @NotNull
    private String msgCodeId;  // e.g., "MSG00001"
    
    @NotNull
    private String msgType;  // "ERROR", "WARN", "INFO"
    
    @Nullable
    private String msgDisplay;  // User-friendly message
}
```

### Request DTOs

```java
@Data
@AllArgsConstructor
@NoArgsConstructor
public class EntityNameCreateRequest {
    // Standard fields (often in CommonFields)
    private String userId;           // Current user
    private String autoACKWarnings;  // "Y"/"N"
    
    // Required fields
    @NotNull
    private String code;
    
    @NotNull
    private String name;
    
    // Optional fields
    @Nullable
    private String description;
    
    // Audit context (set by application)
    @Transient
    private String createCountry;
    
    @Transient
    private String createLocation;
    
    @Transient
    private String createIP;
}
```

### DTO Best Practices

- Use `@Data` from Lombok for auto getters/setters
- Use `@Builder` for easy object construction
- Mark required fields with `@NotNull`
- Mark optional fields with `@Nullable`
- Use `@JsonIgnoreProperties(ignoreUnknown = true)` for flexibility
- Use `@Schema` annotations from OpenAPI for documentation

---

## 8. Error Handling & Exceptions

### Custom Exception

```java
public class CustomException extends RuntimeException {
    private String messageDisplay;  // User-friendly message
    private String messageId;        // Reference ID (e.g., MSG00001)
    private String messageType;      // "ERROR", "WARN", "INFO"
    private String message;          // Technical message
    
    public CustomException(String messageType, String message, 
                          String messageId, String messageDisplay) {
        super(message);
        this.messageDisplay = messageDisplay;
        this.messageId = messageId;
        this.messageType = messageType;
    }
}
```

### Global Exception Handler

```java
@Slf4j
@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler {

    private final MessageService msgService;

    @ExceptionHandler(CustomException.class)
    public ResponseEntity<ResponseDTO> handleCustomException(CustomException ex) {
        ResponseDTO response = new ResponseDTO();
        StatusRespDTO statusResp = new StatusRespDTO();
        statusResp.setSuccess(false);
        statusResp.setStatus(Constants.FAIL);
        statusResp.setMessage(ex.getMessage());
        
        StatusRespMsgDTO msgDto = new StatusRespMsgDTO(
            ex.getMessageId(),
            ex.getMessageType(),
            ex.getMessageDisplay()
        );
        statusResp.setErrorMsgs(List.of(msgDto));
        response.setStatusResponse(statusResp);
        
        log.error("Exception: {}", ex.getMessage());
        return ResponseEntity.ok(response);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ResponseDTO> handleGenericException(Exception ex) {
        // Handle unexpected errors
        log.error("Unexpected error", ex);
        // Return generic error response
    }
}
```

### Error Code Pattern

**Message ID Format**: `[MODULE]_[SUBMODULE]_MSG[NUMBER]`

Examples:
- `APC_GEN_MSG000000` - General error/validation failure
- `APC_GEN_MSG000007` - Missing required field
- `APC_GEN_MSG000010` - Record created successfully
- `APC_GEN_MSG000011` - Record updated successfully
- `APC_GEN_MSG000012` - Record deleted successfully
- `APC_GEN_MSG000027` - Data retrieved successfully
- `APC_GEN_MSG000104` - No records found

**Message Types**: `ERROR`, `WARN`, `INFO`

---

## 9. Audit & History Tracking

### Annotation-Based Audit

```java
@Audited  // Marks method for automatic audit logging
@Override
public ResponseDTO createEntityName(Object object) {
    // Business logic - audit is handled by AOP
}
```

### AOP Aspect (Automatic)

The `@Audited` annotation triggers an AOP aspect that:
1. Intercepts the method call
2. Extracts audit context from request
3. Calls `LoggingService.logData()` with:
   - `BUSINESS_OBJECT_CODE` - From entity's busObjectCode
   - `BUSINESS_OBJECT_RID` - The created/updated record ID
   - `EVENT_HEADER_RID` - Context event
   - `EVENT_CODE` - Type of operation
   - `SUB_MODULE_CDE` - Module identifier

### Manual History Tracking

For entities with history tables:

```java
// Store old values
String oldTitle = existingEntity.getTitle();

// Modify entity
existingEntity.setTitle(newTitle);
existingEntity = repository.save(existingEntity);

// Create history record
EntityHistory history = new EntityHistory();
history.setEntityRid(existingEntity.getId());
history.setOldTitle(oldTitle);
history.setNewTitle(newTitle);
history.setCreateUserId(userId);

EntityHistory newHistory = history.createNewInstance();
historyRepository.save(newHistory);
```

---

## 10. Common Utilities & Constants

### CommonUtils Methods

| Method | Purpose |
|--------|---------|
| `getMap(Object)` | Convert object to Map for key-value access |
| `getObject(Map, Class)` | Convert Map to specific DTO class |
| `checkIfEmpty(String)` | Check for null or empty string |
| `extractListOfObjects(Object, Class)` | Extract and convert List with type casting |
| `buildSuccessResponse(data, message)` | Build success ResponseDTO |
| `buildFailResponse(status, error)` | Build failure ResponseDTO |
| `buildSuccessResponseList(message, list)` | Build success ResponseDTO with list |
| `buildFailResponseList(status, errors)` | Build failure ResponseDTO with multiple errors |

### Constants

```java
public class Constants {
    public static final String SUCCESS = "SUCCESS";
    public static final String FAIL = "FAIL";
    public static final String ERROR = "ERROR";
    public static final String YES = "Y";
    public static final String NO = "N";
    
    public static final String BUSINESS_OBJECT_CODE = "businessObjectCode";
    public static final String BUSINESS_OBJECT_RID = "businessObjectRid";
    public static final String EVENT_HEADER_RID = "eventHeaderRid";
    public static final String EVENT_CODE = "eventCode";
}
```

### Message Service

```java
// Get message with parameters
MsgConfigResponse msgResp = msgService.getMessageByIdSingleParam(
    BaseMsgID.YOUR_MSG_CODE, 
    "Parameter Value"
);

// Returns object with:
// - id: Message ID
// - msgType: Message type (ERROR, WARN, INFO)
// - desc: Technical description
// - msgDisplay: User-friendly display text
```

---

## 11. Database Migrations with Liquibase

### Migration File Structure

**Location**: `src/main/resources/db/changelog/`

**File Naming**: 
- `[name]-ddl-[number].sql` for DDL (CREATE/ALTER tables)
- `[name]-dml-[number].sql` for DML (INSERT/UPDATE data)

### SQL Migration Example

```sql
-- Liquibase Base

--1. TLS_ENTITY_NAME
CREATE TABLE TLS_ENTITY_NAME
(
    "ENT_RID_ENTITY_NAME"           VARCHAR2(25 CHAR) NOT NULL ENABLE,
    "ENT_CDE_CODE"                  VARCHAR2(10),
    "ENT_NME_NAME"                  VARCHAR2(256),
    
    "ENT_RID_REC_CREATE_USER"       VARCHAR2(25),
    "ENT_TSP_REC_CREATE_TIMESTAMP"  TIMESTAMP(6),
    "ENT_CDE_REC_CREATE_COUNTRY"    VARCHAR2(2),
    "ENT_CDE_REC_CREATE_LOCATION"   VARCHAR2(3),
    
    "ENT_RID_REC_UPDATE_USER"       VARCHAR2(25),
    "ENT_TSP_REC_UPDATE_TIMESTAMP"  TIMESTAMP(6),
    "ENT_CDE_REC_UPDATE_COUNTRY"    VARCHAR2(2),
    "ENT_CDE_REC_UPDATE_LOCATION"   VARCHAR2(3)
);
```

---

## 12. Implementation Checklist

Use this checklist when implementing a new entity/service:

### Entity Creation
- [ ] Extend `GenericEntity<T>` and implement `Serializable`
- [ ] Use `@Entity`, `@Data`, `@Table` annotations
- [ ] Define 3-4 character business code in `@Transient` field
- [ ] Create PK with `RID` suffix
- [ ] Add all audit fields (createUserId, createTimestamp, updateUserId, updateTimestamp)
- [ ] Mark location/IP fields as `@Transient`
- [ ] Implement `update()`, `getId()`, `createNewInstance()` methods
- [ ] Add `@CreationTimestamp` and `@UpdateTimestamp` annotations

### Repository
- [ ] Extend `GenericRepository<EntityName>`
- [ ] Add derived query methods (findBy*, etc.)
- [ ] Add case-insensitive variants (IgnoreCase)
- [ ] Use `@Repository` annotation
- [ ] Add custom `@Query` methods if needed

### DTOs
- [ ] Create `EntityNameDTO.java` for response object
- [ ] Create `EntityNameCreateRequest.java` for creation
- [ ] Create `EntityNameUpdateRequest.java` for full update
- [ ] Create `EntityNamePatchRequest.java` for partial update (if needed)
- [ ] Use `@Data`, `@AllArgsConstructor`, `@NoArgsConstructor`, `@Builder`
- [ ] Mark required fields with `@NotNull`
- [ ] Mark optional fields with `@Nullable`
- [ ] Add `@Schema` annotations for OpenAPI documentation

### Service
- [ ] Create interface extending `EntityNameService`
- [ ] Create implementation with `@Service` annotation
- [ ] Use `@RequiredArgsConstructor` for DI
- [ ] Use `@Audited` on public methods
- [ ] Always validate `CommonFields` first
- [ ] Extract request as Map, then convert
- [ ] Validate all inputs and build error list
- [ ] Return `ResponseDTO` for all operations
- [ ] Use logging at DEBUG/INFO/ERROR levels
- [ ] Implement create, read, update, delete methods

### Controller
- [ ] Use `@RestController`, `@RequestMapping`, `@CrossOrigin`
- [ ] Inject service via constructor (`@RequiredArgsConstructor`)
- [ ] Use `@Slf4j` for logging
- [ ] Add `@Tag` annotation for OpenAPI grouping
- [ ] Use `@PostMapping` for queries (pass Object in body)
- [ ] Use `@GetMapping`, `@PutMapping`, `@DeleteMapping`, `@PatchMapping` for REST operations
- [ ] Add OpenAPI annotations: `@Operation`, `@ApiResponses`, `@Parameter`
- [ ] Return `ResponseEntity<ResponseDTO>` for all endpoints
- [ ] Set proper `consumes` and `produces` media types
- [ ] Log request details at DEBUG level

### Exception Handling
- [ ] Create custom exception class (if needed)
- [ ] Add handler in `GlobalExceptionHandler`
- [ ] Return `ResponseDTO` with error details
- [ ] Use message service for localized messages
- [ ] Log exceptions appropriately

---

## 13. Technology Stack

| Component | Technology |
|-----------|-----------|
| **Framework** | Spring Boot 3.x |
| **Language** | Java 11+ |
| **ORM** | Hibernate/JPA |
| **Database** | Oracle SQL |
| **Release Management** | Liquibase |
| **Build Tool** | Maven |
| **Build Optimization** | Maven compiler with target encoding |
| **Logging** | SLF4J with Logback |
| **JSON** | Jackson (Spring default) |
| **Validation** | Jakarta (formerly javax) |
| **API Documentation** | OpenAPI 3.0 / Swagger UI |
| **Testing** | JUnit 5 |
| **Caching** | EHCache |

---

## 14. Key Files & Locations

| File/Class | Purpose |
|-----------|---------|
| `CommonUtils.java` | Utility methods for request/response handling |
| `Constants.java` | Global application constants |
| `BaseMsgID.java` | Message ID definitions |
| `MessageService.java` | Message retrieval and localization |
| `FilterEvaluator.java` | Dynamic query filter building |
| `UniqueIDGenerator.java` | Generate unique RIDs with business codes |
| `GlobalExceptionHandler.java` | Centralized exception handling |
| `AuditAspectConfig.java` | AOP aspect for @Audited annotation |
| `GenericEntity.java` | Base interface for all entities |
| `GenericRepository.java` | Base interface for all repositories |

---

## 15. Common Development Patterns

### Pattern 1: Building Query Results

```java
// Option 1: With filters
List<FilterCondition> filters = CommonUtils.extractListOfObjects(
    mapRequest.get("conditions"), 
    FilterCondition.class
);
FilterEvaluator<EntityName> evaluator = new FilterEvaluator<>(filters);
List<EntityName> results = repository.findAll(evaluator.buildSpecification());

// Option 2: Custom query
List<EntityName> results = repository.findByStatusAndCreateUser("ACTIVE", userId);

// Option 3: All records
List<EntityName> results = repository.findAll();
```

### Pattern 2: Creating Records with History

```java
// Create main entity
Entity entity = new Entity();
entity.setField1(value1);
entity.setCreateUserId(userId);

Entity newEntity = entity.createNewInstance();  // Sets RID
Entity savedEntity = repository.save(newEntity);

// Create history record
History history = new History();
history.setEntityRid(savedEntity.getId());
history.setNewValue(value1);
history.setCreateUserId(userId);

History newHistory = history.createNewInstance();
historyRepository.save(newHistory);
```

### Pattern 3: Updating with Change Tracking

```java
// Find existing
Optional<Entity> existing = repository.findByRidIgnoreCase(rid);
Entity entity = existing.get();

String oldValue = entity.getField();

// Update
entity.setField(newValue);
Entity updated = repository.save(entity);

// Track history
History history = new History();
history.setEntityRid(updated.getId());
history.setOldValue(oldValue);
history.setNewValue(newValue);
historyRepository.save(history.createNewInstance());
```

---

## 16. Best Practices

✅ **DO**:
- Always use `Optional.isPresent()` to check repository results
- Validate before database operations
- Use `@Audited` on service methods that modify data
- Log at appropriate levels (DEBUG, INFO, WARN, ERROR)
- Return meaningful error messages with message IDs
- Use DTOs for request/response (never expose entities directly)
- Implement proper exception handling with GlobalExceptionHandler
- Use Lombok annotations to reduce boilerplate
- Document OpenAPI endpoints with annotations
- Use `@Transient` for fields computed at runtime
- Keep services focused on business logic (SRP)

❌ **DON'T**:
- Don't return null - use Optional or empty List
- Don't expose database entities in REST responses
- Don't mix business logic with HTTP concerns
- Don't catch generic Exception without proper handling
- Don't use raw SQL without parameterization (use @Query or method names)
- Don't forget to set audit trail fields (createUserId, createTimestamp, etc.)
- Don't skip input validation
- Don't log sensitive data like passwords or tokens
- Don't implement custom queries instead of using derived method names
- Don't forget `implements GenericEntity<T>` in entity classes

---

## 17. Example: Complete Feature Implementation

### Story: Add "Status" field to EntityName

#### 1. Update Entity
```java
@Column(name = "ENT_CDE_STATUS", length = 5)
private String status;  // Add this field
// Update update() method to include: this.status = source.getStatus();
```

#### 2. Update Repository
```java
public interface EntityNameRepository extends GenericRepository<EntityName> {
    List<EntityName> findByStatusIgnoreCase(String status);
}
```

#### 3. Update DTOs
```java
// Add to EntityNameDTO, CreateRequest, UpdateRequest:
@JsonProperty("cdeStatus")
@Schema(maxLength = 5, description = "Status code")
private String cdeStatus;
```

#### 4. Update Service
```java
// In listEntityNames - filter by status works automatically via FilterEvaluator
// In createEntityName - set status: entity.setStatus(request.getCdeStatus());
// In updateEntityName - set status: oldEntity.setStatus(request.getCdeStatus());
```

#### 5. Update Controller
```java
// Add parameter: @RequestParam(required = false) String cdeStatus
// Already handled in service, no change needed here
```

#### 6. Update Database Migration
```sql
ALTER TABLE TLS_ENTITY_NAME ADD ("ENT_CDE_STATUS" VARCHAR2(5));
```

---

## Quick Reference: File Templates

### Save these templates for rapid development:

**Entity Template**: Use AccountType as reference  
**Service Template**: Use AccountTypeServiceImpl as reference  
**Controller Template**: Use NotesNarrativesController as reference  
**Repository Template**: Use NotesNarrativeRepository as reference  
**DTOs Template**: Use NotesNarrativesDTO, NotesNarrativesCreateRequest as reference

---

## Testing Strategy

### Unit Tests
- Test service methods in isolation
- Mock repositories and external services
- Use Mockito for mocking
- Test validation logic and error paths

### Integration Tests
- Use `@SpringBootTest` for full context
- Test controller to database flow
- Use test containers for database isolation
- Verify transaction behavior and audit logging

### Example Test
```java
@SpringBootTest
@RequiredArgsConstructor
public class EntityNameServiceTest {

    @Mock
    private EntityNameRepository repository;
    
    private EntityNameService service;
    
    @Test
    void testCreateEntity() {
        // Given
        EntityNameCreateRequest request = new EntityNameCreateRequest();
        
        // When
        ResponseDTO response = service.createEntityName(request);
        
        // Then
        assertTrue(response.getStatusResponse().isSuccess());
        verify(repository, times(1)).save(any());
    }
}
```

---

*Last Updated: March 20, 2026*  
*FINEXCORE Software Solutions*
