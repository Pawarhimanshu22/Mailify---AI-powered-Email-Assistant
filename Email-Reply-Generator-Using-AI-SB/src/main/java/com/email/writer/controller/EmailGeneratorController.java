package com.email.writer.controller;

import com.email.writer.model.EmailRequest;
import com.email.writer.service.EmailGeneratorService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;  // CORRECT
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/email-generator")
@AllArgsConstructor // Lombok annotation to generate a constructor with required arguments
@CrossOrigin(origins = "*")  // Allow all origins for CORS
public class EmailGeneratorController {

    private final EmailGeneratorService emailGeneratorService; // Service to handle email generation logic

    @PostMapping("/generate")
    public ResponseEntity<String> generateEmail(@RequestBody EmailRequest emailRequest)
    {
        String response = emailGeneratorService.generateEmailReply(emailRequest);
        return ResponseEntity.ok(response);
    }
}
