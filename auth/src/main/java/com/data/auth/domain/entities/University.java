package com. data. auth. domain. entities;

import jakarta. persistence. Id;
import jakarta. persistence. Table;
import jakarta. persistence. Column;
import jakarta. persistence. CascadeType;
import jakarta. persistence. Entity;
import jakarta. persistence. FetchType;
import jakarta. persistence. GeneratedValue;
import jakarta. persistence. GenerationType;
import jakarta. persistence. JoinColumn;
import jakarta. persistence. ManyToOne;
import jakarta. persistence. OneToMany;
import jakarta. persistence. OneToOne;

import jakarta. validation. constraints. NotNull;

import lombok. Getter;
import lombok. Setter;

import org. hibernate. annotations. Check;
import org. hibernate. annotations. Checks;
import org. hibernate. validator. constraints. Length;

import java. util. ArrayList;
import java. util. List;

@Getter
@Setter
@Entity
@Table (name = "universities")
@Checks
(
    {@Check (name = "ck_medal", constraints = "medal_score >=0"),
    @Check (name = "ck_qual_range", constraints = "education_quality BETWEEN 1 AND 10"),
    @Check (name = "ck_empl_range", constraints = "student_employment BETWEEN 1 AND 10"),
    @Check (name = "ck_lab_range", constraints = "laboratories BETWEEN 1 AND 10"),
    @Check (name = "ck_cult_range", constraints = "culture BETWEEN 1 AND 10"),
    @Check (name = "ck_sp_range", constraints = "sports BETWEEN 1 AND 10")}
)
public class University
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column
    (
        name = "id",
        nullable = false,
        unique = true,
        updatable = true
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
    
    @Column
    (
        name = "description",
        nullable = true,
        unique = false
    )
    private String description;
    
    @Column
    (
        name = "website",
        nullable = true,
        unique = false,
        length = 255
    )
    @Length (min = 1, max = 255)
    private String website;
    
    @ManyToOne (fetch = FetchType. LAZY)
    @JoinColumn (name = "city_id")
    private City city;
    
    @NotNull
    @Column
    (
        name = "ranking",
        nullable = false,
        unique = true
    )
    private Integer ranking;
    
    @NotNull
    @Column
    (
        name = "medal_score",
        nullable = false,
        unique = false
    )
    private Short medalScore;
    
    @NotNull
    @Column
    (
        name = "owns_dormitory",
        nullable = false,
        unique = false
    )
    private Boolean ownsDormitory;
    
    @NotNull
    @Column
    (
        name = "owns_wtc",
        nullable = false,
        unique = false
    )
    private Boolean ownsWtc;
    
    @NotNull
    @Column
    (
        name = "is_state",
        nullable = false,
        unique = false
    )
    private Boolean isState;
    
    @OneToOne (fetch = FetchType. LAZY, cascade = CascadeType. ALL)
    @JoinColumn (name = "scholarship_id")
    private Scholarship scholarship;
    
    @NotNull
    @Column
    (
        name = "education_quality",
        nullable = false,
        unique = false
    )
    private Short educationQuality;
    
    @NotNull
    @Column
    (
        name = "student_employment",
        nullable = false,
        unique = false
    )
    private Short studentEmployment;
    
    @NotNull
    @Column
    (
        name = "laboratories",
        nullable = false,
        unique = false
    )
    private Short laboratories;
    
    @NotNull
    @Column
    (
        name = "culture",
        nullable = false,
        unique = false
    )
    private Short culture;
    
    @NotNull
    @Column
    (
        name = "sports",
        nullable = false,
        unique = false
    )
    private Short sports;
    
    @OneToMany (mappedBy = "university", cascade = CascadeType. ALL, orphanRemoval = true)
    private List <UniRoute> uniRoutes = new ArrayList <> ();
}