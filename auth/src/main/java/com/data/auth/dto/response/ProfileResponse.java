package com. data. auth. dto. response;

import com. data. auth. dto. AbstractProfileDto;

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
public class ProfileResponse
    extends AbstractProfileDto
{
    private List <String> cities = new ArrayList <> ();
    private List <String> educationRoutes = new ArrayList <> ();
    
    public ProfileResponse (ProfileResponse rhs)
    {
        super (rhs);
        cities = new ArrayList (rhs. getCities ());
        educationRoutes = new ArrayList (rhs. getEducationRoutes ());
    }
}
