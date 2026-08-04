package com. data. auth. dto. response;

import com. data. auth. dto. SimpleEntry;

import lombok. NoArgsConstructor;
import lombok. AccessLevel;
import lombok. EqualsAndHashCode;
import lombok. Getter;
import lombok. Setter;
import lombok. ToString;
import lombok. Data;

import java. util. List;

@Data
@EqualsAndHashCode (callSuper = true)
@ToString (callSuper = true)
@NoArgsConstructor
public class ProfileWithRatesResponse
    extends ProfileResponse
{
    @Getter (AccessLevel. NONE)
    @Setter (AccessLevel. NONE)
    ProfileRatesResponse profileRatesResponse;
    
    public ProfileWithRatesResponse (ProfileWithRatesResponse rhs)
    {
        super (rhs);
    }
    
    public List <SimpleEntry <SimpleEntry <String, String>, Short>> getPairFeatureRates ()
    {
        return profileRatesResponse. getPairFeatureRates ();
    }
    
    public void setPairFeatureRates (List <SimpleEntry <SimpleEntry <String, String>, Short>> pairFeatureRates)
    {
        profileRatesResponse. setPairFeatureRates (pairFeatureRates);
    }
}
