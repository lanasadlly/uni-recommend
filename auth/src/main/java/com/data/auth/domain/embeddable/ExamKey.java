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

@Embeddable
@Getter
public class ExamKey
    implements Serializable
{
    @NotNull
    @Column
    (
        name = "profile_id",
        nullable = false,
        unique = false
    )
    private Long profileId;

    @NotNull
    @Column
    (
        name = "exam",
        nullable = false,
        unique = false
    )
    @Enumerated (value = EnumType. STRING)
    @JdbcTypeCode (SqlTypes. NAMED_ENUM)
    private Subject subject;
    
    @Override
    public final boolean equals (Object rhs)
    {
        if (this == rhs)
            return true;

        if (rhs == null)
            return false;

        if (this. getClass () != rhs. getClass ())
            return false;

        ExamKey examKey = (ExamKey) rhs;
        return
            Objects. equals (profileId, examKey. profileId) &&
            Objects. equals (this. subject, examKey. subject);
    }

    @Override
    public final int hashCode ()
    {
        return getClass (). hashCode ();
    }
    
    public static ExamKey create (Subject subject)
    {
        ExamKey key = new ExamKey ();
        key. subject = subject;
        return key;
    }
}
