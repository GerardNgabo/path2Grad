package rw.ac.auca.path2Grad.model;

/**
 * Enumeration representing graduation status
 */
public enum GraduationStatus {
    ELIGIBLE("Eligible for Graduation"),
    ON_TRACK("On Track"),
    BEHIND("Behind Schedule"),
    AT_RISK("At Risk"),
    REQUIREMENTS_INCOMPLETE("Requirements Incomplete"),
    FAILED_COURSES("Has Failed Courses"),
    UNKNOWN("Unknown");
    
    private final String displayName;
    
    GraduationStatus(String displayName) {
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
