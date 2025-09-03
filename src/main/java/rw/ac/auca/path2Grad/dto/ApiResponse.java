package rw.ac.auca.path2Grad.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;

/**
 * Generic API response wrapper
 * @param <T> The type of data being returned
 */
public class ApiResponse<T> {
    
    @JsonProperty("success")
    private boolean success;
    
    @JsonProperty("message")
    private String message;
    
    @JsonProperty("data")
    private T data;
    
    @JsonProperty("timestamp")
    private LocalDateTime timestamp;
    
    @JsonProperty("error")
    private String error;
    
    // Private constructor to enforce use of static factory methods
    private ApiResponse() {
        this.timestamp = LocalDateTime.now();
    }
    
    /**
     * Create a successful response with data and message
     * @param data The response data
     * @param message Success message
     * @param <T> Type of data
     * @return ApiResponse
     */
    public static <T> ApiResponse<T> success(T data, String message) {
        ApiResponse<T> response = new ApiResponse<>();
        response.success = true;
        response.data = data;
        response.message = message;
        return response;
    }
    
    /**
     * Create a successful response with data only
     * @param data The response data
     * @param <T> Type of data
     * @return ApiResponse
     */
    public static <T> ApiResponse<T> success(T data) {
        return success(data, "Operation completed successfully");
    }
    
    /**
     * Create an error response
     * @param errorMessage Error message
     * @param <T> Type of data (will be null)
     * @return ApiResponse
     */
    public static <T> ApiResponse<T> error(String errorMessage) {
        ApiResponse<T> response = new ApiResponse<>();
        response.success = false;
        response.error = errorMessage;
        response.message = "Operation failed";
        return response;
    }
    
    /**
     * Create an error response with custom message
     * @param errorMessage Error message
     * @param message Custom message
     * @param <T> Type of data (will be null)
     * @return ApiResponse
     */
    public static <T> ApiResponse<T> error(String errorMessage, String message) {
        ApiResponse<T> response = new ApiResponse<>();
        response.success = false;
        response.error = errorMessage;
        response.message = message;
        return response;
    }
    
    // Getters and Setters
    public boolean isSuccess() {
        return success;
    }
    
    public void setSuccess(boolean success) {
        this.success = success;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public T getData() {
        return data;
    }
    
    public void setData(T data) {
        this.data = data;
    }
    
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
    
    public String getError() {
        return error;
    }
    
    public void setError(String error) {
        this.error = error;
    }
    
    @Override
    public String toString() {
        return String.format("ApiResponse{success=%s, message='%s', error='%s', timestamp=%s}", 
                           success, message, error, timestamp);
    }
}
