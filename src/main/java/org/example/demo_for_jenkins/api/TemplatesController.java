package org.example.demo_for_jenkins.api;

import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

@RestController
@RequestMapping("/templates")
public class TemplatesController {

    private static final String TEMPLATES_DIRECTORY = "C:/segro file for api/templates";

    /**
     * Lists all files in C:\segro file for api\templates with their size and download URL.
     *
     * URL: GET http://localhost:8090/api/templates
     */
    @GetMapping
    public ResponseEntity<?> listTemplates() {
        File dir = new File(TEMPLATES_DIRECTORY);
        if (!dir.exists() || !dir.isDirectory()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Directory not found: " + TEMPLATES_DIRECTORY);
        }

        File[] files = dir.listFiles(File::isFile);
        if (files == null) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Unable to read directory: " + TEMPLATES_DIRECTORY);
        }

        List<Map<String, Object>> result = Arrays.stream(files)
                .map(file -> {
                    String downloadUrl = ServletUriComponentsBuilder.fromCurrentContextPath()
                            .path("/templates/")
                            .path(file.getName())
                            .toUriString();

                    Map<String, Object> info = new LinkedHashMap<>();
                    info.put("fileName", file.getName());
                    info.put("sizeBytes", file.length());
                    info.put("downloadUrl", downloadUrl);
                    return info;
                })
                .toList();

        return ResponseEntity.ok(result);
    }

    /**
     * Downloads all files in C:\segro file for api\templates as a single ZIP archive.
     *
     * URL: GET http://localhost:8090/api/templates/zip
     */
    @GetMapping("/zip")
    public ResponseEntity<?> downloadAllAsZip() {
        File dir = new File(TEMPLATES_DIRECTORY);
        if (!dir.exists() || !dir.isDirectory()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Directory not found: " + TEMPLATES_DIRECTORY);
        }

        File[] files = dir.listFiles(File::isFile);
        if (files == null || files.length == 0) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("No files found in directory: " + TEMPLATES_DIRECTORY);
        }

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             ZipOutputStream zos = new ZipOutputStream(baos)) {

            byte[] buffer = new byte[8192];
            for (File file : files) {
                ZipEntry entry = new ZipEntry(file.getName());
                zos.putNextEntry(entry);
                try (FileInputStream fis = new FileInputStream(file)) {
                    int len;
                    while ((len = fis.read(buffer)) > 0) {
                        zos.write(buffer, 0, len);
                    }
                }
                zos.closeEntry();
            }
            zos.finish();

            byte[] zipBytes = baos.toByteArray();
            ContentDisposition contentDisposition = ContentDisposition.attachment()
                    .filename("templates.zip", StandardCharsets.UTF_8)
                    .build();

            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .header(HttpHeaders.CONTENT_DISPOSITION, contentDisposition.toString())
                    .contentLength(zipBytes.length)
                    .body(zipBytes);

        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error creating ZIP archive: " + e.getMessage());
        }
    }

    /**
     * Downloads a specific file from C:\segro file for api\templates by file name.
     *
     * URL: GET http://localhost:8090/api/templates/{fileName}
     */
    @GetMapping("/{fileName}")
    public ResponseEntity<?> getTemplateFile(@PathVariable String fileName) {
        if (fileName.contains("..") || fileName.contains("/") || fileName.contains("\\")) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Invalid file name provided.");
        }

        File targetFile = new File(TEMPLATES_DIRECTORY, fileName);
        if (!targetFile.exists() || !targetFile.isFile()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("File not found: " + fileName);
        }

        Resource resource = new FileSystemResource(targetFile);
        ContentDisposition contentDisposition = ContentDisposition.attachment()
                .filename(targetFile.getName(), StandardCharsets.UTF_8)
                .build();

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, contentDisposition.toString())
                .contentLength(targetFile.length())
                .body(resource);
    }
}
