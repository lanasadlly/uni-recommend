package com. data. auth. repository;

import com. data. auth. domain. entities. Profile;

import java. util. Optional;

import org. springframework. data. jpa. repository. JpaRepository;
import org. springframework. stereotype. Repository;

@Repository
public interface ProfileRepository
    extends JpaRepository <Profile, Long>
{
    Optional <Profile> findByMemberId (Long id);
    Boolean existsByMemberId (Long id);
}