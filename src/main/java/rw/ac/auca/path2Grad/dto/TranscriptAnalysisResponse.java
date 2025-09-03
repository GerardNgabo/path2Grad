package rw.ac.auca.path2Grad.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import rw.ac.auca.path2Grad.model.GpaAnalysis;
import rw.ac.auca.path2Grad.model.Transcript;

import java.time.LocalDateTime;

/**
 * Response DTO combining transcript data and analysis results
 */
public class TranscriptAnalysisResponse {
    
    @JsonProperty("transcript")
    private Transcript transcript;
    
    @JsonProperty("analysis")
    private GpaAnalysis analysis;
    
    @JsonProperty("analysisTimestamp")
    private LocalDateTime analysisTimestamp;
    
    @JsonProperty("summary")
    private AnalysisSummary summary;
    
    // Constructors
    public TranscriptAnalysisResponse() {
        this.analysisTimestamp = LocalDateTime.now();
    }
    
    public TranscriptAnalysisResponse(Transcript transcript, GpaAnalysis analysis) {
        this();
        this.transcript = transcript;
        this.analysis = analysis;
        this.summary = createSummary();
    }
    
    /**
     * Create a summary of key metrics for quick overview
     */
    private AnalysisSummary createSummary() {
        if (transcript == null || analysis == null) {
            return null;
        }
        
        AnalysisSummary summary = new AnalysisSummary();
        
        // Basic info
        summary.setStudentName(transcript.getStudentRecord().getStudentName());
        summary.setStudentId(transcript.getStudentRecord().getStudentId());
        summary.setMajor(transcript.getStudentRecord().getMajor());
        
        // Academic metrics
        summary.setCumulativeGpa(analysis.getCumulativeGpa());
        summary.setTotalCreditsEarned(analysis.getTotalCreditsEarned());
        summary.setCreditsRemaining(analysis.getCreditsRemaining());
        summary.setCompletionPercentage(analysis.getCompletionPercentage());
        
        // Status
        summary.setGraduationStatus(analysis.getGraduationStatus());
        summary.setAcademicStanding(analysis.getAcademicStanding());
        summary.setEstimatedGraduationSemester(analysis.getEstimatedGraduationSemester());
        
        // Counts
        summary.setTotalCourses(transcript.getCourses().size());
        summary.setPassedCourses(analysis.getPassedCourses() != null ? analysis.getPassedCourses().size() : 0);
        summary.setFailedCourses(analysis.getFailedCourses() != null ? analysis.getFailedCourses().size() : 0);
        summary.setInProgressCourses(analysis.getInProgressCourses() != null ? analysis.getInProgressCourses().size() : 0);
        
        // Warnings and recommendations count
        summary.setWarningsCount(analysis.getWarnings() != null ? analysis.getWarnings().size() : 0);
        summary.setRecommendationsCount(analysis.getRecommendations() != null ? analysis.getRecommendations().size() : 0);
        
        return summary;
    }
    
    // Getters and Setters
    public Transcript getTranscript() {
        return transcript;
    }
    
    public void setTranscript(Transcript transcript) {
        this.transcript = transcript;
        this.summary = createSummary(); // Recreate summary when transcript changes
    }
    
    public GpaAnalysis getAnalysis() {
        return analysis;
    }
    
    public void setAnalysis(GpaAnalysis analysis) {
        this.analysis = analysis;
        this.summary = createSummary(); // Recreate summary when analysis changes
    }
    
    public LocalDateTime getAnalysisTimestamp() {
        return analysisTimestamp;
    }
    
    public void setAnalysisTimestamp(LocalDateTime analysisTimestamp) {
        this.analysisTimestamp = analysisTimestamp;
    }
    
    public AnalysisSummary getSummary() {
        return summary;
    }
    
    public void setSummary(AnalysisSummary summary) {
        this.summary = summary;
    }
    
    @Override
    public String toString() {
        return String.format("TranscriptAnalysisResponse{student='%s', gpa=%.2f, credits=%d/%d, status=%s}", 
                           summary != null ? summary.getStudentName() : "Unknown",
                           summary != null ? summary.getCumulativeGpa() : 0.0,
                           summary != null ? summary.getTotalCreditsEarned() : 0,
                           summary != null ? (summary.getTotalCreditsEarned() + summary.getCreditsRemaining()) : 0,
                           summary != null ? summary.getGraduationStatus() : "Unknown");
    }
}
