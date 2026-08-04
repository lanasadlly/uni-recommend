package com. data. auth. repository;

import com. data. auth. domain. entities. Member;

import org. springframework. data. jpa. repository. JpaRepository;
import org. springframework. stereotype. Repository;

import java. util. Optional;

@Repository
public interface MemberRepository
    extends JpaRepository <Member, Long>
{
    Boolean existsByLogin (String login);
    Optional <Member> findByLogin (String login);
}