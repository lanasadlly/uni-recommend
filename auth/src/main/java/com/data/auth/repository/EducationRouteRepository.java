package com. data. auth. repository;

import com. data. auth. domain. entities. EducationRoute;

import org. springframework. data. jpa. repository. JpaRepository;
import org. springframework. stereotype. Repository;

@Repository
public interface EducationRouteRepository
    extends JpaRepository <EducationRoute, Long>
{
}