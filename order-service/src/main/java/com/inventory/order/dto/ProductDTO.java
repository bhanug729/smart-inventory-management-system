package com.inventory.order.dto;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductDTO {
    private Long id;
    private String name;
    private String sku;
    private String category;
    private String description;
    private BigDecimal price;
    private Integer quantityAvailable;
    private Integer reorderLevel;
}
