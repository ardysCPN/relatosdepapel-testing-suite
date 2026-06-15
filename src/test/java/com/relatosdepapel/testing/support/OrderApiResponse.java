package com.relatosdepapel.testing.support;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class OrderApiResponse<T> {
    private boolean success;
    private String message;
    private T data;
}
