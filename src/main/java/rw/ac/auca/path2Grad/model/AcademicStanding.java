package rw.ac.auca.path2Grad.model;

/**
 * Enumeration representing academic standing based on GPA
 */
public enum AcademicStanding {
    DEAN_LIST("Dean's List"),
    GOOD_STANDING("Good Standing"),
    SATISFACTORY("Satisfactory"),
    PROBATION("Academic Probation"),
    SUSPENSION("Academic Suspension"),
    DISMISSAL("Academic Dismissal"),
    UNKNOWN("Unknown");
    
    private final String displayName;
    
    AcademicStanding(String displayName) {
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
