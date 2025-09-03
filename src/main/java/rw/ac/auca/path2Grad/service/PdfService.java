package rw.ac.auca.path2Grad.service;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.time.Duration;

/**
 * Service for fetching and extracting text from PDF documents
 */
@Service
public class PdfService {
    
    private static final Logger logger = LoggerFactory.getLogger(PdfService.class);
    private static final String AUCA_TRANSCRIPT_BASE_URL = "https://registration.auca.ac.rw/verifytranscript/";
    
    private final WebClient webClient;
    
    public PdfService() {
        this.webClient = WebClient.builder()
                .baseUrl(AUCA_TRANSCRIPT_BASE_URL)
                .codecs(configurer -> configurer.defaultCodecs().maxInMemorySize(10 * 1024 * 1024)) // 10MB
                .build();
    }
    
    /**
     * Fetch PDF from AUCA registration system
     * @param studentId The student ID
     * @return PDF content as byte array
     * @throws RuntimeException if PDF cannot be fetched
     */
    public byte[] fetchTranscriptPdf(String studentId) {
        try {
            logger.info("Fetching transcript PDF for student ID: {}", studentId);
            
            String url = studentId + ".pdf";
            
            byte[] pdfBytes = webClient.get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(byte[].class)
                    .timeout(Duration.ofSeconds(30))
                    .block();
            
            if (pdfBytes == null || pdfBytes.length == 0) {
                throw new RuntimeException("Empty or null PDF response for student ID: " + studentId);
            }
            
            logger.info("Successfully fetched PDF for student ID: {}, size: {} bytes", studentId, pdfBytes.length);
            return pdfBytes;
            
        } catch (Exception e) {
            logger.error("Failed to fetch transcript PDF for student ID: {}", studentId, e);
            throw new RuntimeException("Failed to fetch transcript PDF for student ID: " + studentId, e);
        }
    }
    
    /**
     * Extract text from PDF byte array
     * @param pdfBytes PDF content as byte array
     * @return Extracted text content
     * @throws RuntimeException if text cannot be extracted
     */
    public String extractTextFromPdf(byte[] pdfBytes) {
        try {
            logger.info("Extracting text from PDF, size: {} bytes", pdfBytes.length);
            
            try (PDDocument document = Loader.loadPDF(pdfBytes)) {
                if (document.isEncrypted()) {
                    logger.warn("PDF is encrypted, attempting to decrypt with empty password");
                    // Try to decrypt with empty password (common for university documents)
                    document.setAllSecurityToBeRemoved(true);
                }
                
                PDFTextStripper pdfStripper = new PDFTextStripper();
                pdfStripper.setSortByPosition(true);
                pdfStripper.setStartPage(1);
                pdfStripper.setEndPage(document.getNumberOfPages());
                
                String extractedText = pdfStripper.getText(document);
                
                if (extractedText == null || extractedText.trim().isEmpty()) {
                    logger.warn("No text extracted from PDF");
                    throw new RuntimeException("No text content found in PDF");
                }
                
                logger.info("Successfully extracted text from PDF, length: {} characters", extractedText.length());
                return extractedText;
                
            }
        } catch (IOException e) {
            logger.error("Failed to extract text from PDF", e);
            throw new RuntimeException("Failed to extract text from PDF: " + e.getMessage(), e);
        }
    }
    
    /**
     * Fetch and extract text from AUCA transcript in one operation
     * @param studentId The student ID
     * @return Extracted text content
     * @throws RuntimeException if operation fails
     */
    public String fetchAndExtractTranscript(String studentId) {
        logger.info("Fetching and extracting transcript for student ID: {}", studentId);
        
        // Validate student ID
        if (studentId == null || studentId.trim().isEmpty()) {
            throw new IllegalArgumentException("Student ID cannot be null or empty");
        }
        
        // Remove any non-numeric characters for safety
        String cleanStudentId = studentId.replaceAll("[^0-9]", "");
        if (cleanStudentId.isEmpty()) {
            throw new IllegalArgumentException("Student ID must contain numeric characters");
        }
        
        try {
            // Fetch PDF
            byte[] pdfBytes = fetchTranscriptPdf(cleanStudentId);
            
            // Extract text
            String extractedText = extractTextFromPdf(pdfBytes);
            
            logger.info("Successfully fetched and extracted transcript for student ID: {}", cleanStudentId);
            return extractedText;
            
        } catch (Exception e) {
            logger.error("Failed to fetch and extract transcript for student ID: {}", cleanStudentId, e);
            throw new RuntimeException("Failed to process transcript for student ID: " + cleanStudentId, e);
        }
    }
    
    /**
     * Validate PDF content by checking for AUCA-specific markers
     * @param extractedText The extracted text from PDF
     * @return true if content appears to be a valid AUCA transcript
     */
    public boolean validateAucaTranscript(String extractedText) {
        if (extractedText == null || extractedText.trim().isEmpty()) {
            return false;
        }
        
        String text = extractedText.toLowerCase();
        
        // Check for AUCA-specific markers
        boolean hasAucaReference = text.contains("auca") || 
                                 text.contains("american university of central asia") ||
                                 text.contains("university");
        
        boolean hasTranscriptMarkers = text.contains("transcript") ||
                                     text.contains("grade") ||
                                     text.contains("credit") ||
                                     text.contains("gpa") ||
                                     text.contains("course");
        
        return hasAucaReference && hasTranscriptMarkers;
    }
    
    /**
     * Check if transcript URL is accessible
     * @param studentId The student ID to check
     * @return true if URL is accessible
     */
    public boolean isTranscriptAccessible(String studentId) {
        try {
            String cleanStudentId = studentId.replaceAll("[^0-9]", "");
            String url = cleanStudentId + ".pdf";
            
            // Just try to head the resource
            webClient.head()
                    .uri(url)
                    .retrieve()
                    .toBodilessEntity()
                    .timeout(Duration.ofSeconds(10))
                    .block();
            
            return true;
        } catch (Exception e) {
            logger.debug("Transcript not accessible for student ID: {}", studentId);
            return false;
        }
    }
}
