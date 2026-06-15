package com.relatosdepapel.testing.support;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class OrderItemTestDto {
    private Long id;
    private Long bookId;
    private Integer quantity;
    private BigDecimal unitPrice;
    private BigDecimal subtotal;
}
