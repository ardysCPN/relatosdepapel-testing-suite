package com.relatosdepapel.testing.support;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class OrderTestDto {
    private Long id;
    private String orderNumber;
    private String orderDate;
    private BigDecimal total;
    private String status;
    private Long userId;
    private List<OrderItemTestDto> items;
}
