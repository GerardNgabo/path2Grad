package rw.ac.auca.path2Grad.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import rw.ac.auca.path2Grad.model.AcademicStanding;
import rw.ac.auca.path2Grad.model.GraduationStatus;

/**
 * Summary of key academic metrics for quick overview
 */
public class AnalysisSummary {
    
    // Student Information
    @JsonProperty("studentName")
    private String studentName;
    
    @JsonProperty("studentId")
    private String studentId;
    
    @JsonProperty("major")
    private String major;
    
    // Academic Metrics
    @JsonProperty("cumulativeGpa")
    private Double cumulativeGpa;
    
    @JsonProperty("totalCreditsEarned")
    private Integer totalCreditsEarned;
    
    @JsonProperty("creditsRemaining")
    private Integer creditsRemaining;
    
    @JsonProperty("completionPercentage")
    private Double completionPercentage;
    
    // Status
    @JsonProperty("graduationStatus")
    private GraduationStatus graduationStatus;
    
    @JsonProperty("academicStanding")
    private AcademicStanding academicStanding;
    
    @JsonProperty("estimatedGraduationSemester")
    private String estimatedGraduationSemester;
    
    // Course Counts
    @JsonProperty("totalCourses")
    private Integer totalCourses;
    
    @JsonProperty("passedCourses")
    private Integer passedCourses;
    
    @JsonProperty("failedCourses")
    private Integer failedCourses;
    
    @JsonProperty("inProgressCourses")
    private Integer inProgressCourses;
    
    // Alert Counts
    @JsonProperty("warningsCount")
    private Integer warningsCount;
    
    @JsonProperty("recommendationsCount")
    private Integer recommendationsCount;
    
    // Derived Properties
    @JsonProperty("isEligibleForGraduation")
    public boolean isEligibleForGraduation() {
        return graduationStatus == GraduationStatus.ELIGIBLE;
    }
    
    @JsonProperty("isOnTrack")
    public boolean isOnTrack() {
        return graduationStatus == GraduationStatus.ON_TRACK || 
               graduationStatus == GraduationStatus.ELIGIBLE;
    }
    
    @JsonProperty("hasWarnings")
    public boolean hasWarnings() {
        return warningsCount != null && warningsCount > 0;
    }
    
    @JsonProperty("hasFailedCourses")
    public boolean hasFailedCourses() {
        return failedCourses != null && failedCourses > 0;
    }
    
    @JsonProperty("gpaStatus")
    public String getGpaStatus() {
        if (cumulativeGpa == null) return "Unknown";
        
        if (cumulativeGpa >= 3.5) return "Excellent";
        if (cumulativeGpa >= 3.0) return "Good";
        if (cumulativeGpa >= 2.5) return "Satisfactory";
        if (cumulativeGpa >= 2.0) return "Below Average";
        return "At Risk";
    }
    
    @JsonProperty("progressStatus")
    public String getProgressStatus() {
        if (completionPercentage == null) return "Unknown";
        
        if (completionPercentage >= 90) return "Nearly Complete";
        if (completionPercentage >= 75) return "Good Progress";
        if (completionPercentage >= 50) return "On Track";
        if (completionPercentage >= 25) return "Early Stage";
        return "Just Started";
    }
    
    // Constructors
    public AnalysisSummary() {}
    
    // Getters and Setters
    public String getStudentName() {
        return studentName;
    }
    
    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }
    
    public String getStudentId() {
        return studentId;
    }
    
    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }
    
    public String getMajor() {
        return major;
    }
    
    public void setMajor(String major) {
        this.major = major;
    }
    
    public Double getCumulativeGpa() {
        return cumulativeGpa;
    }
    
    public void setCumulativeGpa(Double cumulativeGpa) {
        this.cumulativeGpa = cumulativeGpa;
    }
    
    public Integer getTotalCreditsEarned() {
        return totalCreditsEarned;
    }
    
    public void setTotalCreditsEarned(Integer totalCreditsEarned) {
        this.totalCreditsEarned = totalCreditsEarned;
    }
    
    public Integer getCreditsRemaining() {
        return creditsRemaining;
    }
    
    public void setCreditsRemaining(Integer creditsRemaining) {
        this.creditsRemaining = creditsRemaining;
    }
    
    public Double getCompletionPercentage() {
        return completionPercentage;
    }
    
    public void setCompletionPercentage(Double completionPercentage) {
        this.completionPercentage = completionPercentage;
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
    
    public Integer getTotalCourses() {
        return totalCourses;
    }
    
    public void setTotalCourses(Integer totalCourses) {
        this.totalCourses = totalCourses;
    }
    
    public Integer getPassedCourses() {
        return passedCourses;
    }
    
    public void setPassedCourses(Integer passedCourses) {
        this.passedCourses = passedCourses;
    }
    
    public Integer getFailedCourses() {
        return failedCourses;
    }
    
    public void setFailedCourses(Integer failedCourses) {
        this.failedCourses = failedCourses;
    }
    
    public Integer getInProgressCourses() {
        return inProgressCourses;
    }
    
    public void setInProgressCourses(Integer inProgressCourses) {
        this.inProgressCourses = inProgressCourses;
    }
    
    public Integer getWarningsCount() {
        return warningsCount;
    }
    
    public void setWarningsCount(Integer warningsCount) {
        this.warningsCount = warningsCount;
    }
    
    public Integer getRecommendationsCount() {
        return recommendationsCount;
    }
    
    public void setRecommendationsCount(Integer recommendationsCount) {
        this.recommendationsCount = recommendationsCount;
    }
    
    @Override
    public String toString() {
        return String.format("AnalysisSummary{student='%s %s', gpa=%.2f, progress=%.1f%%, status=%s}", 
                           studentName, studentId, 
                           cumulativeGpa != null ? cumulativeGpa : 0.0,
                           completionPercentage != null ? completionPercentage : 0.0,
                           graduationStatus);
    }
}
