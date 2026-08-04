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

import org. hibernate. annotations. Check;

@Getter
@Setter
@Entity
@Table (name = "scholarships")
@Check (constraints = "minimum >= 0 AND minimum <= maximum")
public class Scholarship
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
    @Column
    (
        name = "minimum",
        nullable = false,
        unique = false
    )
    private Integer minimum;
    
    @NotNull
    @Column
    (
        name = "maximum",
        nullable = false,
        unique = false
    )
    private Integer maximum;
}