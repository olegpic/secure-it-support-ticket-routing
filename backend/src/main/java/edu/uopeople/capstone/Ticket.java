package edu.uopeople.capstone;

public record Ticket(String id, String owner, String subject, String description, String status,
                     String predictedCategory, String predictionMethod, String predictionVersion,
                     String finalCategory, String team, long version, String createdAt, String reviewedBy) {}
