package com. data. auth. domain. embeddable;

import com. data. auth. domain. enumerations. Subject;

import jakarta. persistence. Embeddable;
import jakarta. persistence. Column;
import jakarta. persistence. EnumType;
import jakarta. persistence. Enumerated;

import jakarta. validation. constraints. NotNull;

import org. hibernate. annotations. JdbcTypeCode;
import org. hibernate. type. SqlTypes;

import lombok. Getter;

import java. io. Serializable;

import java. util. Objects;

@Getter
@Embeddable
public class ExamScoreKey
    implements Serializable
{
    @NotNull
    @Enumerated (EnumType. STRING)
    @JdbcTypeCode (SqlTypes. NAMED_ENUM)
    @Column
    (
        name = "subject",
        nullable = false,
        unique = false
    )
    private Subject subject;
    
    @NotNull
    @Column
    (
        name = "uni_route_id",
        nullable = false,
        unique = false
    )
    private Long uniRouteId;

    @NotNull
    @Column
    (
        name = "subject_num",
        nullable = false,
        unique = false
    )
    private Short subjectNum;
    
    @NotNull
    @Column
    (
        name = "is_free",
        nullable = false,
        unique = false
    )
    private Boolean isFree;
    
    @Override
    public final boolean equals (Object rhs)
    {
        if (this == rhs)
            return true;

        if (rhs == null)
            return false;

        if (this. getClass () != rhs. getClass ())
            return false;

        ExamScoreKey examScoreKey = (ExamScoreKey) rhs;
        return
            Objects. equals (uniRouteId, examScoreKey. uniRouteId) &&
            Objects. equals (subjectNum, examScoreKey. subjectNum) &&
            Objects. equals (isFree, examScoreKey. isFree);
    }

    @Override
    public final int hashCode ()
    {
        return getClass (). hashCode ();
    }
    
    public static ExamScoreKey create (Subject subject, Short subjectNum, Boolean isFree)
    {
        ExamScoreKey key = new ExamScoreKey ();
        key. subject = subject;
        key. subjectNum = subjectNum;
        key. isFree = isFree;
        return key;
    }
}
