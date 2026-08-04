package com. data. auth. repository;

import com. data. auth. domain. entities. UniFeature;

import org. springframework. data. jpa. repository. JpaRepository;
import org. springframework. stereotype. Repository;

@Repository
public interface UniFeatureRepository
    extends JpaRepository <UniFeature, Long>
{
}
