package com. data. auth. repository;

import com. data. auth. domain. embeddable. ExamScoreKey;
import com. data. auth. domain. entities. ExamScore;

import org. springframework. data. jpa. repository. JpaRepository;
import org. springframework. stereotype. Repository;

@Repository
public interface ExamScoresRepository
    extends JpaRepository <ExamScore, ExamScoreKey>
{
    void deleteAllByUniRouteId (Long universityId);
}