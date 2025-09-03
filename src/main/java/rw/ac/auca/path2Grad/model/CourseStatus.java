package rw.ac.auca.path2Grad.model;

/**
 * Enumeration representing the status of a course
 */
public enum CourseStatus {
    PASSED("Passed"),
    FAILED("Failed"), 
    IN_PROGRESS("In Progress"),
    WITHDRAWN("Withdrawn"),
    TRANSFERRED("Transferred");
    
    private final String displayName;
    
    CourseStatus(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    @Override
    public String toString() {
        return displayName;
    }
}
