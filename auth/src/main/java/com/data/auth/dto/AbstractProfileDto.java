package com. data. auth. dto;

import com. data. auth. domain. enumerations. EducationDegree;
import com. data. auth. domain. enumerations. EducationType;
import com. data. auth. domain. enumerations. Subject;

import lombok. NoArgsConstructor;
import lombok. Data;

import java. util. List;
import java. util. ArrayList;

@Data
@NoArgsConstructor
public abstract class AbstractProfileDto
{
    private Boolean hasMedal;
    private Boolean needDormitory;
    private Boolean needMtc;
    private Boolean needState;
    private Boolean needFree;
    private Integer maxBudget;
    private List <EducationType> educationTypes = new ArrayList <> ();
    private List <EducationDegree> educationDegrees = new ArrayList <> ();
    private List <SimpleEntry <Subject, Short>> exams = new ArrayList <> ();

    public AbstractProfileDto (AbstractProfileDto rhs)
    {
        hasMedal = rhs. getHasMedal ();
        needDormitory = rhs. getHasMedal ();
        needMtc = rhs. getNeedMtc ();
        needState = rhs. getNeedState ();
        needFree = rhs. getNeedFree ();
        maxBudget = rhs. getMaxBudget ();
        educationTypes = new ArrayList (rhs. getEducationTypes ());
        educationDegrees = new ArrayList (rhs. getEducationDegrees ());
        
        exams = new ArrayList <> ();
        List <SimpleEntry <Subject, Short>> rhsExams = rhs. getExams ();
        for (Integer i = 0; i < rhsExams. size (); i++)
        {
            exams. add (new SimpleEntry
                (rhsExams. get (i). getKey (),
                rhsExams. get (i). getValue ()));
        }
    }
}
