package com.synapx.claims.service;

import com.synapx.claims.exception.PdfProcessingException;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Service
public class PdfExtractionService {

    private static final Logger log = LoggerFactory.getLogger(PdfExtractionService.class);

    public String extractText(MultipartFile file) {
        String filename = file.getOriginalFilename();
        if (filename == null || filename.isBlank()) {
            throw new PdfProcessingException("File name is missing");
        }

        try {
            if (filename.toLowerCase().endsWith(".txt")) {
                log.info("Processing text file: {}", filename);
                return new String(file.getBytes(), StandardCharsets.UTF_8);
            }

            if (filename.toLowerCase().endsWith(".pdf")) {
                log.info("Processing PDF file: {}", filename);
                return extractTextFromPdf(file.getBytes());
            }

            throw new PdfProcessingException("Unsupported file type. Please upload a PDF or TXT file.");
        } catch (IOException e) {
            throw new PdfProcessingException("Failed to read uploaded file: " + e.getMessage(), e);
        }
    }

    private String extractTextFromPdf(byte[] pdfBytes) {
        try (PDDocument document = Loader.loadPDF(pdfBytes)) {
            PDFTextStripper stripper = new PDFTextStripper();
            String text = stripper.getText(document);
            if (text == null || text.isBlank()) {
                throw new PdfProcessingException("PDF appears to be empty or contains only images (no extractable text).");
            }
            return text;
        } catch (IOException e) {
            throw new PdfProcessingException("Failed to extract text from PDF: " + e.getMessage(), e);
        }
    }
}
