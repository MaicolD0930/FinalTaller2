package com.Final.Taller2Final.dto;

import lombok.Data;
import java.util.List;

@Data
public class ReviewResponse {
    private List<Review> results;
}