package rw.ac.auca.path2Grad.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Represents a course taken by a student
 */
public class Course {
    
    @NotBlank(message = "Course code is required")
    @JsonProperty("courseCode")
    private String courseCode;
    
    @NotBlank(message = "Course name is required")
    @JsonProperty("courseName")  
    private String courseName;
    
    @NotNull(message = "Credit hours is required")
    @JsonProperty("creditHours")
    private Integer creditHours;
    
    @JsonProperty("grade")
    private String grade;
    
    @JsonProperty("score")
    private Double score; // Original AUCA score out of 20
    
    @JsonProperty("gradePoints")
    private Double gradePoints;
    
    @JsonProperty("semester")
    private String semester;
    
    @JsonProperty("academicYear")
    private String academicYear;
    
    @JsonProperty("status")
    private CourseStatus status; // PASSED, FAILED, IN_PROGRESS, WITHDRAWN
    
    @JsonProperty("isRetake")
    private boolean isRetake = false;
    
    @JsonProperty("categoryType")
    private CourseCategory categoryType; // GENERAL_EDUCATION, MAJOR_CORE, MAJOR_ELECTIVE, FREE_ELECTIVE
    
    // Constructors
    public Course() {}
    
    public Course(String courseCode, String courseName, Integer creditHours, String grade, 
                  String semester, String academicYear) {
        this.courseCode = courseCode;
        this.courseName = courseName;
        this.creditHours = creditHours;
        this.grade = grade;
        this.semester = semester;
        this.academicYear = academicYear;
        this.gradePoints = calculateGradePoints(grade);
        this.status = determineStatus(grade);
    }
    
    public Course(String courseCode, String courseName, Integer creditHours, String grade, 
                  Double score, String semester, String academicYear) {
        this.courseCode = courseCode;
        this.courseName = courseName;
        this.creditHours = creditHours;
        this.grade = grade;
        this.score = score;
        this.semester = semester;
        this.academicYear = academicYear;
        this.gradePoints = calculateGradePoints(grade);
        this.status = determineStatus(grade);
    }
    
    // Calculate grade points based on grade (AUCA system)
    private Double calculateGradePoints(String grade) {
        if (grade == null) return 0.0;
        
        return switch (grade.toUpperCase()) {
            case "A+" -> 4.0;
            case "A" -> 4.0;
            case "A-" -> 3.7;
            case "B+" -> 3.3;
            case "B" -> 3.0;
            case "B-" -> 2.7;
            case "C+" -> 2.3;
            case "C" -> 2.0;
            case "C-" -> 1.7;
            case "D+" -> 1.3;
            case "D" -> 1.0;
            case "D-" -> 0.7;
            case "F" -> 0.0;
            default -> 0.0;
        };
    }
    
    /**
     * Convert AUCA score (out of 20) to GPA points
     * @param aucaScore Score out of 20
     * @return GPA points (0.0 to 4.0)
     */
    public static Double convertAucaScoreToGpaPoints(double aucaScore) {
        if (aucaScore >= 16.0) return 4.0;  // A (Grand Distinction)
        if (aucaScore >= 14.0) return 3.0;  // B (Distinction)
        if (aucaScore >= 12.0) return 2.0;  // C (Satisfaction)
        if (aucaScore >= 10.0) return 1.0;  // D (Pass)
        return 0.0; // F (Fail)
    }
    
    // Determine course status based on grade
    private CourseStatus determineStatus(String grade) {
        if (grade == null) return CourseStatus.IN_PROGRESS;
        
        return switch (grade.toUpperCase()) {
            case "F", "D-", "D" -> CourseStatus.FAILED;
            case "W", "WF" -> CourseStatus.WITHDRAWN;
            case "I", "IP" -> CourseStatus.IN_PROGRESS;
            default -> CourseStatus.PASSED;
        };
    }
    
    // Calculate quality points (grade points * credit hours)
    public Double getQualityPoints() {
        if (gradePoints == null || creditHours == null) return 0.0;
        return gradePoints * creditHours;
    }
    
    // Check if course is passed
    public boolean isPassed() {
        return status == CourseStatus.PASSED;
    }
    
    // Check if course is failed
    public boolean isFailed() {
        return status == CourseStatus.FAILED;
    }
    
    // Getters and Setters
    public String getCourseCode() {
        return courseCode;
    }
    
    public void setCourseCode(String courseCode) {
        this.courseCode = courseCode;
    }
    
    public String getCourseName() {
        return courseName;
    }
    
    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }
    
    public Integer getCreditHours() {
        return creditHours;
    }
    
    public void setCreditHours(Integer creditHours) {
        this.creditHours = creditHours;
    }
    
    public String getGrade() {
        return grade;
    }
    
    public void setGrade(String grade) {
        this.grade = grade;
        this.gradePoints = calculateGradePoints(grade);
        this.status = determineStatus(grade);
    }
    
    public Double getScore() {
        return score;
    }
    
    public void setScore(Double score) {
        this.score = score;
    }
    
    public Double getGradePoints() {
        return gradePoints;
    }
    
    public void setGradePoints(Double gradePoints) {
        this.gradePoints = gradePoints;
    }
    
    public String getSemester() {
        return semester;
    }
    
    public void setSemester(String semester) {
        this.semester = semester;
    }
    
    public String getAcademicYear() {
        return academicYear;
    }
    
    public void setAcademicYear(String academicYear) {
        this.academicYear = academicYear;
    }
    
    public CourseStatus getStatus() {
        return status;
    }
    
    public void setStatus(CourseStatus status) {
        this.status = status;
    }
    
    public boolean getIsRetake() {
        return isRetake;
    }
    
    public void setIsRetake(boolean isRetake) {
        this.isRetake = isRetake;
    }
    
    public CourseCategory getCategoryType() {
        return categoryType;
    }
    
    public void setCategoryType(CourseCategory categoryType) {
        this.categoryType = categoryType;
    }
    
    @Override
    public String toString() {
        return String.format("Course{courseCode='%s', courseName='%s', creditHours=%d, grade='%s', status=%s}", 
                           courseCode, courseName, creditHours, grade, status);
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Course course = (Course) obj;
        return courseCode != null ? courseCode.equals(course.courseCode) : course.courseCode == null;
    }
    
    @Override
    public int hashCode() {
        return courseCode != null ? courseCode.hashCode() : 0;
    }
}
