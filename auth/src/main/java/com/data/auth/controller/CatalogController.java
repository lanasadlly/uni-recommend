package com. data. auth. controller;

import com. data. auth. dto. response. UniversityResponse;
import com. data. auth. dto. response. UniversityWithRoutesResponse;
import com. data. auth. security. JwtTokenProvider;
import com. data. auth. service. AhpService;
import com. data. auth. service. UniRateService;
import com. data. auth. service. UniService;
import com. data. auth. service. common. FilterParameters;
import com. data. auth. dto. SimpleEntry;

import lombok. RequiredArgsConstructor;

import org. springframework. http. ResponseEntity;

import org. springframework. web. bind. annotation. GetMapping;
import org. springframework. web. bind. annotation. RequestMapping;
import org. springframework. web. bind. annotation. RestController;
import org. springframework. web. bind. annotation. PathVariable;
import org. springframework. web. bind. annotation. RequestBody;
import org. springframework. web. bind. annotation. RequestHeader;
import org. springframework. web. bind. annotation. CrossOrigin;
import org. springframework. web. bind. annotation. PostMapping;

import java. util. ArrayList;
import java. util. List;

@RestController
@RequestMapping ("/catalog")
@RequiredArgsConstructor
@CrossOrigin (origins = "*")
public class CatalogController
{
    private final UniService uniService;
    private final UniRateService uniRateService;
    private final AhpService ahpService;
    private final JwtTokenProvider jwtTokenProvider;

    @PostMapping ("/sequence")
    public ResponseEntity <List <Long>> getSequence
    (
        @RequestHeader ("Authorization") String authHeader,
        @RequestBody FilterParameters filter
    )
    {
        String token = authHeader. substring (7);
        Long id = jwtTokenProvider. getIdFromToken (token);
        
        filter. setProfileId (id);
                
        return ResponseEntity. ok
            (uniService. getFilteredIds (filter));
    }

    @PostMapping ("/sequence/weights/{ignoreCr}")
    public ResponseEntity <List <SimpleEntry <Long, Short>>> getSequenceByAllFeatures
    (
        @RequestHeader ("Authorization") String authHeader,
        @PathVariable Boolean ignoreCr,
        @RequestBody FilterParameters filter
    )
    {
        String token = authHeader. substring (7);
        Long id = jwtTokenProvider. getIdFromToken (token);

        filter. setProfileId (id);
        
        return ResponseEntity. ok
        (ahpService. getFinalWeights
        (ignoreCr, uniRateService. rateUniversities
        (id, uniService. getFilteredIds (filter))));
        
    }

    @PostMapping ("/sequence/weight/only/{featureId}")
    public ResponseEntity <List <SimpleEntry <Long, Short>>> getSequenceByFeatureIndex
    (
        @RequestHeader ("Authorization") String authHeader,
        @RequestBody FilterParameters filter,
        @PathVariable Long featureId
    )
    {
        String token = authHeader. substring (7);
        Long id = jwtTokenProvider. getIdFromToken (token);
        
        filter. setProfileId (id);

        return ResponseEntity. ok
        (ahpService. getWeightsByFeature
        (uniRateService. rateUniversitiesByFeature
        (id, uniService. getFilteredIds (filter), featureId)));
    }

    @PostMapping ("/items")
    public ResponseEntity <List <UniversityResponse>>
        getItems (@RequestBody List <Long> uniIds)
    {
        List <UniversityResponse> universities = new ArrayList <> ();
        for (Integer i = 0; i < uniIds. size (); i++)
        {
            universities. add
                (uniService. getUniversityById
                (uniIds. get (i)));
        }
        
        return ResponseEntity. ok (universities);
    }

    @GetMapping ("/item/{uniId}")
    public ResponseEntity <UniversityWithRoutesResponse>
        itemDetails (@PathVariable Long uniId)
    {
        return ResponseEntity. ok
            (uniService. getUniversityWithRoutesById (uniId));
    }
}
