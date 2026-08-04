package com. data. auth. dto;

import com. data. auth. domain. enumerations. Subject;

import lombok. Data;
import lombok. NoArgsConstructor;

@Data
@NoArgsConstructor
public class ExamScoreDto
{
    private Subject subject;
    private Short score;
    private Boolean isFree;
    
    public ExamScoreDto (ExamScoreDto rhs)
    {
        subject = rhs. getSubject ();
        score = rhs. getScore ();
        isFree = rhs. getIsFree ();
    }
}
