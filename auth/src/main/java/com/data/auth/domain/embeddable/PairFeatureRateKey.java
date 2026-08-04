package com. data. auth. domain. embeddable;

import jakarta. persistence. Embeddable;
import jakarta. persistence. Column;

import jakarta. validation. constraints. NotNull;

import lombok. Getter;

import java. io. Serializable;

import java. util. Objects;

@Getter
@Embeddable
public class PairFeatureRateKey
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
        name = "first_feature_id",
        nullable = false,
        unique = false
    )
    private Long firstFeatureId;
    
    @NotNull
    @Column
    (
        name = "second_feature_id",
        nullable = false,
        unique = false
    )
    private Long secondFeatureId;
    
    @Override
    public final boolean equals (Object rhs)
    {
        if (this == rhs)
            return true;

        if (rhs == null)
            return false;

        if (this. getClass () != rhs. getClass ())
            return false;

        PairFeatureRateKey pairFeatureRateKey = (PairFeatureRateKey) rhs;
        return
            Objects. equals (profileId, pairFeatureRateKey. profileId) &&
            Objects. equals (firstFeatureId, pairFeatureRateKey. firstFeatureId) &&
            Objects. equals (secondFeatureId, pairFeatureRateKey. secondFeatureId);
    }

    @Override
    public final int hashCode ()
    {
        return getClass (). hashCode ();
    }
    
    public static PairFeatureRateKey create (Long firstFeatureId, Long secondFeatureId)
    {
        PairFeatureRateKey key = new PairFeatureRateKey ();
        key. firstFeatureId = firstFeatureId;
        key. secondFeatureId = secondFeatureId;
        return key;
    }
}
