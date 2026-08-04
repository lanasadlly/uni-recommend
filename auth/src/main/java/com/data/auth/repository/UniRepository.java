package com. data. auth. repository;

import com. data. auth. domain. entities. University;
import com. data. auth. service. common. FilterParameters;

import org. springframework. data. jpa. repository. JpaRepository;
import org. springframework. data. jpa. repository. Query;
import org. springframework. data. repository. query. Param;
import org. springframework. stereotype. Repository;

import java. util. List;

@Repository
public interface UniRepository
    extends JpaRepository <University, Long>
{
    @Query
    (
        "SELECT DISTINCT u.id " +
            "FROM University u " +
            "LEFT JOIN u.uniRoutes r " +
        "WHERE " +
        "(:#{#filter.cityId} IS NULL OR u.city.id = :#{#filter.cityId}) AND " +
        "(:#{#filter.maxRanking} IS NULL OR u.ranking <= :#{#filter.maxRanking}) AND " +
        "(:#{#filter.routeId} IS NULL OR r.educationRoute.id = :#{#filter.routeId}) AND" +
        "(:#{#filter.ownsDormitory} IS NULL OR u.ownsDormitory = :#{#filter.ownsDormitory}) AND" +
        "(:#{#filter.ownsWtc} IS NULL OR u.ownsWtc = :#{#filter.ownsWtc}) AND" +
        "(:#{#filter.isState} IS NULL OR u.isState = :#{#filter.isState})"
    )
    List <Long> findFilteredIds (@Param ("filter") FilterParameters filter);
}