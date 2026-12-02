package org.example.demo_for_jenkins.api;

import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

@RestController
@RequestMapping("/pdf")
public class PdfController {

    private static final String PDF_DIRECTORY = "C:/segro file for api/rca";

    /**
     * Endpoint to fetch the PDF file from C:\segropdf.
     *
     * URL: http://localhost:8090/api/pdf
     * Optional Query Params:
     *   - download=true (to download instead of viewing inline)
     *   - fileName=...  (if specific file name is needed)
     */
    @GetMapping
    public ResponseEntity<?> getPdf(
            @RequestParam(value = "download", defaultValue = "false") boolean download,
            @RequestParam(value = "fileName", required = false) String fileName) {
        try {
            File dir = new File(PDF_DIRECTORY);
            if (!dir.exists() || !dir.isDirectory()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("Directory not found: " + PDF_DIRECTORY);
            }

            File targetFile;

            if (fileName != null && !fileName.trim().isEmpty()) {
                // Prevent path traversal
                if (fileName.contains("..") || fileName.contains("/") || fileName.contains("\\")) {
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                            .body("Invalid file name provided.");
                }
                targetFile = new File(dir, fileName.trim());
            } else {
                // Automatically find PDF files in the directory
                File[] pdfFiles = dir.listFiles((d, name) -> name.toLowerCase().endsWith(".pdf"));
                if (pdfFiles == null || pdfFiles.length == 0) {
                    return ResponseEntity.status(HttpStatus.NOT_FOUND)
                            .body("No PDF files found in directory: " + PDF_DIRECTORY);
                }
                // Select the first PDF file found
                targetFile = pdfFiles[0];
            }

            if (!targetFile.exists() || !targetFile.isFile()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body("File not found: " + targetFile.getName());
            }

            Resource resource = new FileSystemResource(targetFile);

            ContentDisposition contentDisposition = ContentDisposition.builder(download ? "attachment" : "inline")
                    .filename(targetFile.getName(), StandardCharsets.UTF_8)
                    .build();

            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_PDF)
                    .header(HttpHeaders.CONTENT_DISPOSITION, contentDisposition.toString())
                    .contentLength(targetFile.length())
                    .body(resource);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error retrieving PDF file: " + e.getMessage());
        }
    }
}
