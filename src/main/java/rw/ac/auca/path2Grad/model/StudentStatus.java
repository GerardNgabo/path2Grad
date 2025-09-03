package rw.ac.auca.path2Grad.model;

/**
 * Enumeration representing student enrollment status
 */
public enum StudentStatus {
    ACTIVE("Active"),
    GRADUATED("Graduated"),
    SUSPENDED("Suspended"),
    WITHDRAWN("Withdrawn"),
    TRANSFER_OUT("Transfer Out"),
    DISMISSED("Dismissed"),
    LEAVE_OF_ABSENCE("Leave of Absence"),
    PROBATION("Academic Probation");
    
    private final String displayName;
    
    StudentStatus(String displayName) {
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
