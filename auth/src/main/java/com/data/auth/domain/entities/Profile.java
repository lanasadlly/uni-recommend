package com. data. auth. domain. entities;

import com. data. auth. domain. enumerations. EducationDegree;
import com. data. auth. domain. enumerations. EducationType;

import jakarta. persistence. Id;
import jakarta. persistence. Table;
import jakarta. persistence. Column;
import jakarta. persistence. CascadeType;
import jakarta. persistence. CollectionTable;
import jakarta. persistence. ElementCollection;
import jakarta. persistence. Entity;
import jakarta. persistence. EnumType;
import jakarta. persistence. Enumerated;
import jakarta. persistence. FetchType;
import jakarta. persistence. GeneratedValue;
import jakarta. persistence. GenerationType;
import jakarta. persistence. JoinColumn;
import jakarta. persistence. JoinTable;
import jakarta. persistence. ManyToMany;
import jakarta. persistence. OneToMany;

import jakarta. validation. constraints. NotNull;

import lombok. Getter;
import lombok. Setter;

import org. hibernate. validator. constraints. Range;
import org. hibernate. annotations. Check;
import org. hibernate. annotations. JdbcTypeCode;
import org. hibernate. type. SqlTypes;

import java. util. ArrayList;
import java. util. List;

@Getter
@Setter
@Entity
@Table (name = "profiles")
@Check (constraints = "CASE WHEN need_free = TRUE THEN max_budget = 0 ELSE max_budget > 0 END")
public class Profile
{
    @Id
    @GeneratedValue (strategy = GenerationType. IDENTITY)
    @Column
    (
        name = "id",
        nullable = false,
        unique = true,
        updatable = true
    )
    private Long id;

    @NotNull
    @Column
    (
        name = "member_id",
        nullable = false,
        unique = true
    )
    private Long memberId;

    @NotNull
    @Column
    (
        name = "has_medal",
        nullable = false,
        unique = false
    )
    private Boolean hasMedal;

    @NotNull
    @Column
    (
        name = "need_dormitory",
        nullable = false,
        unique = false
    )
    private Boolean needDormitory;
    
    @NotNull
    @Column
    (
        name = "need_mtc",
        nullable = false,
        unique = false
    )
    private Boolean needMtc;
    
    @NotNull
    @Column
    (
        name = "need_state",
        nullable = false,
        unique = false
    )
    private Boolean needState;
    
    @NotNull
    @Column
    (
        name = "need_free",
        nullable = false,
        unique = false
    )
    private Boolean needFree;
    
    @NotNull
    @Range (min = 0)
    @Column
    (
        name = "max_budget",
        nullable = false,
        unique = false
    )
    private Integer maxBudget;
    
    @ManyToMany (fetch = FetchType. LAZY)
    @JoinTable
    (
        name = "profile_city_connect",
        joinColumns =
            @JoinColumn (name = "profile_id"),
        inverseJoinColumns =
            @JoinColumn (name = "city_id")
    )
    private List <City> cities = new ArrayList <> ();
    
    @ElementCollection
    @CollectionTable
    (
        name = "profile_education_type_connect",
        joinColumns = @JoinColumn (name = "profile_id")
    )
    @Column (name = "ed_type")
    @Enumerated (value = EnumType. STRING)
    @JdbcTypeCode (SqlTypes. NAMED_ENUM)
    private List <EducationType> educationTypes = new ArrayList <> ();
    
    @ManyToMany (fetch = FetchType. LAZY)
    @JoinTable
    (
        name = "profile_education_route_connect",
        joinColumns =
            @JoinColumn (name = "profile_id"),
        inverseJoinColumns =
            @JoinColumn (name = "ed_route_id")
    )
    private List <EducationRoute> educationRoutes = new ArrayList <> ();

    @OneToMany (mappedBy = "profile", cascade = CascadeType. ALL, orphanRemoval = true)
    private List <Exam> exams = new ArrayList <> ();
    
    @ElementCollection
    @CollectionTable
    (
        name = "profile_education_degree_connect",
        joinColumns = @JoinColumn (name = "profile_id")
    )
    @Column (name = "ed_degree")
    @Enumerated (value = EnumType. STRING)
    @JdbcTypeCode (SqlTypes. NAMED_ENUM)
    private List <EducationDegree> educationDegrees = new ArrayList <> ();
    
    @OneToMany (mappedBy = "profile", cascade = CascadeType. ALL, orphanRemoval = true)
    private List <PairFeatureRate> pairFeatureRates = new ArrayList <> ();
}