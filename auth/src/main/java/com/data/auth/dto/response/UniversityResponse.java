package com. data. auth. dto. response;

import com. data. auth. dto. AbstractUniversityDto;

import lombok. EqualsAndHashCode;
import lombok. ToString;
import lombok. Data;
import lombok. NoArgsConstructor;

@Data
@EqualsAndHashCode (callSuper = true)
@ToString (callSuper = true)
@NoArgsConstructor
public class UniversityResponse
    extends AbstractUniversityDto
{
    private Long id;
    private String city;
    
    public UniversityResponse (UniversityResponse rhs)
    {
        super (rhs);
        id = rhs. getId ();
        city = rhs. getCity ();
    }
}
