package com. data. auth. domain. entities;

import com. data. auth. domain. embeddable. PairFeatureRateKey;

import jakarta. persistence. Table;
import jakarta. persistence. Column;
import jakarta. persistence. EmbeddedId;
import jakarta. persistence. Entity;
import jakarta. persistence. FetchType;
import jakarta. persistence. JoinColumn;
import jakarta. persistence. ManyToOne;
import jakarta. persistence. MapsId;

import jakarta. validation. constraints. NotNull;

import lombok. Getter;
import lombok. Setter;

import org. hibernate. annotations. Checks;
import org. hibernate. annotations. Check;

@Getter
@Setter
@Entity
@Table (name = "profile_pair_feature_rate")
@Checks
(
    {@Check (name = "ck_age", constraints = "rate BETWEEN 1 AND 9"),
    @Check (name = "ck_rating", constraints = "first_feature_id != second_feature_id")}
)
public class PairFeatureRate
{
    @EmbeddedId
    private PairFeatureRateKey pairFeatureRateKey;
    
    @NotNull
    @Column
    (
        name = "rate",
        nullable = false,
        unique = false
    )
    private Short rate;
    
    @ManyToOne (fetch = FetchType. LAZY)
    @MapsId ("firstFeatureId")
    @JoinColumn (name = "first_feature_id")
    private UniFeature firstFeature;

    @ManyToOne (fetch = FetchType. LAZY)
    @MapsId ("secondFeatureId")
    @JoinColumn (name = "second_feature_id")
    private UniFeature secondFeature;

    @ManyToOne (fetch = FetchType. LAZY)
    @JoinColumn (name = "profile_id")
    @MapsId ("profileId")
    private Profile profile;
}
