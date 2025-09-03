package rw.ac.auca.path2Grad.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import rw.ac.auca.path2Grad.dto.ApiResponse;
import rw.ac.auca.path2Grad.dto.TranscriptAnalysisResponse;
import rw.ac.auca.path2Grad.model.GpaAnalysis;
import rw.ac.auca.path2Grad.model.Transcript;
import rw.ac.auca.path2Grad.service.AnalysisService;
import rw.ac.auca.path2Grad.service.CurriculumService;
import rw.ac.auca.path2Grad.service.JsonTranscriptService;
import rw.ac.auca.path2Grad.service.TranscriptService;
import rw.ac.auca.path2Grad.model.Course;
import rw.ac.auca.path2Grad.model.CourseCategory;

import java.util.*;
import java.util.stream.Collectors;

/**
 * REST Controller for transcript operations
 */
@RestController
@RequestMapping("/api/transcript")
@CrossOrigin(origins = "*") // Allow CORS for frontend
public class TranscriptController {
    
    private static final Logger logger = LoggerFactory.getLogger(TranscriptController.class);
    
    private final TranscriptService transcriptService;
    private final AnalysisService analysisService;
    private final JsonTranscriptService jsonTranscriptService;
    private final CurriculumService curriculumService;
    
    public TranscriptController(TranscriptService transcriptService, 
                               AnalysisService analysisService,
                               JsonTranscriptService jsonTranscriptService,
                               CurriculumService curriculumService) {
        this.transcriptService = transcriptService;
        this.analysisService = analysisService;
        this.jsonTranscriptService = jsonTranscriptService;
        this.curriculumService = curriculumService;
    }
    
    /**
     * Get complete transcript analysis for a student
     * @param studentId The student ID
     * @return Complete transcript with analysis
     */
    @GetMapping("/analyze/{studentId}")
    public ResponseEntity<ApiResponse<TranscriptAnalysisResponse>> analyzeTranscript(
            @PathVariable String studentId) {
        
        logger.info("Received request to analyze transcript for student: {}", studentId);
        
        try {
            // Get transcript
            Transcript transcript = transcriptService.getStudentTranscript(studentId);
            
            // Perform analysis
            GpaAnalysis analysis = analysisService.analyzeTranscript(transcript);
            
            // Create response
            TranscriptAnalysisResponse response = new TranscriptAnalysisResponse(transcript, analysis);
            
            logger.info("Successfully analyzed transcript for student: {}", studentId);
            return ResponseEntity.ok(ApiResponse.success(response, "Transcript analyzed successfully"));
            
        } catch (IllegalArgumentException e) {
            logger.warn("Invalid student ID provided: {}", studentId);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Invalid student ID: " + e.getMessage()));
        } catch (Exception e) {
            logger.error("Failed to analyze transcript for student: {}", studentId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to analyze transcript: " + e.getMessage()));
        }
    }
    
    /**
     * Get just the transcript data without analysis
     * @param studentId The student ID
     * @return Transcript data
     */
    @GetMapping("/{studentId}")
    public ResponseEntity<ApiResponse<Transcript>> getTranscript(@PathVariable String studentId) {
        
        logger.info("Received request to get transcript for student: {}", studentId);
        
        try {
            Transcript transcript = transcriptService.getStudentTranscript(studentId);
            
            logger.info("Successfully retrieved transcript for student: {}", studentId);
            return ResponseEntity.ok(ApiResponse.success(transcript, "Transcript retrieved successfully"));
            
        } catch (IllegalArgumentException e) {
            logger.warn("Invalid student ID provided: {}", studentId);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Invalid student ID: " + e.getMessage()));
        } catch (Exception e) {
            logger.error("Failed to retrieve transcript for student: {}", studentId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to retrieve transcript: " + e.getMessage()));
        }
    }
    
    /**
     * Check if transcript is available for a student
     * @param studentId The student ID
     * @return Availability status
     */
    @GetMapping("/check/{studentId}")
    public ResponseEntity<ApiResponse<Boolean>> checkTranscriptAvailability(@PathVariable String studentId) {
        
        logger.info("Received request to check transcript availability for student: {}", studentId);
        
        try {
            boolean isAvailable = transcriptService.isTranscriptAvailable(studentId);
            
            String message = isAvailable ? "Transcript is available" : "Transcript is not available";
            logger.info("Transcript availability check for student {}: {}", studentId, isAvailable);
            
            return ResponseEntity.ok(ApiResponse.success(isAvailable, message));
            
        } catch (Exception e) {
            logger.error("Failed to check transcript availability for student: {}", studentId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to check transcript availability: " + e.getMessage()));
        }
    }
    
    /**
     * Get raw transcript text for debugging
     * @param studentId The student ID
     * @return Raw transcript text
     */
    @GetMapping("/raw/{studentId}")
    public ResponseEntity<ApiResponse<String>> getRawTranscript(@PathVariable String studentId) {
        
        logger.info("Received request to get raw transcript for student: {}", studentId);
        
        try {
            String rawText = transcriptService.getRawTranscriptText(studentId);
            
            logger.info("Successfully retrieved raw transcript for student: {}", studentId);
            return ResponseEntity.ok(ApiResponse.success(rawText, "Raw transcript retrieved successfully"));
            
        } catch (IllegalArgumentException e) {
            logger.warn("Invalid student ID provided: {}", studentId);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Invalid student ID: " + e.getMessage()));
        } catch (Exception e) {
            logger.error("Failed to retrieve raw transcript for student: {}", studentId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to retrieve raw transcript: " + e.getMessage()));
        }
    }
    
    /**
     * Refresh transcript data (force re-fetch)
     * @param studentId The student ID
     * @return Updated transcript analysis
     */
    @PostMapping("/refresh/{studentId}")
    public ResponseEntity<ApiResponse<TranscriptAnalysisResponse>> refreshTranscript(
            @PathVariable String studentId) {
        
        logger.info("Received request to refresh transcript for student: {}", studentId);
        
        try {
            // Refresh transcript
            Transcript transcript = transcriptService.refreshStudentTranscript(studentId);
            
            // Perform analysis
            GpaAnalysis analysis = analysisService.analyzeTranscript(transcript);
            
            // Create response
            TranscriptAnalysisResponse response = new TranscriptAnalysisResponse(transcript, analysis);
            
            logger.info("Successfully refreshed transcript for student: {}", studentId);
            return ResponseEntity.ok(ApiResponse.success(response, "Transcript refreshed successfully"));
            
        } catch (IllegalArgumentException e) {
            logger.warn("Invalid student ID provided: {}", studentId);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Invalid student ID: " + e.getMessage()));
        } catch (Exception e) {
            logger.error("Failed to refresh transcript for student: {}", studentId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to refresh transcript: " + e.getMessage()));
        }
    }
    
    /**
     * Get transcript analysis as structured JSON
     * @param studentId The student ID
     * @return JSON representation of transcript analysis
     */
    @GetMapping("/json/{studentId}")
    public ResponseEntity<ApiResponse<String>> getTranscriptJson(@PathVariable String studentId) {
        
        logger.info("Received request for JSON transcript data for student: {}", studentId);
        
        try {
            // Get transcript and analysis
            Transcript transcript = transcriptService.getStudentTranscript(studentId);
            GpaAnalysis analysis = analysisService.analyzeTranscript(transcript);
            
            // Convert to JSON
            String jsonData = jsonTranscriptService.transcriptAnalysisToJson(transcript, analysis);
            
            logger.info("Successfully generated JSON transcript data for student: {}", studentId);
            return ResponseEntity.ok(ApiResponse.success(jsonData, "JSON transcript data generated successfully"));
            
        } catch (IllegalArgumentException e) {
            logger.warn("Invalid student ID provided: {}", studentId);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Invalid student ID: " + e.getMessage()));
        } catch (Exception e) {
            logger.error("Failed to generate JSON transcript data for student: {}", studentId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to generate JSON transcript data: " + e.getMessage()));
        }
    }
    
    /**
     * Get transcript summary as JSON
     * @param studentId The student ID
     * @return JSON summary of transcript
     */
    @GetMapping("/summary/{studentId}")
    public ResponseEntity<ApiResponse<String>> getTranscriptSummary(@PathVariable String studentId) {
        
        logger.info("Received request for transcript summary for student: {}", studentId);
        
        try {
            // Get transcript and analysis
            Transcript transcript = transcriptService.getStudentTranscript(studentId);
            GpaAnalysis analysis = analysisService.analyzeTranscript(transcript);
            
            // Create summary JSON
            String summaryJson = jsonTranscriptService.createSummaryJson(transcript, analysis);
            
            logger.info("Successfully generated transcript summary for student: {}", studentId);
            return ResponseEntity.ok(ApiResponse.success(summaryJson, "Transcript summary generated successfully"));
            
        } catch (IllegalArgumentException e) {
            logger.warn("Invalid student ID provided: {}", studentId);
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Invalid student ID: " + e.getMessage()));
        } catch (Exception e) {
            logger.error("Failed to generate transcript summary for student: {}", studentId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to generate transcript summary: " + e.getMessage()));
        }
    }

    /**
     * Test endpoint for debugging parser issues
     * @param studentId The student ID
     * @return Debug information about the parsing process
     */
    @GetMapping("/debug/{studentId}")
    public ResponseEntity<ApiResponse<String>> debugTranscript(@PathVariable String studentId) {
        
        logger.info("Debug request for student: {}", studentId);
        
        try {
            // Get raw text
            String rawText = transcriptService.getRawTranscriptText(studentId);
            
            // Create debug info
            StringBuilder debug = new StringBuilder();
            debug.append("=== RAW TEXT (first 500 chars) ===\n");
            debug.append(rawText.length() > 500 ? rawText.substring(0, 500) + "..." : rawText);
            debug.append("\n\n=== RAW TEXT (middle section) ===\n");
            if (rawText.length() > 1000) {
                int start = rawText.length() / 2 - 250;
                int end = rawText.length() / 2 + 250;
                debug.append("..." + rawText.substring(Math.max(0, start), Math.min(rawText.length(), end)) + "...");
            }
            debug.append("\n\n=== RAW TEXT (last 500 chars) ===\n");
            if (rawText.length() > 500) {
                debug.append("..." + rawText.substring(Math.max(0, rawText.length() - 500)));
            } else {
                debug.append(rawText);
            }
            debug.append("\n\n=== RAW TEXT LENGTH ===\n");
            debug.append(rawText.length()).append(" characters\n");
            
            // Search for Distribution of Credit section
            debug.append("\n=== SEARCH FOR DISTRIBUTION SECTION ===\n");
            if (rawText.toLowerCase().contains("distribution")) {
                debug.append("Found 'distribution' in text\n");
                int index = rawText.toLowerCase().indexOf("distribution");
                int start = Math.max(0, index - 100);
                int end = Math.min(rawText.length(), index + 300);
                debug.append("Context: ").append(rawText.substring(start, end)).append("\n");
            } else {
                debug.append("'distribution' not found in raw text\n");
            }
            
            if (rawText.contains("24") && rawText.contains("103")) {
                debug.append("Found '24' and '103' in text - checking context\n");
                // Look for patterns that might be the credit distribution
                String[] lines = rawText.split("\n");
                for (String line : lines) {
                    if ((line.contains("24") || line.contains("103")) && 
                        (line.toLowerCase().contains("general") || line.toLowerCase().contains("major") || 
                         line.toLowerCase().contains("education") || line.toLowerCase().contains("credit"))) {
                        debug.append("Potential credit line: ").append(line).append("\n");
                    }
                }
            } else {
                debug.append("Credit numbers '24' and '103' not found\n");
            }
            
            // Test individual patterns
            debug.append("\n=== PATTERN MATCHING TESTS ===\n");
            
            // Test student ID pattern
            java.util.regex.Pattern idPattern = java.util.regex.Pattern.compile("Reg\\.\\s*N\\w*\\s*:?\\s*(\\d+)", java.util.regex.Pattern.CASE_INSENSITIVE);
            java.util.regex.Matcher idMatcher = idPattern.matcher(rawText);
            if (idMatcher.find()) {
                debug.append("Student ID found: ").append(idMatcher.group(1)).append("\n");
            } else {
                debug.append("Student ID NOT found\n");
                // Additional debugging
                debug.append("Testing simpler pattern...\n");
                java.util.regex.Pattern simplePattern = java.util.regex.Pattern.compile("(\\d{5})", java.util.regex.Pattern.CASE_INSENSITIVE);
                java.util.regex.Matcher simpleMatcher = simplePattern.matcher(rawText);
                if (simpleMatcher.find()) {
                    debug.append("Found 5-digit number: ").append(simpleMatcher.group(1)).append("\n");
                }
            }
            
            // Test course pattern with specific problematic lines
            debug.append("\n=== COURSE PATTERN TESTS ===\n");
            java.util.regex.Pattern coursePattern = java.util.regex.Pattern.compile(
                "^\\s*(\\d+)\\s+([A-Z]{3,4}\\s+\\d{3,4}[A-Z]?)\\s+([A-Za-z][A-Za-z0-9\\s&/-]+?)\\s+(\\d+)\\s+(\\d+\\.\\d+|FAIL)\\s*([√*FAIL]*).*?$",
                java.util.regex.Pattern.MULTILINE
            );
            
            String[] testLines = {
                "1 EDRM 113 Study and Research Methods 2 13.30 √*",
                "1 ACCT 112 Principles of Accounting I 3 14.74 √*",
                "1 ENGL 115 General English 3 19.04 √*"
            };
            
            for (String testLine : testLines) {
                java.util.regex.Matcher courseMatcher = coursePattern.matcher(testLine);
                if (courseMatcher.find()) {
                    debug.append("MATCH: ").append(testLine)
                         .append(" -> Course: ").append(courseMatcher.group(2))
                         .append(", Credits: ").append(courseMatcher.group(4))
                         .append(", Score: ").append(courseMatcher.group(5)).append("\n");
                } else {
                    debug.append("NO MATCH: ").append(testLine).append("\n");
                }
            }
            
            // Test student name pattern  
            java.util.regex.Pattern namePattern = java.util.regex.Pattern.compile("Name\\s*:?\\s*([A-Za-z\\s]+?)\\s*(?:Faculty|Major|Programme)", java.util.regex.Pattern.CASE_INSENSITIVE);
            java.util.regex.Matcher nameMatcher = namePattern.matcher(rawText);
            if (nameMatcher.find()) {
                debug.append("Student Name found: ").append(nameMatcher.group(1)).append("\n");
            } else {
                debug.append("Student Name NOT found\n");
            }
            
            // Test course lines
            debug.append("\n=== COURSE LINE SAMPLES ===\n");
            String[] lines = rawText.split("\n");
            int courseCount = 0;
            for (String line : lines) {
                if (line.trim().matches(".*\\d+\\s+[A-Z]{2,5}\\s*\\d{3,4}.*\\d+\\.\\d+.*")) {
                    debug.append("Course line: ").append(line.trim()).append("\n");
                    courseCount++;
                    if (courseCount >= 5) break; // Show first 5 course lines
                }
            }
            
            return ResponseEntity.ok(ApiResponse.success(debug.toString(), "Debug information generated"));
            
        } catch (Exception e) {
            logger.error("Debug failed for student: {}", studentId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Debug failed: " + e.getMessage()));
        }
    }
    
    /**
     * Get remaining courses needed for graduation
     */
    @GetMapping("/remaining/{studentId}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getRemainingCourses(@PathVariable String studentId) {
        try {
            logger.info("Getting remaining courses for student: {}", studentId);
            
            // Get transcript analysis
            Transcript transcript = transcriptService.getStudentTranscript(studentId);
            GpaAnalysis analysis = analysisService.analyzeTranscript(transcript);
            
            // Get missing courses from curriculum
            List<CurriculumService.CurriculumCourse> missingCourses = 
                curriculumService.getMissingCourses(analysis.getPassedCourses());
            
            // Group missing courses by semester and category
            Map<String, Object> result = new HashMap<>();
            
            // Group by category
            Map<CourseCategory, List<CurriculumService.CurriculumCourse>> missingByCategory = 
                missingCourses.stream().collect(Collectors.groupingBy(CurriculumService.CurriculumCourse::getCategory));
            
            Map<String, Object> categoryBreakdown = new HashMap<>();
            int totalMissingCredits = 0;
            
            for (Map.Entry<CourseCategory, List<CurriculumService.CurriculumCourse>> entry : missingByCategory.entrySet()) {
                List<CurriculumService.CurriculumCourse> courses = entry.getValue();
                int categoryCredits = courses.stream().mapToInt(CurriculumService.CurriculumCourse::getCredits).sum();
                totalMissingCredits += categoryCredits;
                
                Map<String, Object> categoryInfo = new HashMap<>();
                categoryInfo.put("courses", courses.stream().map(course -> {
                    Map<String, Object> courseInfo = new HashMap<>();
                    courseInfo.put("code", course.getCode());
                    courseInfo.put("name", course.getName());
                    courseInfo.put("credits", course.getCredits());
                    return courseInfo;
                }).collect(Collectors.toList()));
                categoryInfo.put("totalCredits", categoryCredits);
                categoryInfo.put("courseCount", courses.size());
                
                categoryBreakdown.put(entry.getKey().name(), categoryInfo);
            }
            
            // Overall summary
            result.put("totalMissingCourses", missingCourses.size());
            result.put("totalMissingCredits", totalMissingCredits);
            result.put("completionPercentage", analysis.getCompletionPercentage());
            result.put("creditsEarned", analysis.getTotalCreditsEarned());
            result.put("totalCreditsNeeded", curriculumService.getTotalCreditsRequired());
            result.put("categoryBreakdown", categoryBreakdown);
            
            // Recommended next courses (next semester's courses that aren't completed)
            List<CurriculumService.CurriculumCourse> nextRecommended = new ArrayList<>();
            for (int semester = 1; semester <= curriculumService.getTotalSemesters(); semester++) {
                List<CurriculumService.CurriculumCourse> semesterCourses = curriculumService.getSemesterCurriculum(semester);
                for (CurriculumService.CurriculumCourse course : semesterCourses) {
                    boolean completed = analysis.getPassedCourses().stream()
                        .anyMatch(passed -> coursesMatch(passed.getCourseCode(), course.getCode()) || 
                                           coursesMatch(passed.getCourseName(), course.getName()));
                    if (!completed) {
                        nextRecommended.add(course);
                        if (nextRecommended.size() >= 6) break; // Limit to next 6 courses
                    }
                }
                if (nextRecommended.size() >= 6) break;
            }
            
            result.put("nextRecommendedCourses", nextRecommended.stream().map(course -> {
                Map<String, Object> courseInfo = new HashMap<>();
                courseInfo.put("code", course.getCode());
                courseInfo.put("name", course.getName());
                courseInfo.put("credits", course.getCredits());
                courseInfo.put("category", course.getCategory().name());
                return courseInfo;
            }).collect(Collectors.toList()));
            
            return ResponseEntity.ok(ApiResponse.success(result, "Remaining courses retrieved successfully"));
            
        } catch (Exception e) {
            logger.error("Error getting remaining courses for student {}: {}", studentId, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error getting remaining courses: " + e.getMessage()));
        }
    }
    
    /**
     * Get detailed course counts and statistics
     */
    @GetMapping("/counts/{studentId}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getCourseCounts(@PathVariable String studentId) {
        try {
            logger.info("Getting course counts for student: {}", studentId);
            
            // Get transcript analysis
            Transcript transcript = transcriptService.getStudentTranscript(studentId);
            List<Course> allCourses = transcript.getCourses();
            
            if (allCourses == null || allCourses.isEmpty()) {
                return ResponseEntity.ok(ApiResponse.error("No courses found", "No courses found"));
            }
            
            Map<String, Object> counts = new HashMap<>();
            
            // Basic counts
            int totalCourses = allCourses.size();
            int passedCourses = (int) allCourses.stream().filter(Course::isPassed).count();
            int failedCourses = (int) allCourses.stream().filter(Course::isFailed).count();
            int inProgressCourses = (int) allCourses.stream()
                .filter(course -> !course.isPassed() && !course.isFailed()).count();
            
            counts.put("totalCourses", totalCourses);
            counts.put("passedCourses", passedCourses);
            counts.put("failedCourses", failedCourses);
            counts.put("inProgressCourses", inProgressCourses);
            counts.put("passRate", totalCourses > 0 ? Math.round(((double) passedCourses / totalCourses) * 100.0) : 0);
            
            // Count by category
            Map<String, Object> byCategory = new HashMap<>();
            for (CourseCategory category : CourseCategory.values()) {
                List<Course> categoryCourses = allCourses.stream()
                    .filter(course -> category.equals(course.getCategoryType()))
                    .collect(Collectors.toList());
                
                if (!categoryCourses.isEmpty()) {
                    Map<String, Object> categoryStats = new HashMap<>();
                    categoryStats.put("total", categoryCourses.size());
                    categoryStats.put("passed", (int) categoryCourses.stream().filter(Course::isPassed).count());
                    categoryStats.put("failed", (int) categoryCourses.stream().filter(Course::isFailed).count());
                    categoryStats.put("credits", categoryCourses.stream()
                        .filter(Course::isPassed)
                        .mapToInt(course -> course.getCreditHours() != null ? course.getCreditHours() : 0)
                        .sum());
                    
                    byCategory.put(category.name(), categoryStats);
                }
            }
            counts.put("byCategory", byCategory);
            
            // Count by semester
            Map<String, Object> bySemester = new HashMap<>();
            Map<String, List<Course>> coursesBySemester = allCourses.stream()
                .filter(course -> course.getSemester() != null && course.getAcademicYear() != null)
                .collect(Collectors.groupingBy(course -> course.getAcademicYear() + " " + course.getSemester()));
            
            for (Map.Entry<String, List<Course>> entry : coursesBySemester.entrySet()) {
                List<Course> semesterCourses = entry.getValue();
                Map<String, Object> semesterStats = new HashMap<>();
                semesterStats.put("total", semesterCourses.size());
                semesterStats.put("passed", (int) semesterCourses.stream().filter(Course::isPassed).count());
                semesterStats.put("failed", (int) semesterCourses.stream().filter(Course::isFailed).count());
                semesterStats.put("credits", semesterCourses.stream()
                    .filter(Course::isPassed)
                    .mapToInt(course -> course.getCreditHours() != null ? course.getCreditHours() : 0)
                    .sum());
                
                bySemester.put(entry.getKey(), semesterStats);
            }
            counts.put("bySemester", bySemester);
            
            // Count by academic year
            Map<String, Object> byYear = new HashMap<>();
            Map<String, List<Course>> coursesByYear = allCourses.stream()
                .filter(course -> course.getAcademicYear() != null)
                .collect(Collectors.groupingBy(Course::getAcademicYear));
            
            for (Map.Entry<String, List<Course>> entry : coursesByYear.entrySet()) {
                List<Course> yearCourses = entry.getValue();
                Map<String, Object> yearStats = new HashMap<>();
                yearStats.put("total", yearCourses.size());
                yearStats.put("passed", (int) yearCourses.stream().filter(Course::isPassed).count());
                yearStats.put("failed", (int) yearCourses.stream().filter(Course::isFailed).count());
                yearStats.put("credits", yearCourses.stream()
                    .filter(Course::isPassed)
                    .mapToInt(course -> course.getCreditHours() != null ? course.getCreditHours() : 0)
                    .sum());
                
                byYear.put(entry.getKey(), yearStats);
            }
            counts.put("byYear", byYear);
            
            // Credit statistics
            int totalCreditsAttempted = allCourses.stream()
                .mapToInt(course -> course.getCreditHours() != null ? course.getCreditHours() : 0)
                .sum();
            int totalCreditsEarned = allCourses.stream()
                .filter(Course::isPassed)
                .mapToInt(course -> course.getCreditHours() != null ? course.getCreditHours() : 0)
                .sum();
                
            counts.put("totalCreditsAttempted", totalCreditsAttempted);
            counts.put("totalCreditsEarned", totalCreditsEarned);
            counts.put("creditEfficiency", totalCreditsAttempted > 0 ? 
                Math.round(((double) totalCreditsEarned / totalCreditsAttempted) * 100.0) : 0);
            
            // Unique courses (handling retakes)
            Set<String> uniqueCourseCodes = allCourses.stream()
                .map(Course::getCourseCode)
                .filter(code -> code != null)
                .collect(Collectors.toSet());
            counts.put("uniqueCourses", uniqueCourseCodes.size());
            
            // Recent performance (last semester)
            String lastSemester = coursesBySemester.keySet().stream()
                .sorted(Collections.reverseOrder())
                .findFirst()
                .orElse("Unknown");
            
            if (!lastSemester.equals("Unknown")) {
                List<Course> lastSemesterCourses = coursesBySemester.get(lastSemester);
                Map<String, Object> recentPerformance = new HashMap<>();
                recentPerformance.put("semester", lastSemester);
                recentPerformance.put("courses", lastSemesterCourses.size());
                recentPerformance.put("passed", (int) lastSemesterCourses.stream().filter(Course::isPassed).count());
                recentPerformance.put("failed", (int) lastSemesterCourses.stream().filter(Course::isFailed).count());
                counts.put("recentPerformance", recentPerformance);
            }
            
            return ResponseEntity.ok(ApiResponse.success(counts, "Course counts retrieved successfully"));
            
        } catch (Exception e) {
            logger.error("Error getting course counts for student {}: {}", studentId, e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Error getting course counts: " + e.getMessage()));
        }
    }

    /**
     * Helper method to check if courses match
     */
    private boolean coursesMatch(String course1, String course2) {
        if (course1 == null || course2 == null) return false;
        String c1 = course1.trim().toLowerCase().replaceAll("\\s+", "");
        String c2 = course2.trim().toLowerCase().replaceAll("\\s+", "");
        return c1.equals(c2) || c1.contains(c2) || c2.contains(c1);
    }

    /**
     * Health check endpoint
     * @return Service status
     */
    @GetMapping("/health")
    public ResponseEntity<ApiResponse<String>> healthCheck() {
        return ResponseEntity.ok(ApiResponse.success("OK", "Service is running"));
    }
    
    /**
     * Global exception handler for this controller
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<String>> handleException(Exception e) {
        logger.error("Unhandled exception in TranscriptController", e);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.error("An unexpected error occurred: " + e.getMessage()));
    }
}
