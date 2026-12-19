package hospital.exception;

public class EntityNotFoundException extends HospitalException {
    private final String entityType;
    private final String entityId;

    public EntityNotFoundException(String entityType, String entityId) {
        super(entityType + " '" + entityId + "' was not found.");
        this.entityType = entityType;
        this.entityId = entityId;
    }
    public String getEntityType() { return entityType; }
    public String getEntityId() { return entityId; }
}
