package com.example.csvupload.controller;

import com.example.csvupload.service.CsvValidationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class CsvUploadController {

    private final CsvValidationService csvValidationService;

    @Autowired
    public CsvUploadController(CsvValidationService csvValidationService) {
        this.csvValidationService = csvValidationService;
    }

    @PostMapping("/upload-csv")
    public ResponseEntity<Map<String, Object>> uploadCsv(@RequestParam("file") MultipartFile file) {
        try {
            if (file == null || file.isEmpty()) {
                var errorResponse = new HashMap<String, Object>();
                errorResponse.put("status", "error");
                errorResponse.put("message", "No file provided");
                return ResponseEntity.badRequest().body(errorResponse);
            }

            var result = csvValidationService.validateCsv(file);
            
            if ("success".equals(result.get("status"))) {
                return ResponseEntity.ok(result);
            } else {
                return ResponseEntity.badRequest().body(result);
            }
            
        } catch (Exception e) {
            var errorResponse = new HashMap<String, Object>();
            errorResponse.put("status", "error");
            errorResponse.put("message", "Internal server error: " + e.getMessage());
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }
}
