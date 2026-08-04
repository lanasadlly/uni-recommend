package com. data. auth. dto. request;

import com. data. auth. dto. AbstractUniversityDto;
import com. data. auth. dto. UniversityRouteDto;

import lombok. NoArgsConstructor;
import lombok. EqualsAndHashCode;
import lombok. ToString;
import lombok. Data;

import java. util. ArrayList;
import java. util. List;

@Data
@EqualsAndHashCode (callSuper = true)
@ToString (callSuper = true)
@NoArgsConstructor
public class UniversityWithRoutesRequest
    extends AbstractUniversityDto
{
    private Long cityId;
    private List <UniversityRouteDto> uniRoutes = new ArrayList <> ();
    
    public UniversityWithRoutesRequest (UniversityWithRoutesRequest rhs)
    {
        super (rhs);
        cityId = rhs. getCityId ();
        
        uniRoutes = new ArrayList <> ();
        List <UniversityRouteDto> rhsUniRoutes = rhs. getUniRoutes ();
        for (Integer i = 0; i < rhsUniRoutes. size (); i++)
        {
            uniRoutes. add (new UniversityRouteDto
                (rhsUniRoutes. get (i)));
        }
    }
}
