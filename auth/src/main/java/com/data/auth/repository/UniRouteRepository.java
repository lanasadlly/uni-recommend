package com. data. auth. repository;

import com. data. auth. domain. entities. UniRoute;
import java. util. List;

import org. springframework. data. jpa. repository. JpaRepository;
import org. springframework. stereotype. Repository;

@Repository
public interface UniRouteRepository
    extends JpaRepository <UniRoute, Long>
{
    void deleteAllByUniversityId (Long universityId);
    List <UniRoute> findAllByUniversityId (Long universityId);
}
