package com.example.b2.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ArtworkDTO {
    private Long id;
    private String title;
    private String description;
    private boolean isPublished;
    private String ownerName;
}