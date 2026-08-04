package com. data. auth. domain. entities;

import com. data. auth. domain. enumerations. Role;

import jakarta. persistence. Id;
import jakarta. persistence. Table;
import jakarta. persistence. Column;
import jakarta. persistence. Entity;
import jakarta. persistence. EnumType;
import jakarta. persistence. Enumerated;
import jakarta. persistence. GeneratedValue;
import jakarta. persistence. GenerationType;
import jakarta. validation. constraints. NotNull;

import lombok. Getter;
import lombok. Setter;

import org. hibernate. validator. constraints. Length;
import org. hibernate. annotations. JdbcTypeCode;
import org. hibernate. type. SqlTypes;

@Getter
@Setter
@Entity
@Table (name = "members")
public class Member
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
        name = "login",
        nullable = false,
        unique = true,
        length = 255
    )
    private String login;
    
    @NotNull
    @Length (min = 5, max = 255)
    @Column
    (
        name = "password",
        nullable = false,
        unique = false,
        length = 255
    )
    private String password;
    
    @NotNull
    @Enumerated (value = EnumType. STRING)
    @JdbcTypeCode (SqlTypes. NAMED_ENUM)
    @Column
    (
        name = "role",
        nullable = false,
        unique = false
    )
    private Role role;
}