package com. data. auth. repository;

import com. data. auth. domain. embeddable. PairFeatureRateKey;
import com. data. auth. domain. entities. PairFeatureRate;
import org. springframework. data. jpa. repository. JpaRepository;

public interface RatesRepository extends
        JpaRepository <PairFeatureRate, PairFeatureRateKey>
{
    void deleteAllByProfileId (Long profileId);
}
