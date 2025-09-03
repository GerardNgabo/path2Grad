package rw.ac.auca.path2Grad.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Map;

/**
 * Represents detailed GPA and academic progress analysis
 */
public class GpaAnalysis {
    
    @JsonProperty("cumulativeGpa")
    private Double cumulativeGpa;
    
    @JsonProperty("majorGpa")
    private Double majorGpa;
    
    @JsonProperty("lastSemesterGpa")
    private Double lastSemesterGpa;
    
    @JsonProperty("totalCreditsEarned")
    private Integer totalCreditsEarned;
    
    @JsonProperty("totalCreditsAttempted")
    private Integer totalCreditsAttempted;
    
    @JsonProperty("totalCreditsNeeded")
    private Integer totalCreditsNeeded = 137; // AUCA Software Engineering requirement
    
    @JsonProperty("creditsRemaining")
    private Integer creditsRemaining;
    
    @JsonProperty("passedCourses")
    private List<Course> passedCourses;
    
    @JsonProperty("failedCourses")
    private List<Course> failedCourses;
    
    @JsonProperty("inProgressCourses")
    private List<Course> inProgressCourses;
    
    @JsonProperty("repeatCourses")
    private List<Course> repeatCourses;
    
    @JsonProperty("semesterGpas")
    private Map<String, Double> semesterGpas; // semester -> GPA
    
    @JsonProperty("categoryProgress")
    private Map<CourseCategory, CategoryProgress> categoryProgress;
    
    @JsonProperty("graduationStatus")
    private GraduationStatus graduationStatus;
    
    @JsonProperty("academicStanding")
    private AcademicStanding academicStanding;
    
    @JsonProperty("estimatedGraduationSemester")
    private String estimatedGraduationSemester;
    
    @JsonProperty("warnings")
    private List<String> warnings;
    
    @JsonProperty("recommendations")
    private List<String> recommendations;
    
    // Constructors
    public GpaAnalysis() {}
    
    // Determine academic standing based on GPA
    public AcademicStanding determineAcademicStanding() {
        if (cumulativeGpa == null) return AcademicStanding.UNKNOWN;
        
        if (cumulativeGpa >= 3.5) {
            return AcademicStanding.DEAN_LIST;
        } else if (cumulativeGpa >= 3.0) {
            return AcademicStanding.GOOD_STANDING;
        } else if (cumulativeGpa >= 2.0) {
            return AcademicStanding.SATISFACTORY;
        } else if (cumulativeGpa >= 1.0) {
            return AcademicStanding.PROBATION;
        } else {
            return AcademicStanding.SUSPENSION;
        }
    }
    
    // Calculate completion percentage
    public Double getCompletionPercentage() {
        if (totalCreditsNeeded == null || totalCreditsEarned == null) return 0.0;
        return Math.min(100.0, (totalCreditsEarned.doubleValue() / totalCreditsNeeded.doubleValue()) * 100.0);
    }
    
    // Check if on track for graduation
    public boolean isOnTrackForGraduation() {
        // Simple heuristic: should have completed at least 30 credits per year
        // This would need more sophisticated logic based on enrollment history
        return graduationStatus == GraduationStatus.ON_TRACK || 
               graduationStatus == GraduationStatus.ELIGIBLE;
    }
    
    // Getters and Setters
    public Double getCumulativeGpa() {
        return cumulativeGpa;
    }
    
    public void setCumulativeGpa(Double cumulativeGpa) {
        this.cumulativeGpa = cumulativeGpa;
        this.academicStanding = determineAcademicStanding();
    }
    
    public Double getMajorGpa() {
        return majorGpa;
    }
    
    public void setMajorGpa(Double majorGpa) {
        this.majorGpa = majorGpa;
    }
    
    public Double getLastSemesterGpa() {
        return lastSemesterGpa;
    }
    
    public void setLastSemesterGpa(Double lastSemesterGpa) {
        this.lastSemesterGpa = lastSemesterGpa;
    }
    
    public Integer getTotalCreditsEarned() {
        return totalCreditsEarned;
    }
    
    public void setTotalCreditsEarned(Integer totalCreditsEarned) {
        this.totalCreditsEarned = totalCreditsEarned;
        if (totalCreditsNeeded != null) {
            this.creditsRemaining = Math.max(0, totalCreditsNeeded - (totalCreditsEarned != null ? totalCreditsEarned : 0));
        }
    }
    
    public Integer getTotalCreditsAttempted() {
        return totalCreditsAttempted;
    }
    
    public void setTotalCreditsAttempted(Integer totalCreditsAttempted) {
        this.totalCreditsAttempted = totalCreditsAttempted;
    }
    
    public Integer getTotalCreditsNeeded() {
        return totalCreditsNeeded;
    }
    
    public void setTotalCreditsNeeded(Integer totalCreditsNeeded) {
        this.totalCreditsNeeded = totalCreditsNeeded;
        if (totalCreditsEarned != null) {
            this.creditsRemaining = Math.max(0, totalCreditsNeeded - totalCreditsEarned);
        }
    }
    
    public Integer getCreditsRemaining() {
        return creditsRemaining;
    }
    
    public void setCreditsRemaining(Integer creditsRemaining) {
        this.creditsRemaining = creditsRemaining;
    }
    
    public List<Course> getPassedCourses() {
        return passedCourses;
    }
    
    public void setPassedCourses(List<Course> passedCourses) {
        this.passedCourses = passedCourses;
    }
    
    public List<Course> getFailedCourses() {
        return failedCourses;
    }
    
    public void setFailedCourses(List<Course> failedCourses) {
        this.failedCourses = failedCourses;
    }
    
    public List<Course> getInProgressCourses() {
        return inProgressCourses;
    }
    
    public void setInProgressCourses(List<Course> inProgressCourses) {
        this.inProgressCourses = inProgressCourses;
    }
    
    public List<Course> getRepeatCourses() {
        return repeatCourses;
    }
    
    public void setRepeatCourses(List<Course> repeatCourses) {
        this.repeatCourses = repeatCourses;
    }
    
    public Map<String, Double> getSemesterGpas() {
        return semesterGpas;
    }
    
    public void setSemesterGpas(Map<String, Double> semesterGpas) {
        this.semesterGpas = semesterGpas;
    }
    
    public Map<CourseCategory, CategoryProgress> getCategoryProgress() {
        return categoryProgress;
    }
    
    public void setCategoryProgress(Map<CourseCategory, CategoryProgress> categoryProgress) {
        this.categoryProgress = categoryProgress;
    }
    
    public GraduationStatus getGraduationStatus() {
        return graduationStatus;
    }
    
    public void setGraduationStatus(GraduationStatus graduationStatus) {
        this.graduationStatus = graduationStatus;
    }
    
    public AcademicStanding getAcademicStanding() {
        return academicStanding;
    }
    
    public void setAcademicStanding(AcademicStanding academicStanding) {
        this.academicStanding = academicStanding;
    }
    
    public String getEstimatedGraduationSemester() {
        return estimatedGraduationSemester;
    }
    
    public void setEstimatedGraduationSemester(String estimatedGraduationSemester) {
        this.estimatedGraduationSemester = estimatedGraduationSemester;
    }
    
    public List<String> getWarnings() {
        return warnings;
    }
    
    public void setWarnings(List<String> warnings) {
        this.warnings = warnings;
    }
    
    public List<String> getRecommendations() {
        return recommendations;
    }
    
    public void setRecommendations(List<String> recommendations) {
        this.recommendations = recommendations;
    }
    
    @Override
    public String toString() {
        return String.format("GpaAnalysis{gpa=%.2f, creditsEarned=%d, creditsRemaining=%d, status=%s}", 
                           cumulativeGpa != null ? cumulativeGpa : 0.0,
                           totalCreditsEarned != null ? totalCreditsEarned : 0,
                           creditsRemaining != null ? creditsRemaining : 0,
                           graduationStatus);
    }
}
