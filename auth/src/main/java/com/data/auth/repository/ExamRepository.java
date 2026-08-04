package com. data. auth. repository;

import com. data. auth. domain. embeddable. ExamKey;
import com. data. auth. domain. entities. Exam;

import org. springframework. data. jpa. repository. JpaRepository;

public interface ExamRepository
    extends JpaRepository <Exam, ExamKey>
{
    void deleteAllByProfileId (Long profileId);
}
