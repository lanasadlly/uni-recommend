package com. data. auth. service. mapper;

import com. data. auth. controller. advice. exception. BadParameterException;
import com. data. auth. controller. advice. exception. DuplicatedDataException;
import com. data. auth. controller. advice. exception. NotFoundException;
import com. data. auth. domain. embeddable. ExamKey;
import com. data. auth. domain. embeddable. PairFeatureRateKey;
import com. data. auth. domain. entities. City;
import com. data. auth. domain. entities. EducationRoute;
import com. data. auth. domain. entities. Exam;
import com. data. auth. domain. entities. PairFeatureRate;
import com. data. auth. domain. entities. Profile;
import com. data. auth. domain. entities. UniFeature;
import com. data. auth. domain. enumerations. Subject;
import com. data. auth. dto. request. ProfileRatesRequest;
import com. data. auth. dto. request. ProfileRequest;
import com. data. auth. dto. response. ProfileRatesResponse;
import com. data. auth. dto. response. ProfileResponse;
import com. data. auth. repository. CityRepository;
import com. data. auth. repository. EducationRouteRepository;
import com. data. auth. repository. UniFeatureRepository;
import com. data. auth. dto. SimpleEntry;

import org. springframework. stereotype. Component;

import lombok. RequiredArgsConstructor;

import java. util. ArrayList;
import java. util. HashSet;
import java. util. List;
import java. util. Set;

@Component
@RequiredArgsConstructor
public class ProfileServiceMapper
{
    private final EducationRouteRepository educationRouteRepository;
    private final UniFeatureRepository uniFeatureRepository;
    private final CityRepository cityRepository;
    
    public ProfileResponse mapToProfileResponse (Profile profile)
    {
        ProfileResponse response = new ProfileResponse();
        
        response. setHasMedal (profile. getHasMedal ());
        response. setNeedDormitory (profile. getNeedDormitory ());
        response. setNeedMtc (profile. getNeedMtc ());
        response. setNeedState (profile. getNeedState ());
        response. setNeedFree (profile. getNeedFree ());
        response. setMaxBudget (profile. getMaxBudget ());
        
        response. setEducationTypes (new ArrayList <> (profile. getEducationTypes ()));
        response. setEducationDegrees (new ArrayList <> (profile. getEducationDegrees ()));
        
        List <Exam> exams = profile. getExams ();
        for (Integer i = 0; i < exams. size (); i++)
        {
            response. getExams (). add (new SimpleEntry
                (exams. get (i). getLessonTimesKey (). getSubject (),
                exams. get (i). getScore ()));
        }
        
        List <City> cities = profile. getCities ();
        for (Integer i = 0; i < cities. size (); i++)
            response. getCities (). add (cities. get (i). getName ());
        
        List <EducationRoute> routes = profile. getEducationRoutes ();
        for (Integer i = 0; i < routes. size (); i++)
            response. getEducationRoutes (). add (routes. get (i). getName ());
        
        return response;
    }

    public ProfileRatesResponse mapToProfileRatesResponse (List <PairFeatureRate> rates)
    {
        ProfileRatesResponse response = new ProfileRatesResponse ();
        
        for (Integer i = 0; i < rates. size (); i++)
        {
            SimpleEntry <String, String> feature = new SimpleEntry
                (rates. get (i). getFirstFeature (). getName (),
                rates. get (i). getSecondFeature (). getName ());

            response. getPairFeatureRates (). add (new SimpleEntry
            (feature, rates. get (i). getRate ()));
        }
        
        return response;
    }

    public Profile mapToProfile (Profile profile, ProfileRequest request)
    {
        profile. setHasMedal (request. getHasMedal ());
        profile. setNeedDormitory (request. getNeedDormitory ());
        profile. setNeedMtc (request. getNeedMtc ());
        profile. setNeedState (request. getNeedState ());
        profile. setNeedFree (request. getNeedFree ());
        profile. setMaxBudget (request. getMaxBudget ());
        
        profile. setEducationTypes (new ArrayList <> (request. getEducationTypes ()));
        profile. setEducationDegrees (new ArrayList <> (request. getEducationDegrees ()));
        
        for (Integer i = 0; i < request. getCityIds (). size (); i++)
        {
            City city = cityRepository.
                findById (request. getCityIds (). get (i)).
                orElseThrow (() -> new NotFoundException ("city not found"));
            profile. getCities (). add (city);
        }
        
        for (Integer i = 0; i < request. getEducationRouteIds (). size (); i++)
        {
            EducationRoute route = educationRouteRepository.
                findById (request. getEducationRouteIds (). get (i)).
                orElseThrow (() -> new NotFoundException ("education route not found"));
            profile. getEducationRoutes (). add (route);
        }
        
        List <SimpleEntry <Subject, Short>> exams = request. getExams ();
        for (Integer i = 0; i < exams. size (); i++)
        {
            Exam exam = new Exam ();
            
            ExamKey key = ExamKey. create (exams. get (i). getKey ());
            exam. setLessonTimesKey (key);
            exam. setProfile (profile);
                    
            exam. setScore (exams. get (i). getValue ());
            profile. getExams (). add (exam);
        }

        return profile;
    }

    public void mapPairFeatureRates (Profile profile, ProfileRatesRequest request)
    {
        List <PairFeatureRate> rates = profile. getPairFeatureRates ();
        rates. clear ();
        Set <SimpleEntry <Long, Long>> featuresSet = new HashSet <> ();
        
        List <SimpleEntry <SimpleEntry <Long, Long>, Short>>
            rateDtos = request. getPairFeatureRates ();
        for (Integer i = 0; i < rateDtos. size (); i++)
        {
            PairFeatureRate rate = new PairFeatureRate ();
            
            SimpleEntry <Long, Long> reverseEntry = new SimpleEntry
                (rateDtos. get (i). getKey (). getValue (),
                rateDtos. get (i). getKey (). getKey ());
            
            if (!featuresSet. contains (rateDtos. get (i). getKey ()) &&
                !featuresSet. contains (reverseEntry))
            {
                featuresSet. add (rateDtos. get (i). getKey ());
                featuresSet. add (reverseEntry);
            }
            else
                throw (new DuplicatedDataException ("features comparison was given twice"));
            
            UniFeature first = uniFeatureRepository.
                findById (rateDtos. get (i). getKey (). getKey ()).
                orElseThrow (() -> new NotFoundException ("university feature not found"));
            UniFeature second = uniFeatureRepository.
                findById (rateDtos. get (i). getKey (). getValue ()).
                orElseThrow (() -> new NotFoundException ("university feature not found"));
            
            rate. setFirstFeature (first);
            rate. setSecondFeature (second);
            rate. setRate (rateDtos. get (i). getValue());
            rate. setPairFeatureRateKey (PairFeatureRateKey. create
                (rateDtos. get (i). getKey (). getKey (),
                rateDtos. get (i). getKey (). getValue ()));
            rate. setProfile (profile);
            
            rates. add (rate);
        }
       
        Integer featureCount = uniFeatureRepository. findAll (). size ();
        if (featuresSet. size () / 2 != featureCount * (featureCount - 1) / 2)
            throw (new BadParameterException ("some feature comparison is absent"));
    }
}
