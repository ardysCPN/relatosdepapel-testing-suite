package com.relatosdepapel.testing.support;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class BookTestDto {
    private Long id;
    private String title;
    private String author;
    private String publicationDate; // "yyyy-MM-dd"
    private String isbn;
    private String category;
    private Boolean visibility;
    private BigDecimal unitPrice;
    private Integer stock;
    private Double rating;
}
