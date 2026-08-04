package com. data. auth. domain. entities;

import jakarta. persistence. Id;
import jakarta. persistence. Table;
import jakarta. persistence. Column;
import jakarta. persistence. Entity;
import jakarta. persistence. GeneratedValue;
import jakarta. persistence. GenerationType;

import jakarta. validation. constraints. NotNull;

import lombok. Getter;
import lombok. Setter;

import org. hibernate. validator. constraints. Length;

@Getter
@Setter
@Entity
@Table (name = "uni_features")
public class UniFeature
{
    @Id
    @GeneratedValue (strategy = GenerationType. IDENTITY)
    @Column
    (
        name = "id",
        nullable = false,
        unique = true,
        updatable = false
    )
    private Long id;
    
    @NotNull
    @Length (min = 1, max = 255)
    @Column
    (
        name = "name",
        nullable = false,
        unique = true,
        length = 255
    )
    private String name;
}