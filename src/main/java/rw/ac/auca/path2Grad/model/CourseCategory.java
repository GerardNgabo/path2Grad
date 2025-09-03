package rw.ac.auca.path2Grad.model;

/**
 * Enumeration representing different categories of courses
 */
public enum CourseCategory {
    GENERAL_EDUCATION("General Education"),
    MAJOR_CORE("Major Core"),
    MAJOR_ELECTIVE("Major Elective"),
    FREE_ELECTIVE("Free Elective"),
    LANGUAGE_REQUIREMENT("Language Requirement"),
    CAPSTONE("Capstone/Senior Project"),
    INTERNSHIP("Internship"),
    RESEARCH("Research"),
    OTHER("Other");
    
    private final String displayName;
    
    CourseCategory(String displayName) {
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
