package com.Final.Taller2Final.dto;

import lombok.Data;
import com.fasterxml.jackson.annotation.JsonProperty;

@Data
public class Review {
    private String author;
    private String content;
    @JsonProperty("created_at")
    private String createdAt;
}