package rw.ac.auca.path2Grad.service;

import org.springframework.stereotype.Service;
import rw.ac.auca.path2Grad.model.Course;
import rw.ac.auca.path2Grad.model.CourseCategory;

import java.util.*;

/**
 * Service for managing AUCA Software Engineering curriculum data
 * Contains the official semester-by-semester course requirements
 */
@Service
public class CurriculumService {

    private final Map<Integer, List<CurriculumCourse>> curriculum;
    private final Map<String, CurriculumCourse> courseMap;

    public CurriculumService() {
        this.curriculum = initializeCurriculum();
        this.courseMap = createCourseMap();
    }

    /**
     * Initialize the complete AUCA Software Engineering curriculum
     */
    private Map<Integer, List<CurriculumCourse>> initializeCurriculum() {
        Map<Integer, List<CurriculumCourse>> curriculum = new HashMap<>();

        // Semester 1 (16 credits)
        curriculum.put(1, Arrays.asList(
                new CurriculumCourse("AMAT 111", "Applied Mathematics", 3, CourseCategory.GENERAL_EDUCATION),
                new CurriculumCourse("INSY 118", "Introduction to Computer Applications", 3, CourseCategory.MAJOR_CORE),
                new CurriculumCourse("EDRM 113", "Study and Research Methods", 2, CourseCategory.GENERAL_EDUCATION),
                new CurriculumCourse("ENGL 115", "General English", 3, CourseCategory.LANGUAGE_REQUIREMENT),
                new CurriculumCourse("RELB 116", "Introduction to Bible Study", 2, CourseCategory.GENERAL_EDUCATION),
                new CurriculumCourse("ACCT 112", "Principles of Accounting I", 3, CourseCategory.GENERAL_EDUCATION)
        ));

        // Semester 2 (19 credits)
        curriculum.put(2, Arrays.asList(
                new CurriculumCourse("STAT 122", "Descriptive statistics", 3, CourseCategory.GENERAL_EDUCATION),
                new CurriculumCourse("INSY 227", "Introduction to Computer Programming", 4, CourseCategory.MAJOR_CORE),
                new CurriculumCourse("HLTH 125", "Health Principles", 2, CourseCategory.GENERAL_EDUCATION),
                new CurriculumCourse("MATH 126", "Multivariable Calculus and ODE", 4, CourseCategory.GENERAL_EDUCATION),
                new CurriculumCourse("MATH 127", "Digital Computer Fundamentals", 3, CourseCategory.MAJOR_CORE),
                new CurriculumCourse("INSY 214", "Computer Maintenance", 3, CourseCategory.MAJOR_CORE)
        ));

        // Semester 3 (19 credits)
        curriculum.put(3, Arrays.asList(
                new CurriculumCourse("ENGL 124", "Academic English Writing", 3, CourseCategory.LANGUAGE_REQUIREMENT),
                new CurriculumCourse("INSY 228", "Programming with C", 4, CourseCategory.MAJOR_CORE),
                new CurriculumCourse("INSY 321", "Software Engineering", 3, CourseCategory.MAJOR_CORE),
                new CurriculumCourse("INSY 229", "Computer Networks", 4, CourseCategory.MAJOR_CORE),
                new CurriculumCourse("STAT 223", "Statistics and Probability", 3, CourseCategory.GENERAL_EDUCATION),
                new CurriculumCourse("RELB 227", "Philosophy, Science and Religion", 2, CourseCategory.GENERAL_EDUCATION)
        ));

        // Semester 4 (17 credits)
        curriculum.put(4, Arrays.asList(
                new CurriculumCourse("INSY 230", "Object-Oriented Programming", 4, CourseCategory.MAJOR_CORE),
                new CurriculumCourse("INSY 217", "Database Management Systems (DBMS)", 3, CourseCategory.MAJOR_CORE),
                new CurriculumCourse("INSY 329", "Operating Systems", 4, CourseCategory.MAJOR_CORE),
                new CurriculumCourse("SENG 224", "Theory of Computation", 3, CourseCategory.MAJOR_CORE),
                new CurriculumCourse("SENG 225", "Requirements Engineering", 3, CourseCategory.MAJOR_CORE)
        ));

        // Semester 5 (19 credits)
        curriculum.put(5, Arrays.asList(
                new CurriculumCourse("INSY 417", "Java Programming", 4, CourseCategory.MAJOR_CORE),
                new CurriculumCourse("INSY 8313", "Management Information System(MIS)", 3, CourseCategory.MAJOR_CORE),
                new CurriculumCourse("RELB 317", "Bible Doctrines", 3, CourseCategory.GENERAL_EDUCATION),
                new CurriculumCourse("INSY 8311", "Data Base development with PL/SQL", 4, CourseCategory.MAJOR_CORE),
                new CurriculumCourse("SENG 8315", "Software Project Management", 3, CourseCategory.MAJOR_CORE),
                new CurriculumCourse("INSY 8314", "Web Design", 2, CourseCategory.MAJOR_CORE)
        ));

        // Semester 6 (18 credits)
        curriculum.put(6, Arrays.asList(
                new CurriculumCourse("SENG 8325", "Software Testing Techniques", 3, CourseCategory.MAJOR_CORE),
                new CurriculumCourse("SENG 8324", "Software Modeling & Design", 4, CourseCategory.MAJOR_CORE),
                new CurriculumCourse("INSY 310", "Data Structures and Algorithm", 4, CourseCategory.MAJOR_CORE),
                new CurriculumCourse("INSY 413", "Web Technology and Internet", 4, CourseCategory.MAJOR_CORE),
                new CurriculumCourse("COSC 417", "Linux programming", 3, CourseCategory.MAJOR_CORE)
        ));

        // Semester 7 (16 credits)
        curriculum.put(7, Arrays.asList(
                new CurriculumCourse("SENG 8424", "Software Quality Assurance", 3, CourseCategory.MAJOR_CORE),
                new CurriculumCourse("INSY 8417", "Dot Net", 4, CourseCategory.MAJOR_CORE),
                new CurriculumCourse("INSY 8413", "Introduction to Big Data", 3, CourseCategory.MAJOR_CORE),
                new CurriculumCourse("SENG 421", "Software Security", 3, CourseCategory.MAJOR_CORE),
                new CurriculumCourse("INSY 429", "Mobile programming", 3, CourseCategory.MAJOR_CORE)
        ));

        // Semester 8 (13 credits)
        curriculum.put(8, Arrays.asList(
                new CurriculumCourse("SENG 8415", "Best Programming Practice & Design Patterns", 3, CourseCategory.MAJOR_CORE),
                new CurriculumCourse("SENG 8499", "Final Project", 6, CourseCategory.CAPSTONE),
                new CurriculumCourse("INSY 8421", "Internship", 4, CourseCategory.INTERNSHIP)
        ));

        return curriculum;
    }

    /**
     * Create a map for quick course lookups
     */
    private Map<String, CurriculumCourse> createCourseMap() {
        Map<String, CurriculumCourse> map = new HashMap<>();
        for (List<CurriculumCourse> semesterCourses : curriculum.values()) {
            for (CurriculumCourse course : semesterCourses) {
                map.put(course.getCode(), course);
                // Also add variants without spaces for better matching
                map.put(course.getCode().replaceAll("\\s+", ""), course);
            }
        }
        return map;
    }

    /**
     * Get curriculum for a specific semester
     */
    public List<CurriculumCourse> getSemesterCurriculum(int semester) {
        return curriculum.getOrDefault(semester, Collections.emptyList());
    }

    /**
     * Get the complete curriculum
     */
    public Map<Integer, List<CurriculumCourse>> getCompleteCurriculum() {
        return Collections.unmodifiableMap(curriculum);
    }

    /**
     * Find curriculum course by code
     */
    public CurriculumCourse findCourseByCode(String courseCode) {
        if (courseCode == null) return null;
        
        // Try exact match first
        CurriculumCourse course = courseMap.get(courseCode.trim());
        if (course != null) return course;
        
        // Try without spaces
        course = courseMap.get(courseCode.replaceAll("\\s+", ""));
        if (course != null) return course;
        
        // Try partial matching for cases where student transcript has different format
        for (String key : courseMap.keySet()) {
            if (key.contains(courseCode.trim()) || courseCode.trim().contains(key)) {
                return courseMap.get(key);
            }
        }
        
        return null;
    }

    /**
     * Get total credits required for graduation
     */
    public int getTotalCreditsRequired() {
        return curriculum.values().stream()
                .flatMap(List::stream)
                .mapToInt(CurriculumCourse::getCredits)
                .sum();
    }

    /**
     * Get total number of semesters
     */
    public int getTotalSemesters() {
        return curriculum.size();
    }

    /**
     * Get credits by category
     */
    public int getCreditsByCategory(CourseCategory category) {
        return curriculum.values().stream()
                .flatMap(List::stream)
                .filter(course -> course.getCategory() == category)
                .mapToInt(CurriculumCourse::getCredits)
                .sum();
    }

    /**
     * Check if a student course matches curriculum requirements
     */
    public boolean isRequiredCourse(Course studentCourse) {
        return findCourseByCode(studentCourse.getCourseCode()) != null;
    }

    /**
     * Get missing courses for the student
     */
    public List<CurriculumCourse> getMissingCourses(List<Course> completedCourses) {
        Set<String> completedCodes = new HashSet<>();
        for (Course course : completedCourses) {
            if (course.getStatus().name().equals("PASSED")) {
                completedCodes.add(course.getCourseCode().trim());
                completedCodes.add(course.getCourseCode().replaceAll("\\s+", ""));
            }
        }

        List<CurriculumCourse> missing = new ArrayList<>();
        for (List<CurriculumCourse> semesterCourses : curriculum.values()) {
            for (CurriculumCourse reqCourse : semesterCourses) {
                boolean found = false;
                for (String completedCode : completedCodes) {
                    if (coursesMatch(completedCode, reqCourse.getCode()) ||
                        coursesMatch(completedCode, reqCourse.getName())) {
                        found = true;
                        break;
                    }
                }
                if (!found) {
                    missing.add(reqCourse);
                }
            }
        }
        return missing;
    }

    /**
     * Check if two course identifiers match (flexible matching)
     * Handles variations like RELB 115 vs RELB 116, or minor course code differences
     */
    private boolean coursesMatch(String studentCode, String curriculumCode) {
        if (studentCode == null || curriculumCode == null) return false;
        
        String student = studentCode.trim().toLowerCase().replaceAll("\\s+", "");
        String curriculum = curriculumCode.trim().toLowerCase().replaceAll("\\s+", "");
        
        // Exact match
        if (student.equals(curriculum)) return true;
        
        // Extract course prefix and number for fuzzy matching
        String studentPrefix = extractCoursePrefix(student);
        String curriculumPrefix = extractCoursePrefix(curriculum);
        
        // If same prefix (e.g., both RELB), consider them matching for similar courses
        if (studentPrefix != null && curriculumPrefix != null && 
            studentPrefix.equals(curriculumPrefix)) {
            
            // For RELB courses specifically, allow number variations (115 vs 116)
            if (studentPrefix.equals("relb")) return true;
            
            // For other courses, check if numbers are close (within 5)
            Integer studentNum = extractCourseNumber(student);
            Integer curriculumNum = extractCourseNumber(curriculum);
            
            if (studentNum != null && curriculumNum != null) {
                return Math.abs(studentNum - curriculumNum) <= 5;
            }
        }
        
        // Fallback to containment matching
        return student.contains(curriculum) || curriculum.contains(student);
    }
    
    /**
     * Extract course prefix (e.g., "RELB" from "relb115")
     */
    private String extractCoursePrefix(String courseCode) {
        if (courseCode == null) return null;
        // Match letters at the beginning
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile("^([a-z]+)");
        java.util.regex.Matcher matcher = pattern.matcher(courseCode);
        return matcher.find() ? matcher.group(1) : null;
    }
    
    /**
     * Extract course number (e.g., 115 from "relb115")
     */
    private Integer extractCourseNumber(String courseCode) {
        if (courseCode == null) return null;
        // Match numbers after letters
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile("([a-z]+)(\\d+)");
        java.util.regex.Matcher matcher = pattern.matcher(courseCode);
        if (matcher.find()) {
            try {
                return Integer.parseInt(matcher.group(2));
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }

    /**
     * Inner class to represent curriculum courses
     */
    public static class CurriculumCourse {
        private final String code;
        private final String name;
        private final int credits;
        private final CourseCategory category;

        public CurriculumCourse(String code, String name, int credits, CourseCategory category) {
            this.code = code;
            this.name = name;
            this.credits = credits;
            this.category = category;
        }

        public String getCode() { return code; }
        public String getName() { return name; }
        public int getCredits() { return credits; }
        public CourseCategory getCategory() { return category; }

        @Override
        public String toString() {
            return String.format("%s - %s (%d credits)", code, name, credits);
        }
    }
}
