package com.synapx.claims.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(PdfProcessingException.class)
    public Object handlePdfError(PdfProcessingException e, HttpServletRequest request) {
        if (isApiRequest(request)) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "PDF Processing Error",
                    "message", e.getMessage()
            ));
        }
        return "redirect:/?error=" + encodeMessage(e.getMessage());
    }

    @ExceptionHandler(GeminiApiException.class)
    public Object handleGeminiError(GeminiApiException e, HttpServletRequest request) {
        if (isApiRequest(request)) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of(
                    "error", "AI Service Error",
                    "message", e.getMessage()
            ));
        }
        return "redirect:/?error=" + encodeMessage(e.getMessage());
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public Object handleSizeExceeded(MaxUploadSizeExceededException e, HttpServletRequest request) {
        String message = "Maximum upload size is 10MB.";
        if (isApiRequest(request)) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "File Too Large",
                    "message", message
            ));
        }
        return "redirect:/?error=" + encodeMessage(message);
    }

    @ExceptionHandler(Exception.class)
    public Object handleGeneral(Exception e, HttpServletRequest request) {
        if (isApiRequest(request)) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "error", "Internal Error",
                    "message", e.getMessage() != null ? e.getMessage() : "An unexpected error occurred"
            ));
        }
        String msg = e.getMessage() != null ? e.getMessage() : "An unexpected error occurred";
        return "redirect:/?error=" + encodeMessage(msg);
    }

    private boolean isApiRequest(HttpServletRequest request) {
        String path = request.getRequestURI();
        return path.startsWith("/api/");
    }

    private String encodeMessage(String message) {
        try {
            return java.net.URLEncoder.encode(message, "UTF-8");
        } catch (Exception e) {
            return "An+error+occurred";
        }
    }
}
