package rw.ac.auca.path2Grad.model;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Represents progress in a specific course category
 */
public class CategoryProgress {
    
    @JsonProperty("category")
    private CourseCategory category;
    
    @JsonProperty("requiredCredits")
    private Integer requiredCredits;
    
    @JsonProperty("completedCredits")
    private Integer completedCredits;
    
    @JsonProperty("remainingCredits")
    private Integer remainingCredits;
    
    @JsonProperty("coursesCompleted")
    private Integer coursesCompleted;
    
    @JsonProperty("coursesRequired")
    private Integer coursesRequired;
    
    @JsonProperty("isCompleted")
    private Boolean isCompleted;
    
    @JsonProperty("completionPercentage")
    private Double completionPercentage;
    
    // Constructors
    public CategoryProgress() {}
    
    public CategoryProgress(CourseCategory category, Integer requiredCredits, Integer completedCredits) {
        this.category = category;
        this.requiredCredits = requiredCredits;
        this.completedCredits = completedCredits != null ? completedCredits : 0;
        this.remainingCredits = Math.max(0, requiredCredits - this.completedCredits);
        this.isCompleted = this.remainingCredits == 0;
        
        if (requiredCredits > 0) {
            this.completionPercentage = Math.min(100.0, (this.completedCredits.doubleValue() / requiredCredits.doubleValue()) * 100.0);
        } else {
            this.completionPercentage = 100.0;
        }
    }
    
    // Update progress
    public void updateProgress() {
        if (requiredCredits != null && completedCredits != null) {
            this.remainingCredits = Math.max(0, requiredCredits - completedCredits);
            this.isCompleted = this.remainingCredits == 0;
            
            if (requiredCredits > 0) {
                this.completionPercentage = Math.min(100.0, (completedCredits.doubleValue() / requiredCredits.doubleValue()) * 100.0);
            } else {
                this.completionPercentage = 100.0;
            }
        }
    }
    
    // Getters and Setters
    public CourseCategory getCategory() {
        return category;
    }
    
    public void setCategory(CourseCategory category) {
        this.category = category;
    }
    
    public Integer getRequiredCredits() {
        return requiredCredits;
    }
    
    public void setRequiredCredits(Integer requiredCredits) {
        this.requiredCredits = requiredCredits;
        updateProgress();
    }
    
    public Integer getCompletedCredits() {
        return completedCredits;
    }
    
    public void setCompletedCredits(Integer completedCredits) {
        this.completedCredits = completedCredits;
        updateProgress();
    }
    
    public Integer getRemainingCredits() {
        return remainingCredits;
    }
    
    public void setRemainingCredits(Integer remainingCredits) {
        this.remainingCredits = remainingCredits;
    }
    
    public Integer getCoursesCompleted() {
        return coursesCompleted;
    }
    
    public void setCoursesCompleted(Integer coursesCompleted) {
        this.coursesCompleted = coursesCompleted;
    }
    
    public Integer getCoursesRequired() {
        return coursesRequired;
    }
    
    public void setCoursesRequired(Integer coursesRequired) {
        this.coursesRequired = coursesRequired;
    }
    
    public Boolean getIsCompleted() {
        return isCompleted;
    }
    
    public void setIsCompleted(Boolean isCompleted) {
        this.isCompleted = isCompleted;
    }
    
    public Double getCompletionPercentage() {
        return completionPercentage;
    }
    
    public void setCompletionPercentage(Double completionPercentage) {
        this.completionPercentage = completionPercentage;
    }
    
    @Override
    public String toString() {
        return String.format("CategoryProgress{category=%s, completed=%d/%d credits, %.1f%% complete}", 
                           category, completedCredits, requiredCredits, completionPercentage);
    }
}
