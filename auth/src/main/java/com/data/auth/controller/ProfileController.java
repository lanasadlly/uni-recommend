package com. data. auth. controller;

import com. data. auth. dto. request. ProfileRatesRequest;
import com. data. auth. dto. request. ProfileRequest;
import com. data. auth. dto. response. ProfileRatesResponse;
import com. data. auth. dto. response. ProfileResponse;
import com. data. auth. security. JwtTokenProvider;
import com. data. auth. service. ProfileService;

import lombok. RequiredArgsConstructor;

import org. springframework. http. ResponseEntity;

import org. springframework. web. bind. annotation. CrossOrigin;
import org. springframework. web. bind. annotation. DeleteMapping;
import org. springframework. web. bind. annotation. GetMapping;
import org. springframework. web. bind. annotation. PostMapping;
import org. springframework. web. bind. annotation. PutMapping;
import org. springframework. web. bind. annotation. RequestBody;
import org. springframework. web. bind. annotation. RequestHeader;
import org. springframework. web. bind. annotation. RequestMapping;
import org. springframework. web. bind. annotation. RestController;

@RestController
@RequestMapping ("/profile")
@RequiredArgsConstructor
@CrossOrigin (origins = "*")
public class ProfileController
{
    private final ProfileService profileService;
    private final JwtTokenProvider jwtTokenProvider;

    @GetMapping
    public ResponseEntity <ProfileResponse> getProfile
        (@RequestHeader ("Authorization") String authHeader)
    {
        String token = authHeader. substring (7);
        Long id = jwtTokenProvider. getIdFromToken (token);
        
        ProfileResponse response = profileService. getProfileById (id);
        return ResponseEntity. ok (response);
    }

    @GetMapping ("/rates")
    public ResponseEntity <ProfileRatesResponse> getRates
        (@RequestHeader ("Authorization") String authHeader)
    {
        String token = authHeader. substring (7);
        Long id = jwtTokenProvider. getIdFromToken (token);
        
        return ResponseEntity. ok
            (profileService. getRatesById (id));
    }
    
    @PutMapping
    public ResponseEntity <Void> updateProfile
    (
        @RequestHeader ("Authorization") String authHeader,
        @RequestBody ProfileRequest profileRequest
    )
    {
        String token = authHeader. substring (7);
        Long id = jwtTokenProvider. getIdFromToken (token);

        profileService. updateProfile (id, profileRequest);
        return ResponseEntity. noContent (). build ();
    }
        
    @PutMapping ("/rates")
    public ResponseEntity <Void> updateRates
    (
        @RequestHeader ("Authorization") String authHeader,
        @RequestBody ProfileRatesRequest profileRatesRequest
    )
    {
        String token = authHeader. substring (7);
        Long id = jwtTokenProvider. getIdFromToken (token);
        
        profileService. updateRates (id, profileRatesRequest);
        return ResponseEntity. noContent (). build ();
    }

    @DeleteMapping
    public ResponseEntity <Void> deleteProfile
        (@RequestHeader ("Authorization") String authHeader)
    {
        String token = authHeader. substring (7);
        Long id = jwtTokenProvider. getIdFromToken (token);
        
        profileService. deleteProfile (id);
        return ResponseEntity. noContent (). build ();
    }

    @PostMapping
    public ResponseEntity <Void> createProfile
    (
        @RequestHeader ("Authorization") String authHeader,
        @RequestBody ProfileRequest profileRequest
    )
    {
        String token = authHeader. substring (7);
        Long id = jwtTokenProvider. getIdFromToken (token);
        
        profileService. createProfile (id, profileRequest);
        return ResponseEntity. noContent (). build ();
    }

    @PostMapping ("/rates")
    public ResponseEntity <Void> createRates
    (
        @RequestHeader ("Authorization") String authHeader,
        @RequestBody ProfileRatesRequest profileRatesRequest
    )
    {
        String token = authHeader. substring (7);
        Long id = jwtTokenProvider. getIdFromToken (token);
        
        profileService. createRates (id, profileRatesRequest);
        return ResponseEntity. noContent (). build ();
    }
}