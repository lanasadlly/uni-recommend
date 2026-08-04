package com. data. auth. dto;

import lombok. Data;
import lombok. NoArgsConstructor;

@Data
@NoArgsConstructor
public abstract class AbstractUniversityDto
{
    private String name;
    private String description;
    private String website;
    private Integer ranking;
    private Short medalScore;
    private Boolean ownsDormitory;
    private Boolean ownsWtc;
    private Boolean isState;
    private Integer minScholarship;
    private Integer maxScholarship;
    private Short educationQuality;
    private Short studentEmployment;
    private Short laboratories;
    private Short culture;
    private Short sports;
    
    public AbstractUniversityDto (AbstractUniversityDto rhs)
    {
        name = rhs. getName ();
        description = rhs. getDescription ();
        website = rhs. getWebsite ();
        ranking = rhs. getRanking ();
        medalScore = rhs. getMedalScore ();
        ownsDormitory = rhs. getOwnsDormitory ();
        ownsWtc = rhs. getOwnsWtc ();
        isState = rhs. getIsState ();
        minScholarship = rhs. getMinScholarship ();
        maxScholarship = rhs. getMaxScholarship ();
        educationQuality = rhs. getEducationQuality ();
        studentEmployment = rhs. getStudentEmployment ();
        laboratories = rhs. getLaboratories ();
        sports = rhs. getSports ();
    }
}
