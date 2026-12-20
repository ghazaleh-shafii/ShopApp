package com.mftplus.model.entity;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

import java.io.Serializable;

@NoArgsConstructor
@Getter
@Setter
@ToString
@SuperBuilder
public class Product implements Serializable {
    private Long id;
    private String name;
    private String brand;
    private double price;
}