package com.mftplus.model.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

import java.io.Serializable;
import java.time.LocalDate;

@NoArgsConstructor
@Getter
@Setter
@ToString
@SuperBuilder
public class Sell implements Serializable {
    private Long id;
    private Long customerId;
    private Long productId;
    private int quantity;
    private double totalPrice;
    private LocalDate sellDate;
}