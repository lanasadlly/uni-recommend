package com. data. auth. service;

import com. data. auth. controller. advice. exception. BadCrException;
import com. data. auth. service. common. Matrix;
import com. data. auth. service. common. RateParameters;
import com. data. auth. dto. SimpleEntry;

import lombok. RequiredArgsConstructor;

import java. util. stream. IntStream;
import java. util. ArrayList;
import java. util. Comparator;
import java. util. List;

import org. springframework. stereotype. Service;

@Service
@RequiredArgsConstructor
public class AhpService
{
    private static final double [] riValues = new double []
        {0.0, 0.0, 0.58, 0.9, 1.12,
        1.24, 1.32, 1.41, 1.45, 1.49,
        1.51, 1.54, 1.56, 1.57, 1.59};
    
    public List <SimpleEntry <Long, Short>>
        getFinalWeights (Boolean ignoreCr, RateParameters params)
    {
        Matrix universities = params. getUniversities ();
        Matrix rates = params. getRates ();
        
        Matrix rateMatrix = new Matrix
            (new Double [] [] {rates. weights ()}).
            transpose ();
        
        if (!ignoreCr)
            checkCr (rates, rateMatrix);

        Double [] [] uniWeights = IntStream.
            range (0, rates. height ()).
            parallel ().
            mapToObj (i -> getWeightsByFeature (universities. column (i))).
            toArray (size -> new Double [size] []);

        Double [] weights = new Matrix (uniWeights).
            transpose ().
            multipliedBy (rates).
            transpose (). data () [0];
        
        List <SimpleEntry <Long, Short>> finalWeights = new ArrayList <> ();
        for (Integer i = 0; i < params. getUniIds (). size (); i++)
        {
            finalWeights. add (new SimpleEntry
                (params. getUniIds (). get (i), (short) (weights [i] * 100)));
        }
        
        finalWeights. sort (Comparator. comparing
            (SimpleEntry :: getValue, Comparator. reverseOrder ()));
        
        return finalWeights;
    }

    public List <SimpleEntry <Long, Short>>
        getWeightsByFeature (RateParameters params)
    {
        Double [] weights = getWeightsByFeature
            (params. getUniversities (). transpose (). data () [0]);
        
        List <SimpleEntry <Long, Short>> featureWeights = new ArrayList <> ();
        for (Integer i = 0; i < params. getUniIds (). size (); i++)
        {
            featureWeights. add (new SimpleEntry
                (params. getUniIds (). get (i), (short) (weights[i] * 100)));
        }
        
        featureWeights. sort (Comparator. comparing
            (SimpleEntry :: getValue, Comparator. reverseOrder ()));
        
        return featureWeights;
    }
    
    private void checkCr (Matrix rates, Matrix rateMatrix)
    {
        Matrix multiplied = rates. multipliedBy (rateMatrix);
        Double lambdaMax = (double) 0;
        
        for (Integer i = 0; i < multiplied. height (); i++)
        {
            lambdaMax += multiplied. item (0, i) /
                rateMatrix. item (0, i) /
                multiplied. height ();
        }

        Double ci = (lambdaMax - multiplied. height ()) /
            (multiplied. height () - 1);
        Double ri = (multiplied. height () <= 15) ? (riValues [multiplied. height ()]) :
            (1.98 * (multiplied. height () - 2) / multiplied. height ());
        
        Double cr = ci / ri;
        
        if (cr > 0.1)
            throw new BadCrException ("bad cr");
    }
        
    private Double [] getWeightsByFeature (Double [] featureRates)
    {
        Matrix rateMatrix = new Matrix
            (new Double [featureRates. length] [featureRates. length]);

        for (Integer i = 0; i < rateMatrix. height (); i++)
        {
            for (Integer k = 0; k <= i; k++)
            {
                rateMatrix. set (i, k, featureRates [i] / featureRates [k]);
                rateMatrix. set (k, i, featureRates [k] / featureRates [i]);
            }
        }

        return rateMatrix. weights ();
    }
}
