package com.data.auth.domain.entities;

import com.data.auth.domain.embeddable.ExamKey;

import jakarta. persistence. Table;
import jakarta. persistence. Column;
import jakarta. persistence. EmbeddedId;
import jakarta. persistence. Entity;
import jakarta. persistence. FetchType;
import jakarta. persistence. JoinColumn;
import jakarta. persistence. ManyToOne;
import jakarta. persistence. MapsId;

import jakarta. validation. constraints. NotNull;

import org. hibernate. annotations. Check;

import lombok. Getter;
import lombok. Setter;

@Getter
@Setter
@Entity
@Table (name = "exams")
@Check (constraints = "score BETWEEN 0 AND 100")
public class Exam
{
    @EmbeddedId
    private ExamKey lessonTimesKey;
    
    @NotNull
    @Column
    (
        name = "score",
        nullable = false,
        unique = false
    )
    private Short score;
    
    @ManyToOne (fetch = FetchType.LAZY)
    @MapsId ("profileId")
    @JoinColumn (name = "profile_id")
    private Profile profile;
}