package com.campus.sh.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class ItemUpdateRequest {
    @NotNull
    private Long id;
    @NotNull
    private Long categoryId;
    @NotBlank
    private String title;
    @NotBlank
    private String description;
    @NotNull
    private BigDecimal price;
    private List<String> imageUrls;
}
