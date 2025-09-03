package rw.ac.auca.path2Grad.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import rw.ac.auca.path2Grad.model.*;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Service for analyzing transcripts and providing academic insights
 */
@Service
public class AnalysisService {
    
    private static final Logger logger = LoggerFactory.getLogger(AnalysisService.class);
    
    private final CurriculumService curriculumService;
    
    // AUCA Software Engineering graduation requirements (based on actual curriculum)
    private static final int MINIMUM_TOTAL_CREDITS = 137;
    private static final double MINIMUM_GPA = 2.0;
    
    public AnalysisService(CurriculumService curriculumService) {
        this.curriculumService = curriculumService;
    }
    
    /**
     * Perform comprehensive analysis of a student's transcript
     * @param transcript The student's transcript
     * @return Detailed GPA and graduation analysis
     */
    public GpaAnalysis analyzeTranscript(Transcript transcript) {
        logger.info("Starting transcript analysis for student: {}", 
                   transcript.getStudentRecord().getStudentName());
        
        GpaAnalysis analysis = new GpaAnalysis();
        
        // Basic academic metrics
        calculateBasicMetrics(transcript, analysis);
        
        // Course categorization and progress
        analyzeCourseProgress(transcript, analysis);
        
        // Semester-by-semester analysis
        analyzeSemesterGpas(transcript, analysis);
        
        // Graduation readiness assessment
        assessGraduationReadiness(transcript, analysis);
        
        // Generate warnings and recommendations
        generateWarningsAndRecommendations(analysis);
        
        logger.info("Completed transcript analysis for student: {}", 
                   transcript.getStudentRecord().getStudentName());
        
        return analysis;
    }
    
    /**
     * Calculate basic academic metrics
     */
    private void calculateBasicMetrics(Transcript transcript, GpaAnalysis analysis) {
        List<Course> allCourses = transcript.getCourses();
        
        // Set basic counts using curriculum service
        int totalCreditsRequired = curriculumService.getTotalCreditsRequired();
        analysis.setTotalCreditsEarned(transcript.getTotalCreditsEarned());
        analysis.setTotalCreditsAttempted(transcript.getTotalCreditsAttempted());
        analysis.setCumulativeGpa(transcript.getCumulativeGpa());
        analysis.setTotalCreditsNeeded(totalCreditsRequired);
        analysis.setCreditsRemaining(Math.max(0, totalCreditsRequired - transcript.getTotalCreditsEarned()));
        
        // Add comprehensive course counting
        addCourseCounts(transcript, analysis);
        
        // Categorize courses
        analysis.setPassedCourses(transcript.getPassedCourses());
        analysis.setFailedCourses(transcript.getFailedCourses());
        analysis.setInProgressCourses(transcript.getInProgressCourses());
        
        // Find repeat courses
        analysis.setRepeatCourses(findRepeatCourses(allCourses));
        
        // Calculate major GPA (courses in major core category)
        Double majorGpa = calculateMajorGpa(allCourses);
        analysis.setMajorGpa(majorGpa);
        
        logger.debug("Basic metrics calculated - GPA: {}, Credits: {}/{}", 
                    analysis.getCumulativeGpa(), analysis.getTotalCreditsEarned(), MINIMUM_TOTAL_CREDITS);
    }
    
    /**
     * Analyze progress in different course categories
     */
    private void analyzeCourseProgress(Transcript transcript, GpaAnalysis analysis) {
        Map<CourseCategory, CategoryProgress> categoryProgress = new HashMap<>();
        
        // Group courses by category
        Map<CourseCategory, List<Course>> coursesByCategory = transcript.getCourses().stream()
                .filter(course -> course.getCategoryType() != null)
                .collect(Collectors.groupingBy(Course::getCategoryType));
        
        // Analyze each category
        for (CourseCategory category : CourseCategory.values()) {
            List<Course> categoryCourses = coursesByCategory.getOrDefault(category, new ArrayList<>());
            int requiredCredits = getRequiredCreditsForCategory(category);
            int completedCredits = categoryCourses.stream()
                    .filter(Course::isPassed)
                    .mapToInt(course -> course.getCreditHours() != null ? course.getCreditHours() : 0)
                    .sum();
            
            CategoryProgress progress = new CategoryProgress(category, requiredCredits, completedCredits);
            progress.setCoursesCompleted(Math.toIntExact(categoryCourses.stream().filter(Course::isPassed).count()));
            
            categoryProgress.put(category, progress);
        }
        
        analysis.setCategoryProgress(categoryProgress);
        
        logger.debug("Course progress analyzed for {} categories", categoryProgress.size());
    }
    
    /**
     * Analyze semester-by-semester GPA trends
     */
    private void analyzeSemesterGpas(Transcript transcript, GpaAnalysis analysis) {
        Map<String, Double> semesterGpas = new HashMap<>();
        
        // Group courses by semester and year
        Map<String, List<Course>> coursesBySemester = transcript.getCourses().stream()
                .filter(course -> course.getSemester() != null && course.getAcademicYear() != null)
                .collect(Collectors.groupingBy(course -> 
                    course.getAcademicYear() + " " + course.getSemester()));
        
        // Calculate GPA for each semester
        for (Map.Entry<String, List<Course>> entry : coursesBySemester.entrySet()) {
            String semester = entry.getKey();
            List<Course> courses = entry.getValue();
            
            double semesterGpa = calculateGpaForCourses(courses);
            semesterGpas.put(semester, semesterGpa);
        }
        
        analysis.setSemesterGpas(semesterGpas);
        
        // Set last semester GPA
        String lastSemester = semesterGpas.keySet().stream()
                .max(String::compareTo)
                .orElse(null);
        
        if (lastSemester != null) {
            analysis.setLastSemesterGpa(semesterGpas.get(lastSemester));
        }
        
        logger.debug("Analyzed {} semesters", semesterGpas.size());
    }
    
    /**
     * Assess graduation readiness
     */
    private void assessGraduationReadiness(Transcript transcript, GpaAnalysis analysis) {
        GraduationStatus status = GraduationStatus.UNKNOWN;
        
        boolean hasMinimumCredits = analysis.getTotalCreditsEarned() >= MINIMUM_TOTAL_CREDITS;
        boolean hasMinimumGpa = analysis.getCumulativeGpa() != null && analysis.getCumulativeGpa() >= MINIMUM_GPA;
        boolean hasNoFailedCourses = analysis.getFailedCourses().isEmpty();
        boolean hasRequiredCategories = checkRequiredCategories(analysis.getCategoryProgress());
        
        if (hasMinimumCredits && hasMinimumGpa && hasNoFailedCourses && hasRequiredCategories) {
            status = GraduationStatus.ELIGIBLE;
        } else if (!hasNoFailedCourses) {
            status = GraduationStatus.FAILED_COURSES;
        } else if (!hasMinimumGpa) {
            status = GraduationStatus.AT_RISK;
        } else if (!hasMinimumCredits || !hasRequiredCategories) {
            status = GraduationStatus.REQUIREMENTS_INCOMPLETE;
        } else {
            // Calculate progress percentage to determine if on track
            double progressPercentage = analysis.getCompletionPercentage();
            if (progressPercentage >= 80) {
                status = GraduationStatus.ON_TRACK;
            } else {
                status = GraduationStatus.BEHIND;
            }
        }
        
        analysis.setGraduationStatus(status);
        
        // Estimate graduation semester
        estimateGraduationSemester(analysis);
        
        logger.debug("Graduation status assessed: {}", status);
    }
    
    /**
     * Add comprehensive course counting to analysis
     */
    private void addCourseCounts(Transcript transcript, GpaAnalysis analysis) {
        List<Course> allCourses = transcript.getCourses();
        
        if (allCourses == null || allCourses.isEmpty()) {
            logger.warn("No courses found for course counting");
            return;
        }
        
        // Basic course counts
        int totalCourses = allCourses.size();
        int passedCourses = (int) allCourses.stream().filter(Course::isPassed).count();
        int failedCourses = (int) allCourses.stream().filter(Course::isFailed).count();
        int inProgressCourses = (int) allCourses.stream()
            .filter(course -> !course.isPassed() && !course.isFailed()).count();
        
        logger.info("Course counts - Total: {}, Passed: {}, Failed: {}, In Progress: {}", 
                   totalCourses, passedCourses, failedCourses, inProgressCourses);
        
        // Count courses by category
        Map<CourseCategory, Integer> coursesByCategory = new HashMap<>();
        for (CourseCategory category : CourseCategory.values()) {
            int count = (int) allCourses.stream()
                .filter(course -> category.equals(course.getCategoryType()))
                .count();
            coursesByCategory.put(category, count);
        }
        
        // Count courses by semester/year
        Map<String, Integer> coursesBySemester = allCourses.stream()
            .filter(course -> course.getSemester() != null && course.getAcademicYear() != null)
            .collect(Collectors.groupingBy(
                course -> course.getAcademicYear() + " " + course.getSemester(),
                Collectors.collectingAndThen(Collectors.toList(), List::size)
            ));
        
        // Count courses by academic year
        Map<String, Integer> coursesByYear = allCourses.stream()
            .filter(course -> course.getAcademicYear() != null)
            .collect(Collectors.groupingBy(
                Course::getAcademicYear,
                Collectors.collectingAndThen(Collectors.toList(), List::size)
            ));
        
        // Count retaken courses
        int retakenCourses = (int) allCourses.stream()
            .filter(Course::getIsRetake)
            .count();
        
        // Find unique course codes (to handle retakes)
        Set<String> uniqueCourseCodes = allCourses.stream()
            .map(Course::getCourseCode)
            .filter(code -> code != null)
            .collect(Collectors.toSet());
        
        logger.info("Advanced counts - Unique courses: {}, Retaken: {}, Categories: {}, Years: {}", 
                   uniqueCourseCodes.size(), retakenCourses, coursesByCategory.size(), coursesByYear.size());
        
        // Store counts in analysis (we'll need to add these fields to GpaAnalysis)
        // For now, log the information
        logger.info("Courses by category: {}", coursesByCategory);
        logger.info("Courses by semester: {}", coursesBySemester);
        logger.info("Courses by year: {}", coursesByYear);
    }

    /**
     * Generate warnings and recommendations
     */
    private void generateWarningsAndRecommendations(GpaAnalysis analysis) {
        List<String> warnings = new ArrayList<>();
        List<String> recommendations = new ArrayList<>();
        
        // GPA warnings
        if (analysis.getCumulativeGpa() != null) {
            if (analysis.getCumulativeGpa() < 2.0) {
                warnings.add("GPA below minimum requirement (2.0) - at risk of academic probation");
                recommendations.add("Focus on improving grades in current courses and consider retaking failed courses");
            } else if (analysis.getCumulativeGpa() < 2.5) {
                warnings.add("GPA is low - consider strategies to improve academic performance");
                recommendations.add("Meet with academic advisor to discuss study strategies and course load");
            }
        }
        
        // Failed courses warnings
        if (!analysis.getFailedCourses().isEmpty()) {
            warnings.add("You have " + analysis.getFailedCourses().size() + " failed course(s) that need to be retaken");
            recommendations.add("Prioritize retaking failed courses, especially those required for your major");
        }
        
        // Credit warnings based on actual curriculum requirements
        if (analysis.getCreditsRemaining() > 30) {
            warnings.add("You need " + analysis.getCreditsRemaining() + " more credits - this may affect graduation timeline");
            recommendations.add("Consider taking additional courses or summer sessions to stay on track");
        }
        
        // Generate specific recommendations based on missing curriculum courses
        List<CurriculumService.CurriculumCourse> missingCourses = curriculumService.getMissingCourses(analysis.getPassedCourses());
        
        if (!missingCourses.isEmpty()) {
            // Group missing courses by category for better recommendations
            Map<CourseCategory, List<CurriculumService.CurriculumCourse>> missingByCategory = 
                missingCourses.stream().collect(Collectors.groupingBy(CurriculumService.CurriculumCourse::getCategory));
            
            // Generate specific recommendations based on missing courses
            for (Map.Entry<CourseCategory, List<CurriculumService.CurriculumCourse>> entry : missingByCategory.entrySet()) {
                CourseCategory category = entry.getKey();
                List<CurriculumService.CurriculumCourse> missing = entry.getValue();
                int missingCredits = missing.stream().mapToInt(CurriculumService.CurriculumCourse::getCredits).sum();
                
                if (missingCredits > 0) {
                    warnings.add("Missing " + missingCredits + " credits in " + category.name().replace("_", " "));
                    
                    // Generate specific course recommendations
                    switch (category) {
                        case GENERAL_EDUCATION:
                            List<String> genEdCourses = missing.stream()
                                .limit(5) // Show top 5 missing courses
                                .map(course -> course.getCode() + " - " + course.getName())
                                .collect(Collectors.toList());
                            recommendations.add("Complete General Education requirements: " + String.join(", ", genEdCourses));
                            break;
                            
                        case MAJOR_CORE:
                            List<String> majorCourses = missing.stream()
                                .limit(5) // Show top 5 missing courses
                                .map(course -> course.getCode() + " - " + course.getName())
                                .collect(Collectors.toList());
                            recommendations.add("Essential Major Core courses to complete: " + String.join(", ", majorCourses));
                            break;
                            
                        case LANGUAGE_REQUIREMENT:
                            recommendations.add("Complete English language requirements - focus on Academic English Writing");
                            break;
                            
                        case INTERNSHIP:
                            recommendations.add("Plan for internship requirement - contact career services for opportunities");
                            break;
                            
                        case CAPSTONE:
                            recommendations.add("Prepare for Final Project - typically completed in your final semester");
                            break;
                            
                        default:
                            break;
                    }
                }
            }
        }
        
        // Contextual recommendations based on student's current situation
        if (analysis.getCumulativeGpa() != null) {
            if (analysis.getCumulativeGpa() >= 3.5) {
                recommendations.add("Excellent academic performance! Consider applying for Dean's List recognition");
            } else if (analysis.getCumulativeGpa() >= 3.0) {
                recommendations.add("Good academic standing. Consider challenging yourself with advanced courses");
            } else if (analysis.getCumulativeGpa() >= 2.5) {
                recommendations.add("Meet with your academic advisor to discuss study strategies and course planning");
            }
        }
        
        // Graduation timeline recommendations
        if (analysis.getGraduationStatus() == GraduationStatus.ON_TRACK) {
            recommendations.add("You're on track for graduation! Continue maintaining good academic standing");
        } else if (analysis.getGraduationStatus() == GraduationStatus.BEHIND) {
            recommendations.add("Consider summer courses or increased course load to catch up");
        }
        
        // Credit-based recommendations
        if (analysis.getCompletionPercentage() != null) {
            if (analysis.getCompletionPercentage() > 75) {
                recommendations.add("You're in your final stretch! Focus on remaining requirements and consider career preparation");
            } else if (analysis.getCompletionPercentage() > 50) {
                recommendations.add("Halfway there! This is a good time to consider internships and career planning");
            } else if (analysis.getCompletionPercentage() > 25) {
                recommendations.add("Build a strong foundation by focusing on core requirements and maintaining good grades");
            }
        }
        
        analysis.setWarnings(warnings);
        analysis.setRecommendations(recommendations);
        
        logger.debug("Generated {} warnings and {} recommendations", warnings.size(), recommendations.size());
    }
    
    /**
     * Find courses that have been repeated
     */
    private List<Course> findRepeatCourses(List<Course> courses) {
        Map<String, List<Course>> coursesByCode = courses.stream()
                .collect(Collectors.groupingBy(Course::getCourseCode));
        
        return coursesByCode.values().stream()
                .filter(courseList -> courseList.size() > 1)
                .flatMap(Collection::stream)
                .collect(Collectors.toList());
    }
    
    /**
     * Calculate GPA for a specific list of courses
     */
    private double calculateGpaForCourses(List<Course> courses) {
        List<Course> gradedCourses = courses.stream()
                .filter(course -> course.getGradePoints() != null && course.getCreditHours() != null)
                .filter(course -> course.getStatus() != CourseStatus.WITHDRAWN)
                .collect(Collectors.toList());
        
        if (gradedCourses.isEmpty()) return 0.0;
        
        double totalQualityPoints = gradedCourses.stream()
                .mapToDouble(Course::getQualityPoints)
                .sum();
        
        int totalCredits = gradedCourses.stream()
                .mapToInt(Course::getCreditHours)
                .sum();
        
        return totalCredits > 0 ? Math.round((totalQualityPoints / totalCredits) * 100.0) / 100.0 : 0.0;
    }
    
    /**
     * Calculate major GPA
     */
    private Double calculateMajorGpa(List<Course> courses) {
        List<Course> majorCourses = courses.stream()
                .filter(course -> course.getCategoryType() == CourseCategory.MAJOR_CORE ||
                                course.getCategoryType() == CourseCategory.MAJOR_ELECTIVE)
                .collect(Collectors.toList());
        
        return calculateGpaForCourses(majorCourses);
    }
    
    /**
     * Get required credits for a category (AUCA-specific requirements)
     */
    private int getRequiredCreditsForCategory(CourseCategory category) {
        // Use curriculum service to get actual requirements
        return curriculumService.getCreditsByCategory(category);
    }
    
    /**
     * Check if required categories are satisfied
     */
    private boolean checkRequiredCategories(Map<CourseCategory, CategoryProgress> categoryProgress) {
        if (categoryProgress == null) return false;
        
        // Check essential categories using curriculum requirements
        CategoryProgress genEd = categoryProgress.get(CourseCategory.GENERAL_EDUCATION);
        CategoryProgress majorCore = categoryProgress.get(CourseCategory.MAJOR_CORE);
        
        int genEdRequired = curriculumService.getCreditsByCategory(CourseCategory.GENERAL_EDUCATION);
        int majorRequired = curriculumService.getCreditsByCategory(CourseCategory.MAJOR_CORE);
        
        boolean genEdComplete = genEd != null && genEd.getCompletedCredits() >= genEdRequired;
        boolean majorComplete = majorCore != null && majorCore.getCompletedCredits() >= majorRequired;
        
        return genEdComplete && majorComplete;
    }
    
    /**
     * Estimate graduation semester based on current progress
     */
    private void estimateGraduationSemester(GpaAnalysis analysis) {
        if (analysis.getCreditsRemaining() <= 0) {
            analysis.setEstimatedGraduationSemester("Eligible Now");
            return;
        }
        
        // Assume 15 credits per semester
        int semestersRemaining = (int) Math.ceil(analysis.getCreditsRemaining() / 15.0);
        
        // Add failed courses impact
        if (!analysis.getFailedCourses().isEmpty()) {
            semestersRemaining += 1; // Add one semester for retakes
        }
        
        if (semestersRemaining <= 1) {
            analysis.setEstimatedGraduationSemester("Next Semester");
        } else if (semestersRemaining <= 2) {
            analysis.setEstimatedGraduationSemester("Within 1 Year");
        } else if (semestersRemaining <= 4) {
            analysis.setEstimatedGraduationSemester("Within 2 Years");
        } else {
            analysis.setEstimatedGraduationSemester("More than 2 Years");
        }
    }
}
