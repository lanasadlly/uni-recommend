package com. data. auth. dto;

import com. data. auth. domain. enumerations. EducationDegree;
import com. data. auth. domain. enumerations. EducationType;

import lombok. Data;
import lombok. NoArgsConstructor;

import java. util. ArrayList;
import java. util. List;

@Data
@NoArgsConstructor
public class UniversityRouteDto
{
    private Integer numFreePlaces;
    private Short numPaidPlaces;
    private Integer totalExamScore;
    private Integer termBudget;
    private Long educationRouteId;
    private List <EducationType> educationTypes = new ArrayList <> ();
    private List <EducationDegree> educationDegrees = new ArrayList <> ();
    private List <List <ExamScoreDto>>
        exams = new ArrayList <> ();

    public UniversityRouteDto (UniversityRouteDto rhs)
    {
        numFreePlaces = rhs. numFreePlaces;
        numPaidPlaces = rhs. numPaidPlaces;
        totalExamScore = rhs. totalExamScore;
        termBudget = rhs. termBudget;
        educationRouteId = rhs. educationRouteId;
        educationTypes = new ArrayList (rhs. getEducationTypes ());
        educationDegrees = new ArrayList (rhs. getEducationDegrees ());
        
        exams = new ArrayList <> ();
        List <List <ExamScoreDto>> rhsExams = rhs. getExams ();
        for (Integer i = 0; i < rhsExams. size (); i++)
        {
            List <ExamScoreDto> rhsExam = rhsExams. get (i);
            List <ExamScoreDto> exam = new ArrayList <> ();
            for (Integer j = 0; j < rhsExam. size (); j++)
                exam. add (new ExamScoreDto (rhsExam. get (j)));
            exams. add (exam);
        }
    }
}
