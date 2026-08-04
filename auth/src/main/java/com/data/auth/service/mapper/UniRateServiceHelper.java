package com. data. auth. service. mapper;

import com. data. auth. controller. advice. exception. BadParameterException;
import com. data. auth. controller. advice. exception. DuplicatedDataException;
import com. data. auth. controller. advice. exception. NotFoundException;
import com. data. auth. domain. entities. UniFeature;
import com. data. auth. dto. response. ProfileRatesResponse;
import com. data. auth. repository. UniFeatureRepository;
import com. data. auth. service. common. Matrix;
import com. data. auth. service. common. RateParameters;
import com. data. auth. dto. SimpleEntry;

import lombok. RequiredArgsConstructor;

import org. springframework. stereotype. Component;

import java. util. ArrayList;
import java. util. HashSet;
import java. util. List;
import java. util. Set;

@Component
@RequiredArgsConstructor
public class UniRateServiceHelper
{
    private final UniFeatureRepository uniFeatureRepository;
    
    public RateParameters fillRateMatrix (ProfileRatesResponse rates)
    {
        List <SimpleEntry <SimpleEntry <String, String>, Short>>
            rateList = rates. getPairFeatureRates ();

        Set <SimpleEntry <String, String>> featuresSet = new HashSet <> ();
        List <UniFeature> uniFeatures = uniFeatureRepository. findAll ();
        
        List <String> rateNames = new ArrayList <> ();
        for (Integer i = 0; i < uniFeatures. size (); i++)
            rateNames. add (uniFeatures. get (i). getName ());
        
        Matrix rateMatrix = new Matrix
            (new Double [uniFeatures. size ()]
            [uniFeatures. size ()]);

        for (Integer i = 0; i < rateList. size (); i++)
        {
            SimpleEntry <SimpleEntry <String, String>, Short>
                rate = rateList. get (i);

            if (rate. getValue () < 1 || rate. getValue () > 10)
                throw (new IllegalArgumentException ("inappropriate feature comparison"));

            SimpleEntry <String, String> reverseEntry = new SimpleEntry
                (rate. getKey (). getValue (),
                rate. getKey (). getKey ());

            if (!featuresSet. contains (rate. getKey ()) &&
                !featuresSet. contains (reverseEntry))
            {
                featuresSet. add (rate. getKey ());
                featuresSet. add (reverseEntry);
            }
            else
                throw (new DuplicatedDataException ("features comparison was given twice"));
            
            Integer firstIndex = rateNames. indexOf (rate. getKey (). getKey ());
            Integer secondIndex = rateNames. indexOf (rate. getKey (). getValue ());
            
            rateMatrix. set (firstIndex, secondIndex, (double) rate. getValue ());
            rateMatrix. set (secondIndex, firstIndex, (double) 1 / rate. getValue ());
        }
        
        Integer featureCount = uniFeatures. size ();
        
        if (featuresSet. size () / 2 != featureCount * (featureCount - 1) / 2)
            throw (new BadParameterException ("some feature comparison is absent"));
        
        for (Integer i = 0; i < uniFeatures. size (); i++)
            rateMatrix. set (i, i, 1.0);
        
        RateParameters rateParameters = new RateParameters ();
        rateParameters. setRates (rateMatrix);
        rateParameters. setRateNames (rateNames);

        return rateParameters;
    }
    
    public RateParameters fillRateMatrix (Long featureId)
    {
        RateParameters rateParameters = new RateParameters ();
        rateParameters. setRateNames (new ArrayList <> ());

        rateParameters. getRateNames (). add
            (uniFeatureRepository.
            findById (featureId).
            orElseThrow (() -> new NotFoundException ("university feature not found")).
            getName ());

        Integer featureCount = rateParameters. getRateNames (). size ();
        Matrix rateMatrix = new Matrix
            (new Double [featureCount] [featureCount]);
        
        for (Integer i = 0; i < featureCount; i++)
        {
            for (Integer j = 0; j < featureCount; j++)
                rateMatrix. set (i, j, 1.0);
        }
        rateParameters. setRates (rateMatrix);

        return rateParameters;
    }
}
