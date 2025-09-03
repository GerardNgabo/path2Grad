package rw.ac.auca.path2Grad.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;

/**
 * Represents student information extracted from transcript
 */
public class StudentRecord {
    
    @NotBlank(message = "Student ID is required")
    @JsonProperty("studentId")
    private String studentId;
    
    @NotBlank(message = "Student name is required")
    @JsonProperty("studentName")
    private String studentName;
    
    @JsonProperty("major")
    private String major;
    
    @JsonProperty("minor")
    private String minor;
    
    @JsonProperty("degree")
    private String degree;
    
    @JsonProperty("faculty")
    private String faculty;
    
    @JsonProperty("admissionDate")
    private LocalDate admissionDate;
    
    @JsonProperty("expectedGraduationDate")
    private LocalDate expectedGraduationDate;
    
    @JsonProperty("actualGraduationDate")
    private LocalDate actualGraduationDate;
    
    @JsonProperty("studentStatus")
    private StudentStatus studentStatus;
    
    @JsonProperty("academicLevel")
    private String academicLevel; // Undergraduate, Graduate, etc.
    
    @JsonProperty("catalog")
    private String catalog; // Catalog year for graduation requirements
    
    // Constructors
    public StudentRecord() {}
    
    public StudentRecord(String studentId, String studentName, String major, String degree) {
        this.studentId = studentId;
        this.studentName = studentName;
        this.major = major;
        this.degree = degree;
        this.studentStatus = StudentStatus.ACTIVE;
    }
    
    // Getters and Setters
    public String getStudentId() {
        return studentId;
    }
    
    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }
    
    public String getStudentName() {
        return studentName;
    }
    
    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }
    
    public String getMajor() {
        return major;
    }
    
    public void setMajor(String major) {
        this.major = major;
    }
    
    public String getMinor() {
        return minor;
    }
    
    public void setMinor(String minor) {
        this.minor = minor;
    }
    
    public String getDegree() {
        return degree;
    }
    
    public void setDegree(String degree) {
        this.degree = degree;
    }
    
    public String getFaculty() {
        return faculty;
    }
    
    public void setFaculty(String faculty) {
        this.faculty = faculty;
    }
    
    public LocalDate getAdmissionDate() {
        return admissionDate;
    }
    
    public void setAdmissionDate(LocalDate admissionDate) {
        this.admissionDate = admissionDate;
    }
    
    public LocalDate getExpectedGraduationDate() {
        return expectedGraduationDate;
    }
    
    public void setExpectedGraduationDate(LocalDate expectedGraduationDate) {
        this.expectedGraduationDate = expectedGraduationDate;
    }
    
    public LocalDate getActualGraduationDate() {
        return actualGraduationDate;
    }
    
    public void setActualGraduationDate(LocalDate actualGraduationDate) {
        this.actualGraduationDate = actualGraduationDate;
    }
    
    public StudentStatus getStudentStatus() {
        return studentStatus;
    }
    
    public void setStudentStatus(StudentStatus studentStatus) {
        this.studentStatus = studentStatus;
    }
    
    public String getAcademicLevel() {
        return academicLevel;
    }
    
    public void setAcademicLevel(String academicLevel) {
        this.academicLevel = academicLevel;
    }
    
    public String getCatalog() {
        return catalog;
    }
    
    public void setCatalog(String catalog) {
        this.catalog = catalog;
    }
    
    @Override
    public String toString() {
        return String.format("StudentRecord{studentId='%s', studentName='%s', major='%s', degree='%s', status=%s}", 
                           studentId, studentName, major, degree, studentStatus);
    }
}
