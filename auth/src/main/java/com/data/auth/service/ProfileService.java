package com. data. auth. service;

import com. data. auth. controller. advice. exception. AlreadyExistsException;
import com. data. auth. controller. advice. exception. NotFoundException;
import com. data. auth. domain. entities. Profile;
import com. data. auth. dto. request. ProfileRatesRequest;
import com. data. auth. dto. request. ProfileRequest;
import com. data. auth. dto. response. ProfileRatesResponse;
import com. data. auth. dto. response. ProfileResponse;
import com. data. auth. repository. ExamRepository;
import com. data. auth. repository. ProfileRepository;
import com. data. auth. repository. RatesRepository;
import com. data. auth. service. mapper. ProfileServiceMapper;

import lombok. RequiredArgsConstructor;

import org. springframework. stereotype. Service;
import org. springframework. transaction. annotation. Transactional;

@Service
@Transactional
@RequiredArgsConstructor
public class ProfileService
{
    private final ProfileRepository profileRepository;
    private final ProfileServiceMapper mapper;
    private final ExamRepository examRepository;
    private final RatesRepository ratesRepository;
    
    public ProfileResponse getProfileById (Long id)
    {
        Profile profile = profileRepository.
            findByMemberId (id).
            orElseThrow (() -> new NotFoundException ("profile not found"));
        
        return mapper. mapToProfileResponse (profile);
    }

    public ProfileRatesResponse getRatesById (Long id)
    {
        Profile profile = profileRepository.
            findByMemberId (id).
            orElseThrow (() -> new NotFoundException ("profile not found"));

        return mapper. mapToProfileRatesResponse
            (profile. getPairFeatureRates ());
    }

    public void updateProfile (Long id, ProfileRequest request)
    {
        Profile profile = profileRepository.
            findByMemberId (id).
            orElseThrow (() -> new NotFoundException ("profile not found"));

        examRepository. deleteAllByProfileId (profile. getId ());
        profile. getEducationRoutes (). clear ();
        profile. getCities (). clear ();
        profileRepository. flush ();

        Profile newProfile = mapper. mapToProfile (profile, request);

        newProfile. setPairFeatureRates (profile. getPairFeatureRates ());
        newProfile. setMemberId (id);
        newProfile. setId (profile. getId ());
        
        profileRepository. save (newProfile);
    }

    public void updateRates (Long id, ProfileRatesRequest request)
    {
        Profile profile = profileRepository.
            findByMemberId (id).
            orElseThrow (() -> new NotFoundException ("profile not found"));

        ratesRepository. deleteAllByProfileId (profile. getId ());
        profileRepository. flush ();

        mapper. mapPairFeatureRates (profile, request);

        profileRepository. save (profile);
    }

    public void deleteProfile (Long id)
    {
        Profile profile = profileRepository.
            findByMemberId (id).
            orElseThrow (() -> new NotFoundException ("profile not found"));
        
        profileRepository. delete (profile);
    }

    public void createProfile (Long id, ProfileRequest request)
    {
        if (profileRepository. existsByMemberId (id))
            throw new AlreadyExistsException ("profile already exist");
        
        Profile profile = mapper. mapToProfile (new Profile (), request);
        profile. setMemberId (id);
        profileRepository. save (profile);
    }

    public void createRates (Long id, ProfileRatesRequest request)
    {
        Profile profile = profileRepository.
            findByMemberId (id).
            orElseThrow (() -> new NotFoundException ("profile not found"));

        if (!profile. getPairFeatureRates (). isEmpty ())
            throw new AlreadyExistsException ("profile rates already exist");

        mapper. mapPairFeatureRates (profile, request);
        profileRepository. save (profile);
    }
}