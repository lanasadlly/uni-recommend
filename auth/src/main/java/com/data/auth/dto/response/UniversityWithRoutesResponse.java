package com. data. auth. dto. response;

import com. data. auth. dto. UniversityRouteDto;

import lombok. EqualsAndHashCode;
import lombok. ToString;
import lombok. Data;
import lombok. NoArgsConstructor;

import java. util. ArrayList;
import java. util. List;

@Data
@EqualsAndHashCode (callSuper = true)
@ToString (callSuper = true)
@NoArgsConstructor
public class UniversityWithRoutesResponse
    extends UniversityResponse
{
    private List <UniversityRouteDto> uniRoutes = new ArrayList <> ();
    
    public UniversityWithRoutesResponse (UniversityWithRoutesResponse rhs)
    {
        super (rhs);

        uniRoutes = new ArrayList <> ();
        List <UniversityRouteDto> rhsUniRoutes = rhs. getUniRoutes ();
        for (Integer i = 0; i < rhsUniRoutes. size (); i++)
        {
            uniRoutes. add (new UniversityRouteDto
                (rhsUniRoutes. get (i)));
        }
    }
}
