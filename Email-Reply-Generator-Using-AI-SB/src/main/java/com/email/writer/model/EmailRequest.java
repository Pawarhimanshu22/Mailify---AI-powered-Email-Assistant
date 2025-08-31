package com.email.writer.model;

import lombok.Data;

@Data //@Data annotation from Lombok and Lombok will generate getters, setters, toString, equals, and hashCode methods
public class EmailRequest {

    private String emailContent;
    private String tone; // e.g., formal, informal, friendly, professional
    private String language; // e.g., English, Spanish, French
    private int length; // e.g., 50 for short, 100 for medium, 200 for long
}
