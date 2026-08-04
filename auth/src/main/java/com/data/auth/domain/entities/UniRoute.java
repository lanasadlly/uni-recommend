package com. data. auth. domain. entities;

import com. data. auth. domain. enumerations. EducationDegree;
import com. data. auth. domain. enumerations. EducationType;

import jakarta. persistence. Id;
import jakarta. persistence. Table;
import jakarta. persistence. Column;
import jakarta. persistence. CollectionTable;
import jakarta. persistence. ElementCollection;
import jakarta.persistence.Entity;
import jakarta. persistence. EnumType;
import jakarta. persistence. Enumerated;
import jakarta. persistence. FetchType;
import jakarta. persistence. GeneratedValue;
import jakarta. persistence. GenerationType;
import jakarta. persistence. JoinColumn;
import jakarta. persistence. OneToMany;
import jakarta. persistence. ManyToOne;
import jakarta. persistence. UniqueConstraint;

import jakarta. validation. constraints. NotNull;

import lombok. Getter;
import lombok. Setter;

import org. hibernate. annotations. Check;
import org. hibernate. annotations. Checks;
import org. hibernate. annotations. JdbcTypeCode;
import org. hibernate. type. SqlTypes;

import java. util. ArrayList;
import java. util. List;

@Getter
@Setter
@Entity
@Table
(
    name = "uni_routes",
    uniqueConstraints =
        {@UniqueConstraint
        (name = "un_uni_route",
        columnNames = {"university_id", "uni_route_id"})}
)
@Checks
(
    {@Check (name = "ck_free", constraints = "num_free_places >= 0"),
    @Check (name = "ck_paid", constraints = "num_paid_places >= 0"),
    @Check (name = "ck_budg", constraints = "term_budget >= 0")}
)
public class UniRoute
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
    
    @ManyToOne (fetch = FetchType. LAZY)
    @JoinColumn (name = "ed_route_id")
    private EducationRoute educationRoute;
    
    @NotNull
    @Column
    (
        name = "num_free_places",
        nullable = false,
        unique = false
    )
    private Integer numFreePlaces;
    
    @NotNull
    @Column
    (
        name = "num_paid_places",
        nullable = false,
        unique = false
    )
    private Short numPaidPlaces;
    
    @NotNull
    @Column
    (
        name = "total_exam_score",
        nullable = false,
        unique = false
    )
    private Integer totalExamScore;
    
    @NotNull
    @Column
    (
        name = "term_budget",
        nullable = false,
        unique = false
    )
    private Integer termBudget;
    
    @ElementCollection
    @CollectionTable
    (
        name = "uni_route_education_type_connect",
        joinColumns = @JoinColumn (name = "uni_route_id")
    )
    @Column (name = "ed_type")
    @Enumerated (value = EnumType. STRING)
    @JdbcTypeCode (SqlTypes. NAMED_ENUM)
    private List <EducationType> educationTypes = new ArrayList <> ();
    
    @ElementCollection
    @CollectionTable
    (
        name = "uni_route_education_degree_connect",
        joinColumns = @JoinColumn (name = "uni_route_id")
    )
    @Column (name = "ed_degree")
    @Enumerated (value = EnumType. STRING)
    @JdbcTypeCode (SqlTypes. NAMED_ENUM)
    private List <EducationDegree> educationDegrees = new ArrayList <> ();
    
    @OneToMany (mappedBy = "uniRoute")
    private List <ExamScore> examScores = new ArrayList <> ();
    
    @ManyToOne (fetch = FetchType. LAZY)
    @JoinColumn (name = "university_id")
    private University university;
}