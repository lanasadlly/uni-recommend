package com. data. auth. repository;

import com. data. auth. domain. entities. City;

import org. springframework. data. jpa. repository. JpaRepository;
import org. springframework. stereotype. Repository;

import java. util. List;

@Repository
public interface CityRepository
    extends JpaRepository <City, Long>
{
    List <City> findByNameStartingWithIgnoreCase (String letter);
}