package com.example.csvupload;

import com.example.csvupload.controller.CsvUploadController;
import com.example.csvupload.service.CsvValidationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CsvUploadController.class)
public class CsvUploadControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CsvValidationService csvValidationService;

    @Test
    public void testUploadCsvSuccess() throws Exception {
        // Arrange
        var csvContent = "Name,DateOfBirth\nJohn Doe,1990-01-01\nJane Smith,1985-05-15";
        var mockFile = new MockMultipartFile("file", "test.csv", "text/csv", csvContent.getBytes());
        
        var successResponse = new HashMap<String, Object>();
        successResponse.put("status", "success");
        
        when(csvValidationService.validateCsv(any())).thenReturn(successResponse);

        // Act & Assert
        mockMvc.perform(multipart("/api/upload-csv").file(mockFile))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"));
    }

    @Test
    public void testUploadCsvWithErrors() throws Exception {
        // Arrange
        var csvContent = "Name,DateOfBirth\n,1990-01-01\nJane Smith,invalid-date";
        var mockFile = new MockMultipartFile("file", "test.csv", "text/csv", csvContent.getBytes());
        
        var errorResponse = new HashMap<String, Object>();
        errorResponse.put("status", "error");
        
        when(csvValidationService.validateCsv(any())).thenReturn(errorResponse);

        // Act & Assert
        mockMvc.perform(multipart("/api/upload-csv").file(mockFile))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("error"));
    }

    @Test
    public void testUploadEmptyFile() throws Exception {
        // Arrange
        var mockFile = new MockMultipartFile("file", "test.csv", "text/csv", new byte[0]);

        // Act & Assert
        mockMvc.perform(multipart("/api/upload-csv").file(mockFile))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("error"))
                .andExpect(jsonPath("$.message").value("No file provided"));
    }
}
