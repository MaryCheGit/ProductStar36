package exception;

public class ExamProcessingException extends RuntimeException {
    public ExamProcessingException(String message) {
        super(message);
    }
    
    public ExamProcessingException(String message, Throwable cause) {
        super(message, cause);
    }
}