package com. data. auth. controller;

import com. data. auth. controller. advice.exception. BadParameterException;
import com. data. auth. domain. entities. City;
import com. data. auth. domain. entities. EducationRoute;
import com. data. auth. domain. entities. UniFeature;
import com. data. auth. domain. enumerations. EducationDegree;
import com. data. auth. domain. enumerations. EducationType;
import com. data. auth. domain. enumerations. Subject;
import com. data. auth. repository. CityRepository;
import com. data. auth. repository. EducationRouteRepository;
import com. data. auth. repository. UniFeatureRepository;

import lombok. RequiredArgsConstructor;

import org. springframework. http. ResponseEntity;

import org. springframework. web. bind. annotation. GetMapping;
import org. springframework. web. bind. annotation. PathVariable;
import org. springframework. web. bind. annotation. RequestMapping;
import org. springframework. web. bind. annotation. RestController;
import org. springframework. web. bind. annotation. CrossOrigin;

import java. util. ArrayList;
import java. util. List;

@RestController
@RequestMapping ("/inp")
@RequiredArgsConstructor
@CrossOrigin (origins = "*")
public class InputHelperController
{
    private final CityRepository cityRepository;
    private final EducationRouteRepository educationRouteRepository;
    private final UniFeatureRepository uniFeatureRepository;

    @GetMapping ("/cities/{letter}")
    public ResponseEntity <List <City>> getCitiesByFirstLetter (@PathVariable String letter)
    {
        if (letter. length () != 1)
            throw (new BadParameterException ("parameter mush only include one letter"));

        return ResponseEntity. ok
            (cityRepository. findByNameStartingWithIgnoreCase (letter));
    }

    @GetMapping ("/types")
    public ResponseEntity <List <String>> getAllEducationTypes ()
    {
        List <String> educationTypes = new ArrayList <> ();
        EducationType [] values = EducationType. values ();
        
        for (Integer i = 0; i < values. length; i++)
            educationTypes. add (values [i]. name ());
        
        return ResponseEntity. ok (educationTypes);
    }

    @GetMapping ("/subjects")
    public ResponseEntity <List <String>> getAllSubjects ()
    {
        List <String> subjects = new ArrayList <> ();
        Subject [] values = Subject. values ();
        
        for (Integer i = 0; i < values. length; i++)
            subjects. add (values [i]. name ());
        
        return ResponseEntity. ok (subjects);
    }

    @GetMapping ("/degrees")
    public ResponseEntity <List <String>> getAllEducationDegrees ()
    {
        List <String> subjects = new ArrayList <> ();
        EducationDegree [] values = EducationDegree. values ();
        
        for (Integer i = 0; i < values. length; i++)
            subjects. add (values [i]. name ());
        
        return ResponseEntity. ok (subjects);
    }

    @GetMapping ("/routes")
    public ResponseEntity <List <EducationRoute>> getAllEducationRoutes ()
    {
        return ResponseEntity. ok
            (educationRouteRepository. findAll ());
    }

    @GetMapping ("/features")
    public ResponseEntity <List <UniFeature>> getAllUniFeatures ()
    {
        return ResponseEntity. ok
            (uniFeatureRepository. findAll ());
    }
}
