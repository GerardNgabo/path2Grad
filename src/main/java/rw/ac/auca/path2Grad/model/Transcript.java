package rw.ac.auca.path2Grad.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Represents a complete student transcript
 */
public class Transcript {
    
    @NotNull(message = "Student record is required")
    @Valid
    @JsonProperty("studentRecord")
    private StudentRecord studentRecord;
    
    @JsonProperty("courses")
    private List<Course> courses = new ArrayList<>();
    
    @JsonProperty("transcriptGeneratedDate")
    private LocalDateTime transcriptGeneratedDate;
    
    @JsonProperty("institution")
    private String institution = "AUCA - Adventist University of Central Africa";
    
    @JsonProperty("transcriptType")
    private String transcriptType = "Official";
    
    // Academic summary fields (calculated)
    @JsonProperty("cumulativeGpa")
    private Double cumulativeGpa;
    
    @JsonProperty("totalCreditsAttempted")
    private Integer totalCreditsAttempted;
    
    @JsonProperty("totalCreditsEarned")
    private Integer totalCreditsEarned;
    
    @JsonProperty("totalQualityPoints")
    private Double totalQualityPoints;
    
    // Constructors
    public Transcript() {
        this.transcriptGeneratedDate = LocalDateTime.now();
    }
    
    public Transcript(StudentRecord studentRecord) {
        this();
        this.studentRecord = studentRecord;
    }
    
    // Add course to transcript
    public void addCourse(Course course) {
        if (course != null) {
            this.courses.add(course);
            recalculateAcademicSummary();
        }
    }
    
    // Add multiple courses
    public void addCourses(List<Course> courses) {
        if (courses != null) {
            this.courses.addAll(courses);
            recalculateAcademicSummary();
        }
    }
    
    // Recalculate academic summary
    public void recalculateAcademicSummary() {
        this.totalCreditsAttempted = courses.stream()
                .mapToInt(course -> course.getCreditHours() != null ? course.getCreditHours() : 0)
                .sum();
        
        this.totalCreditsEarned = courses.stream()
                .filter(Course::isPassed)
                .mapToInt(course -> course.getCreditHours() != null ? course.getCreditHours() : 0)
                .sum();
        
        this.totalQualityPoints = courses.stream()
                .mapToDouble(course -> course.getQualityPoints() != null ? course.getQualityPoints() : 0.0)
                .sum();
        
        // Calculate GPA (excluding withdrawn courses and courses with 0 credit hours)
        List<Course> gpaEligibleCourses = courses.stream()
                .filter(course -> course.getStatus() != CourseStatus.WITHDRAWN)
                .filter(course -> course.getCreditHours() != null && course.getCreditHours() > 0)
                .collect(Collectors.toList());
        
        int totalGpaCredits = gpaEligibleCourses.stream()
                .mapToInt(Course::getCreditHours)
                .sum();
        
        if (totalGpaCredits > 0) {
            double totalGpaPoints = gpaEligibleCourses.stream()
                    .mapToDouble(Course::getQualityPoints)
                    .sum();
            this.cumulativeGpa = Math.round((totalGpaPoints / totalGpaCredits) * 100.0) / 100.0;
        } else {
            this.cumulativeGpa = 0.0;
        }
    }
    
    // Get passed courses
    public List<Course> getPassedCourses() {
        return courses.stream()
                .filter(Course::isPassed)
                .collect(Collectors.toList());
    }
    
    // Get failed courses
    public List<Course> getFailedCourses() {
        return courses.stream()
                .filter(Course::isFailed)
                .collect(Collectors.toList());
    }
    
    // Get in-progress courses
    public List<Course> getInProgressCourses() {
        return courses.stream()
                .filter(course -> course.getStatus() == CourseStatus.IN_PROGRESS)
                .collect(Collectors.toList());
    }
    
    // Get courses by category
    public List<Course> getCoursesByCategory(CourseCategory category) {
        return courses.stream()
                .filter(course -> course.getCategoryType() == category)
                .collect(Collectors.toList());
    }
    
    // Get courses by semester
    public List<Course> getCoursesBySemester(String semester, String year) {
        return courses.stream()
                .filter(course -> semester.equals(course.getSemester()) && year.equals(course.getAcademicYear()))
                .collect(Collectors.toList());
    }
    
    // Check if student is eligible for graduation
    public boolean isEligibleForGraduation() {
        // Basic check - needs at least 240 credits and no failed courses
        return totalCreditsEarned != null && totalCreditsEarned >= 240 && 
               getFailedCourses().isEmpty() && cumulativeGpa != null && cumulativeGpa >= 2.0;
    }
    
    // Getters and Setters
    public StudentRecord getStudentRecord() {
        return studentRecord;
    }
    
    public void setStudentRecord(StudentRecord studentRecord) {
        this.studentRecord = studentRecord;
    }
    
    public List<Course> getCourses() {
        return courses;
    }
    
    public void setCourses(List<Course> courses) {
        this.courses = courses != null ? courses : new ArrayList<>();
        recalculateAcademicSummary();
    }
    
    public LocalDateTime getTranscriptGeneratedDate() {
        return transcriptGeneratedDate;
    }
    
    public void setTranscriptGeneratedDate(LocalDateTime transcriptGeneratedDate) {
        this.transcriptGeneratedDate = transcriptGeneratedDate;
    }
    
    public String getInstitution() {
        return institution;
    }
    
    public void setInstitution(String institution) {
        this.institution = institution;
    }
    
    public String getTranscriptType() {
        return transcriptType;
    }
    
    public void setTranscriptType(String transcriptType) {
        this.transcriptType = transcriptType;
    }
    
    public Double getCumulativeGpa() {
        return cumulativeGpa;
    }
    
    public void setCumulativeGpa(Double cumulativeGpa) {
        this.cumulativeGpa = cumulativeGpa;
    }
    
    public Integer getTotalCreditsAttempted() {
        return totalCreditsAttempted;
    }
    
    public void setTotalCreditsAttempted(Integer totalCreditsAttempted) {
        this.totalCreditsAttempted = totalCreditsAttempted;
    }
    
    public Integer getTotalCreditsEarned() {
        return totalCreditsEarned;
    }
    
    public void setTotalCreditsEarned(Integer totalCreditsEarned) {
        this.totalCreditsEarned = totalCreditsEarned;
    }
    
    public Double getTotalQualityPoints() {
        return totalQualityPoints;
    }
    
    public void setTotalQualityPoints(Double totalQualityPoints) {
        this.totalQualityPoints = totalQualityPoints;
    }
    
    @Override
    public String toString() {
        return String.format("Transcript{student=%s, totalCourses=%d, gpa=%.2f, creditsEarned=%d}", 
                           studentRecord != null ? studentRecord.getStudentName() : "Unknown",
                           courses.size(), 
                           cumulativeGpa != null ? cumulativeGpa : 0.0,
                           totalCreditsEarned != null ? totalCreditsEarned : 0);
    }
}
