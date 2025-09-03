package rw.ac.auca.path2Grad.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import rw.ac.auca.path2Grad.model.Course;
import rw.ac.auca.path2Grad.model.CourseStatus;
import rw.ac.auca.path2Grad.model.Transcript;
import rw.ac.auca.path2Grad.service.CurriculumService;
import rw.ac.auca.path2Grad.service.TranscriptService;

import java.util.*;

@Controller
@RequestMapping("/curriculum")
public class CurriculumComparisonController {

    @Autowired
    private CurriculumService curriculumService;

    @Autowired
    private TranscriptService transcriptService;

    @GetMapping
    public String curriculumHome(Model model) {
        model.addAttribute("totalSemesters", curriculumService.getTotalSemesters());
        model.addAttribute("totalCredits", curriculumService.getTotalCreditsRequired());
        return "curriculum/index";
    }

    @GetMapping("/comparison/{studentId}")
    public String showComparison(@PathVariable String studentId, Model model) {
        try {
            // Get student transcript
            Transcript transcript = transcriptService.getStudentTranscript(studentId);
            
            // Get all student courses
            List<Course> studentCourses = transcript.getCourses();
            
            // Create semester comparison data
            Map<Integer, SemesterComparison> semesterComparisons = new LinkedHashMap<>();
            
            for (int semester = 1; semester <= curriculumService.getTotalSemesters(); semester++) {
                List<CurriculumService.CurriculumCourse> requiredCourses = 
                    curriculumService.getSemesterCurriculum(semester);
                
                SemesterComparison comparison = new SemesterComparison();
                comparison.setSemester(semester);
                comparison.setRequiredCourses(requiredCourses);
                comparison.setCompletedCourses(new ArrayList<>());
                comparison.setMissingCourses(new ArrayList<>());
                
                int totalCredits = 0;
                int completedCredits = 0;
                
                for (CurriculumService.CurriculumCourse required : requiredCourses) {
                    totalCredits += required.getCredits();
                    
                    // Check if student has completed this course
                    Optional<Course> completed = studentCourses.stream()
                        .filter(course -> coursesMatch(course, required))
                        .filter(course -> course.getStatus() == CourseStatus.PASSED)
                        .findFirst();
                    
                    if (completed.isPresent()) {
                        comparison.getCompletedCourses().add(completed.get());
                        completedCredits += required.getCredits();
                    } else {
                        comparison.getMissingCourses().add(required);
                    }
                }
                
                comparison.setTotalCredits(totalCredits);
                comparison.setCompletedCredits(completedCredits);
                comparison.setCompletionPercentage(totalCredits > 0 ? 
                    (double) completedCredits / totalCredits * 100 : 0);
                
                semesterComparisons.put(semester, comparison);
            }
            
            // Calculate overall statistics
            int totalRequiredCredits = curriculumService.getTotalCreditsRequired();
            int totalCompletedCredits = transcript.getTotalCreditsEarned();
            double overallCompletion = (double) totalCompletedCredits / totalRequiredCredits * 100;
            
            // Add attributes to model
            model.addAttribute("studentName", transcript.getStudentRecord().getStudentName());
            model.addAttribute("studentId", studentId);
            model.addAttribute("semesterComparisons", semesterComparisons);
            model.addAttribute("totalRequiredCredits", totalRequiredCredits);
            model.addAttribute("totalCompletedCredits", totalCompletedCredits);
            model.addAttribute("creditsRemaining", totalRequiredCredits - totalCompletedCredits);
            model.addAttribute("overallCompletion", overallCompletion);
            model.addAttribute("cumulativeGpa", transcript.getCumulativeGpa());
            
            return "curriculum/comparison";
            
        } catch (Exception e) {
            model.addAttribute("error", "Failed to load curriculum comparison: " + e.getMessage());
            return "error";
        }
    }
    
    private boolean coursesMatch(Course studentCourse, CurriculumService.CurriculumCourse curriculumCourse) {
        if (studentCourse == null || curriculumCourse == null) return false;
        
        String studentCode = normalize(studentCourse.getCourseCode());
        String studentName = normalize(studentCourse.getCourseName());
        String curriculumCode = normalize(curriculumCourse.getCode());
        String curriculumName = normalize(curriculumCourse.getName());
        
        // Exact code match
        if (studentCode.equals(curriculumCode)) return true;
        
        // Partial code match (prefix)
        if (studentCode.length() >= 4 && curriculumCode.length() >= 4) {
            String studentPrefix = studentCode.substring(0, 4);
            String curriculumPrefix = curriculumCode.substring(0, 4);
            if (studentPrefix.equals(curriculumPrefix)) return true;
        }
        
        // Name similarity match
        if (studentName.contains(curriculumName) || curriculumName.contains(studentName)) {
            return true;
        }
        
        return false;
    }
    
    private String normalize(String text) {
        if (text == null) return "";
        return text.toLowerCase().replaceAll("[^a-z0-9]", "");
    }
    
    // Inner class for semester comparison data
    public static class SemesterComparison {
        private int semester;
        private List<CurriculumService.CurriculumCourse> requiredCourses;
        private List<Course> completedCourses;
        private List<CurriculumService.CurriculumCourse> missingCourses;
        private int totalCredits;
        private int completedCredits;
        private double completionPercentage;
        
        // Getters and setters
        public int getSemester() { return semester; }
        public void setSemester(int semester) { this.semester = semester; }
        
        public List<CurriculumService.CurriculumCourse> getRequiredCourses() { return requiredCourses; }
        public void setRequiredCourses(List<CurriculumService.CurriculumCourse> requiredCourses) { this.requiredCourses = requiredCourses; }
        
        public List<Course> getCompletedCourses() { return completedCourses; }
        public void setCompletedCourses(List<Course> completedCourses) { this.completedCourses = completedCourses; }
        
        public List<CurriculumService.CurriculumCourse> getMissingCourses() { return missingCourses; }
        public void setMissingCourses(List<CurriculumService.CurriculumCourse> missingCourses) { this.missingCourses = missingCourses; }
        
        public int getTotalCredits() { return totalCredits; }
        public void setTotalCredits(int totalCredits) { this.totalCredits = totalCredits; }
        
        public int getCompletedCredits() { return completedCredits; }
        public void setCompletedCredits(int completedCredits) { this.completedCredits = completedCredits; }
        
        public double getCompletionPercentage() { return completionPercentage; }
        public void setCompletionPercentage(double completionPercentage) { this.completionPercentage = completionPercentage; }
    }
}
