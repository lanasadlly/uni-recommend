package com. data. auth. controller;

import com. data. auth. dto. request. UniversityWithRoutesRequest;
import com. data. auth. security. JwtTokenProvider;
import com. data. auth. service. UniService;

import lombok. RequiredArgsConstructor;

import org. springframework. http. ResponseEntity;

import org. springframework. web. bind. annotation. CrossOrigin;
import org. springframework. web. bind. annotation. DeleteMapping;
import org. springframework. web. bind. annotation. PathVariable;
import org. springframework. web. bind. annotation. PostMapping;
import org. springframework. web. bind. annotation. PutMapping;
import org. springframework. web. bind. annotation. RequestBody;
import org. springframework. web. bind. annotation. RequestHeader;
import org. springframework. web. bind. annotation. RequestMapping;
import org. springframework. web. bind. annotation. RestController;

@RestController
@RequestMapping ("/uni")
@RequiredArgsConstructor
@CrossOrigin (origins = "*")
public class UniController
{
    private final UniService uniService;
    private final JwtTokenProvider jwtTokenProvider;

    @PutMapping ("/{id}")
    public ResponseEntity <Void> updateUniversity
    (
        @RequestHeader ("Authorization") String authHeader,
        @PathVariable Long id,
        @RequestBody UniversityWithRoutesRequest universityWithRoutesRequest
    )
    {
        String token = authHeader. substring (7);

        Long adminId = jwtTokenProvider.
            getIdFromToken (token);
        
        uniService. updateUniversity (id, universityWithRoutesRequest, adminId);
        return ResponseEntity. noContent (). build ();
    }

    @DeleteMapping ("/{id}")
    public ResponseEntity <Void> deleteUniversity
    (
        @RequestHeader ("Authorization") String authHeader,
        @PathVariable Long id
    )
    {
        String token = authHeader. substring (7);

        Long adminId = jwtTokenProvider.
            getIdFromToken (token);
        
        uniService. deleteUniversityById (id, adminId);
        return ResponseEntity. noContent (). build ();
    }

    @PostMapping
    public ResponseEntity <Void> createUniversity
    (
        @RequestHeader ("Authorization") String authHeader,
        @RequestBody UniversityWithRoutesRequest universityWithRoutesRequest)
    {
        String token = authHeader. substring (7);

        Long adminId = jwtTokenProvider.
            getIdFromToken (token);
        
        uniService. createUniversity (universityWithRoutesRequest, adminId);
        return ResponseEntity. noContent (). build ();
    }
}
