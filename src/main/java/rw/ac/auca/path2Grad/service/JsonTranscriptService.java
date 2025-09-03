package rw.ac.auca.path2Grad.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import rw.ac.auca.path2Grad.model.Course;
import rw.ac.auca.path2Grad.model.GpaAnalysis;
import rw.ac.auca.path2Grad.model.Transcript;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service for converting transcript data to JSON format
 */
@Service
public class JsonTranscriptService {
    
    private static final Logger logger = LoggerFactory.getLogger(JsonTranscriptService.class);
    
    private final ObjectMapper objectMapper;
    
    public JsonTranscriptService() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.objectMapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
        this.objectMapper.configure(SerializationFeature.INDENT_OUTPUT, true);
    }
    
    /**
     * Convert transcript to JSON string
     * @param transcript The transcript to convert
     * @return JSON string representation
     */
    public String transcriptToJson(Transcript transcript) {
        try {
            Map<String, Object> transcriptData = createTranscriptMap(transcript);
            return objectMapper.writeValueAsString(transcriptData);
        } catch (Exception e) {
            logger.error("Failed to convert transcript to JSON", e);
            throw new RuntimeException("Failed to convert transcript to JSON: " + e.getMessage(), e);
        }
    }
    
    /**
     * Convert transcript analysis to JSON string
     * @param transcript The transcript
     * @param analysis The analysis results
     * @return JSON string representation
     */
    public String transcriptAnalysisToJson(Transcript transcript, GpaAnalysis analysis) {
        try {
            Map<String, Object> data = new HashMap<>();
            data.put("transcript", createTranscriptMap(transcript));
            data.put("analysis", createAnalysisMap(analysis));
            data.put("metadata", createMetadataMap());
            
            return objectMapper.writeValueAsString(data);
        } catch (Exception e) {
            logger.error("Failed to convert transcript analysis to JSON", e);
            throw new RuntimeException("Failed to convert transcript analysis to JSON: " + e.getMessage(), e);
        }
    }
    
    /**
     * Create structured transcript map
     */
    private Map<String, Object> createTranscriptMap(Transcript transcript) {
        Map<String, Object> transcriptMap = new HashMap<>();
        
        // Student information
        Map<String, Object> studentInfo = new HashMap<>();
        if (transcript.getStudentRecord() != null) {
            studentInfo.put("studentId", transcript.getStudentRecord().getStudentId());
            studentInfo.put("studentName", transcript.getStudentRecord().getStudentName());
            studentInfo.put("major", transcript.getStudentRecord().getMajor());
            studentInfo.put("faculty", transcript.getStudentRecord().getFaculty());
            studentInfo.put("degree", transcript.getStudentRecord().getDegree());
            studentInfo.put("academicLevel", transcript.getStudentRecord().getAcademicLevel());
            studentInfo.put("status", transcript.getStudentRecord().getStudentStatus());
        }
        transcriptMap.put("studentInfo", studentInfo);
        
        // Academic summary
        Map<String, Object> academicSummary = new HashMap<>();
        academicSummary.put("cumulativeGpa", transcript.getCumulativeGpa());
        academicSummary.put("totalCreditsEarned", transcript.getTotalCreditsEarned());
        academicSummary.put("totalCreditsAttempted", transcript.getTotalCreditsAttempted());
        academicSummary.put("totalQualityPoints", transcript.getTotalQualityPoints());
        transcriptMap.put("academicSummary", academicSummary);
        
        // Courses
        List<Map<String, Object>> courses = transcript.getCourses().stream()
                .map(this::createCourseMap)
                .collect(Collectors.toList());
        transcriptMap.put("courses", courses);
        
        // Course statistics
        Map<String, Object> courseStats = new HashMap<>();
        courseStats.put("totalCourses", transcript.getCourses().size());
        courseStats.put("passedCourses", transcript.getPassedCourses().size());
        courseStats.put("failedCourses", transcript.getFailedCourses().size());
        courseStats.put("inProgressCourses", transcript.getInProgressCourses().size());
        transcriptMap.put("courseStatistics", courseStats);
        
        // Institution info
        transcriptMap.put("institution", transcript.getInstitution());
        transcriptMap.put("transcriptType", transcript.getTranscriptType());
        transcriptMap.put("generatedDate", transcript.getTranscriptGeneratedDate());
        
        return transcriptMap;
    }
    
    /**
     * Create course map
     */
    private Map<String, Object> createCourseMap(Course course) {
        Map<String, Object> courseMap = new HashMap<>();
        courseMap.put("courseCode", course.getCourseCode());
        courseMap.put("courseName", course.getCourseName());
        courseMap.put("creditHours", course.getCreditHours());
        courseMap.put("grade", course.getGrade());
        courseMap.put("gradePoints", course.getGradePoints());
        courseMap.put("qualityPoints", course.getQualityPoints());
        courseMap.put("semester", course.getSemester());
        courseMap.put("academicYear", course.getAcademicYear());
        courseMap.put("status", course.getStatus());
        courseMap.put("categoryType", course.getCategoryType());
        courseMap.put("isRetake", course.getIsRetake());
        courseMap.put("isPassed", course.isPassed());
        courseMap.put("isFailed", course.isFailed());
        return courseMap;
    }
    
    /**
     * Create analysis map
     */
    private Map<String, Object> createAnalysisMap(GpaAnalysis analysis) {
        Map<String, Object> analysisMap = new HashMap<>();
        
        // GPA metrics
        analysisMap.put("cumulativeGpa", analysis.getCumulativeGpa());
        analysisMap.put("majorGpa", analysis.getMajorGpa());
        analysisMap.put("lastSemesterGpa", analysis.getLastSemesterGpa());
        analysisMap.put("academicStanding", analysis.getAcademicStanding());
        
        // Credit metrics
        analysisMap.put("totalCreditsEarned", analysis.getTotalCreditsEarned());
        analysisMap.put("totalCreditsAttempted", analysis.getTotalCreditsAttempted());
        analysisMap.put("creditsRemaining", analysis.getCreditsRemaining());
        analysisMap.put("completionPercentage", analysis.getCompletionPercentage());
        
        // Graduation metrics
        analysisMap.put("graduationStatus", analysis.getGraduationStatus());
        analysisMap.put("estimatedGraduationSemester", analysis.getEstimatedGraduationSemester());
        analysisMap.put("isOnTrackForGraduation", analysis.isOnTrackForGraduation());
        
        // Course lists
        analysisMap.put("passedCoursesCount", analysis.getPassedCourses() != null ? analysis.getPassedCourses().size() : 0);
        analysisMap.put("failedCoursesCount", analysis.getFailedCourses() != null ? analysis.getFailedCourses().size() : 0);
        analysisMap.put("inProgressCoursesCount", analysis.getInProgressCourses() != null ? analysis.getInProgressCourses().size() : 0);
        
        // Category progress
        if (analysis.getCategoryProgress() != null) {
            Map<String, Object> categoryProgress = new HashMap<>();
            analysis.getCategoryProgress().forEach((category, progress) -> {
                Map<String, Object> progressMap = new HashMap<>();
                progressMap.put("requiredCredits", progress.getRequiredCredits());
                progressMap.put("completedCredits", progress.getCompletedCredits());
                progressMap.put("remainingCredits", progress.getRemainingCredits());
                progressMap.put("completionPercentage", progress.getCompletionPercentage());
                progressMap.put("isCompleted", progress.getIsCompleted());
                categoryProgress.put(category.toString(), progressMap);
            });
            analysisMap.put("categoryProgress", categoryProgress);
        }
        
        // Semester GPAs
        analysisMap.put("semesterGpas", analysis.getSemesterGpas());
        
        // Warnings and recommendations
        analysisMap.put("warnings", analysis.getWarnings());
        analysisMap.put("recommendations", analysis.getRecommendations());
        
        return analysisMap;
    }
    
    /**
     * Create metadata map
     */
    private Map<String, Object> createMetadataMap() {
        Map<String, Object> metadata = new HashMap<>();
        metadata.put("systemName", "AUCA Path2Grad");
        metadata.put("version", "1.0.0");
        metadata.put("institution", "Adventist University of Central Africa");
        metadata.put("gradingSystem", "20-point scale converted to 4.0 GPA");
        metadata.put("minimumCreditsForGraduation", 240);
        metadata.put("minimumGpaForGraduation", 2.0);
        metadata.put("generatedTimestamp", java.time.LocalDateTime.now());
        return metadata;
    }
    
    /**
     * Parse JSON string to Map for processing
     * @param jsonString JSON string
     * @return Map representation
     */
    public Map<String, Object> parseJsonToMap(String jsonString) {
        try {
            return objectMapper.readValue(jsonString, Map.class);
        } catch (Exception e) {
            logger.error("Failed to parse JSON string", e);
            throw new RuntimeException("Failed to parse JSON string: " + e.getMessage(), e);
        }
    }
    
    /**
     * Create summary JSON for quick overview
     * @param transcript The transcript
     * @param analysis The analysis
     * @return Summary JSON string
     */
    public String createSummaryJson(Transcript transcript, GpaAnalysis analysis) {
        try {
            Map<String, Object> summary = new HashMap<>();
            
            // Basic info
            if (transcript.getStudentRecord() != null) {
                summary.put("studentId", transcript.getStudentRecord().getStudentId());
                summary.put("studentName", transcript.getStudentRecord().getStudentName());
                summary.put("major", transcript.getStudentRecord().getMajor());
            }
            
            // Key metrics
            summary.put("gpa", analysis.getCumulativeGpa());
            summary.put("creditsEarned", analysis.getTotalCreditsEarned());
            summary.put("creditsRemaining", analysis.getCreditsRemaining());
            summary.put("graduationStatus", analysis.getGraduationStatus());
            summary.put("academicStanding", analysis.getAcademicStanding());
            
            // Quick stats
            summary.put("totalCourses", transcript.getCourses().size());
            summary.put("passedCourses", transcript.getPassedCourses().size());
            summary.put("failedCourses", transcript.getFailedCourses().size());
            summary.put("warningsCount", analysis.getWarnings() != null ? analysis.getWarnings().size() : 0);
            
            return objectMapper.writeValueAsString(summary);
        } catch (Exception e) {
            logger.error("Failed to create summary JSON", e);
            throw new RuntimeException("Failed to create summary JSON: " + e.getMessage(), e);
        }
    }
}
