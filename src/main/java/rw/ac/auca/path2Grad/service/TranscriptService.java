package rw.ac.auca.path2Grad.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import rw.ac.auca.path2Grad.model.Transcript;

/**
 * Main service for handling transcript operations
 */
@Service
public class TranscriptService {
    
    private static final Logger logger = LoggerFactory.getLogger(TranscriptService.class);
    
    private final PdfService pdfService;
    private final TranscriptParserService parserService;
    
    @Autowired
    public TranscriptService(PdfService pdfService, TranscriptParserService parserService) {
        this.pdfService = pdfService;
        this.parserService = parserService;
    }
    
    /**
     * Get complete transcript for a student
     * @param studentId The student ID
     * @return Parsed and structured transcript
     * @throws RuntimeException if transcript cannot be retrieved or parsed
     */
    public Transcript getStudentTranscript(String studentId) {
        logger.info("Getting transcript for student ID: {}", studentId);
        
        try {
            // Validate student ID
            validateStudentId(studentId);
            
            // Fetch and extract text from PDF
            String transcriptText = pdfService.fetchAndExtractTranscript(studentId);
            
            // Validate extracted content
            if (!pdfService.validateAucaTranscript(transcriptText)) {
                logger.warn("Extracted content does not appear to be a valid AUCA transcript for student: {}", studentId);
                throw new RuntimeException("Invalid transcript content - does not appear to be an AUCA transcript");
            }
            
            // Parse text into structured data
            Transcript transcript = parserService.parseTranscript(transcriptText);
            
            // Validate parsed transcript
            if (!parserService.validateParsedTranscript(transcript)) {
                logger.error("Failed to validate parsed transcript for student: {}", studentId);
                throw new RuntimeException("Failed to parse transcript data properly");
            }
            
            logger.info("Successfully retrieved and parsed transcript for student: {}", studentId);
            return transcript;
            
        } catch (IllegalArgumentException e) {
            logger.error("Invalid student ID provided: {}", studentId);
            throw e;
        } catch (Exception e) {
            logger.error("Failed to get transcript for student: {}", studentId, e);
            throw new RuntimeException("Failed to retrieve transcript for student " + studentId + ": " + e.getMessage(), e);
        }
    }
    
    /**
     * Check if transcript is available for a student
     * @param studentId The student ID
     * @return true if transcript is accessible
     */
    public boolean isTranscriptAvailable(String studentId) {
        try {
            validateStudentId(studentId);
            return pdfService.isTranscriptAccessible(studentId);
        } catch (Exception e) {
            logger.debug("Transcript not available for student: {}", studentId);
            return false;
        }
    }
    
    /**
     * Get raw transcript text for debugging/analysis
     * @param studentId The student ID
     * @return Raw extracted text
     */
    public String getRawTranscriptText(String studentId) {
        logger.info("Getting raw transcript text for student ID: {}", studentId);
        
        try {
            validateStudentId(studentId);
            return pdfService.fetchAndExtractTranscript(studentId);
        } catch (Exception e) {
            logger.error("Failed to get raw transcript text for student: {}", studentId, e);
            throw new RuntimeException("Failed to retrieve raw transcript text for student " + studentId, e);
        }
    }
    
    /**
     * Validate student ID format and constraints
     * @param studentId The student ID to validate
     * @throws IllegalArgumentException if student ID is invalid
     */
    private void validateStudentId(String studentId) {
        if (studentId == null || studentId.trim().isEmpty()) {
            throw new IllegalArgumentException("Student ID cannot be null or empty");
        }
        
        // Clean and validate format
        String cleanId = studentId.replaceAll("[^0-9]", "");
        if (cleanId.isEmpty()) {
            throw new IllegalArgumentException("Student ID must contain numeric characters");
        }
        
        if (cleanId.length() < 3 || cleanId.length() > 10) {
            throw new IllegalArgumentException("Student ID must be between 3 and 10 digits");
        }
    }
    
    /**
     * Refresh/re-fetch transcript for a student (clears any caching)
     * @param studentId The student ID
     * @return Updated transcript
     */
    public Transcript refreshStudentTranscript(String studentId) {
        logger.info("Refreshing transcript for student ID: {}", studentId);
        // For now, this is the same as getting the transcript since we don't have caching
        // In future, this could clear cache and force a fresh fetch
        return getStudentTranscript(studentId);
    }
}
