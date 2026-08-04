package com. data. auth. dto. request;

import com. data. auth. dto. AbstractProfileDto;

import lombok. NoArgsConstructor;
import lombok. EqualsAndHashCode;
import lombok. ToString;
import lombok. Data;

import java. util. List;
import java. util. ArrayList;

@Data
@EqualsAndHashCode (callSuper = true)
@ToString (callSuper = true)
@NoArgsConstructor
public class ProfileRequest
    extends AbstractProfileDto
{
    private List <Long> cityIds = new ArrayList <> ();
    private List <Long> educationRouteIds = new ArrayList <> ();
    
    public ProfileRequest (ProfileRequest rhs)
    {
        super (rhs);
        cityIds = new ArrayList (rhs. getCityIds ());
        educationRouteIds = new ArrayList (rhs. getEducationRouteIds ());
    }
}
