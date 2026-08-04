package com. data. auth. dto;

import lombok. NoArgsConstructor;
import lombok. Data;

import java. util. ArrayList;
import java. util. List;

@Data
@NoArgsConstructor
public abstract class AbstractProfileRatesDto
    <Type>
{
    private List <SimpleEntry <SimpleEntry <Type, Type>, Short>>
        pairFeatureRates = new ArrayList <> ();

    public AbstractProfileRatesDto (AbstractProfileRatesDto rhs)
    {
        pairFeatureRates = new ArrayList <> ();
        List <SimpleEntry <SimpleEntry <Type, Type>, Short>> rhsPairFeatureRates = rhs. getPairFeatureRates ();
        for (Integer i = 0; i < rhsPairFeatureRates. size (); i++)
        {
            pairFeatureRates. add (new SimpleEntry (new SimpleEntry
                (rhsPairFeatureRates. get (i). getKey (). getKey (),
                rhsPairFeatureRates. get (i). getKey (). getValue ()),
                rhsPairFeatureRates. get (i). getValue ()));
        }
    }
}
