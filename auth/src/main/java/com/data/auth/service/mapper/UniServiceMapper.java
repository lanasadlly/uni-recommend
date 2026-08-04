package com. data. auth. service. mapper;

import com. data. auth. controller. advice. exception. NotFoundException;
import com. data. auth. domain. embeddable. ExamScoreKey;
import com. data. auth. domain. entities. City;
import com. data. auth. domain. entities. EducationRoute;
import com. data. auth. domain. entities. ExamScore;
import com. data. auth. domain. entities. Scholarship;
import com. data. auth. domain. entities. UniRoute;
import com. data. auth. domain. entities. University;
import com. data. auth. dto. ExamScoreDto;
import com. data. auth. dto. UniversityRouteDto;
import com. data. auth. dto. request. UniversityWithRoutesRequest;
import com. data. auth. dto. response. UniversityResponse;
import com. data. auth. dto. response. UniversityWithRoutesResponse;
import com. data. auth. repository. CityRepository;
import com. data. auth. repository. EducationRouteRepository;

import lombok. RequiredArgsConstructor;

import org. springframework. stereotype. Component;

import java. util. ArrayList;
import java. util. List;
import java. util. Objects;

@Component
@RequiredArgsConstructor
public class UniServiceMapper
{
    private final CityRepository cityRepository;
    private final EducationRouteRepository educationRouteRepository;
    
    public UniversityResponse mapToUniversityResponse (University university, Boolean withRoutes)
    {
        UniversityResponse response;
        if (withRoutes)
            response = new UniversityWithRoutesResponse ();
        else
            response = new UniversityResponse ();
        
        response. setId (university. getId ());
        response. setCity (university. getCity (). getName ());
        response. setName (university. getName ());
        response. setDescription (university. getDescription ());
        response. setWebsite (university. getWebsite ());
        response. setRanking (university. getRanking ());
        response. setMedalScore (university. getMedalScore ());
        response. setOwnsDormitory (university. getOwnsDormitory ());
        response. setOwnsWtc (university. getOwnsWtc ());
        response. setIsState (university. getIsState ());
        response. setMinScholarship (university. getScholarship (). getMinimum ());
        response. setMaxScholarship (university. getScholarship (). getMaximum ());
        response. setEducationQuality (university. getEducationQuality ());
        response. setStudentEmployment (university. getStudentEmployment ());
        response. setLaboratories (university. getLaboratories ());
        response. setCulture (university. getCulture ());
        response. setSports (university. getSports ());
        
        return response;
    }

    public UniversityWithRoutesResponse mapToUniversityWithRoutesResponse (University university)
    {
        UniversityWithRoutesResponse response =
            (UniversityWithRoutesResponse)
            mapToUniversityResponse (university, true);
        
        List <UniRoute> routes = university. getUniRoutes ();
        for (Integer i = 0; i < routes. size (); i++)
        {
            response. getUniRoutes (). add
                (mapToUniversityRouteDto (routes. get (i)));
        }
        
        return response;
    }
    
    public UniversityRouteDto mapToUniversityRouteDto (UniRoute uniRoute)
    {
        UniversityRouteDto response = new UniversityRouteDto ();
        
        response. setNumFreePlaces (uniRoute. getNumFreePlaces ());
        response. setNumPaidPlaces (uniRoute. getNumPaidPlaces ());
        response. setTotalExamScore (uniRoute. getTotalExamScore ());
        response. setTermBudget (uniRoute. getTermBudget ());
        response. setEducationRouteId (uniRoute. getEducationRoute (). getId ());
        response. setEducationTypes (uniRoute. getEducationTypes ());
        response. setEducationDegrees (uniRoute. getEducationDegrees ());
        
        List <ExamScore> examScores = uniRoute. getExamScores ();
        List <Short> collectedSubjectNums = new ArrayList <> ();
        for (Integer i = 0; i < examScores. size (); i++)
        {
            Short subjectNum = examScores. get (i). getExamScoreKey (). getSubjectNum ();
            if (!collectedSubjectNums. contains (subjectNum))
            {
                collectedSubjectNums. add (subjectNum);
                List <ExamScoreDto> examScoreDtos = new ArrayList <> ();
                for (Integer j = i; j < examScores. size (); j++)
                {
                    if (Objects. equals
                        (examScores. get (j). getExamScoreKey (). getSubjectNum (),
                        subjectNum))
                    {
                        examScoreDtos. add (mapToExamScoreDto (examScores. get (j)));
                    }
                }
                response. getExams (). add (examScoreDtos);
            }
        }
        
        return response;
    }
    
    public ExamScoreDto mapToExamScoreDto (ExamScore examScore)
    {
        ExamScoreDto response = new ExamScoreDto ();
        
        response. setSubject (examScore. getExamScoreKey (). getSubject ());
        response. setScore (examScore. getScore ());
        response. setIsFree (examScore. getExamScoreKey (). getIsFree ());
        
        return response;
    }
    
    public University mapToUniversity (UniversityWithRoutesRequest request)
    {
        University university = new University ();
        
        university. setName (request. getName ());
        university. setDescription (request. getDescription ());
        university. setWebsite (request. getWebsite ());
        university. setRanking (request. getRanking ());
        university. setMedalScore (request. getMedalScore ());
        university. setOwnsDormitory (request. getOwnsDormitory ());
        university. setOwnsWtc (request. getOwnsWtc ());
        university. setIsState (request. getIsState ());
        
        Scholarship scholarship = new Scholarship ();
        scholarship. setMinimum (request. getMinScholarship ());
        scholarship. setMaximum (request. getMaxScholarship ());
        
        university. setScholarship (scholarship);
        university. setEducationQuality (request. getEducationQuality ());
        university. setStudentEmployment (request. getStudentEmployment ());
        university. setLaboratories (request. getLaboratories ());
        university. setCulture (request. getCulture ());
        university. setSports (request. getSports ());
        
        City city = cityRepository.
            findById (request. getCityId ()).
            orElseThrow (() -> new NotFoundException ("city not found"));
        university. setCity (city);
 
        return university;
    }

    public UniRoute mapToUniRoute (UniversityRouteDto routeDto)
    {
        UniRoute route = new UniRoute ();

        route. setNumFreePlaces (routeDto. getNumFreePlaces ());
        route. setNumPaidPlaces (routeDto. getNumPaidPlaces ());
        route. setTotalExamScore (routeDto. getTotalExamScore ());
        route. setTermBudget (routeDto. getTermBudget ());
        route. setNumFreePlaces (routeDto. getNumFreePlaces ());
        route. setNumFreePlaces (routeDto. getNumFreePlaces ());
        route. setNumFreePlaces (routeDto. getNumFreePlaces ());
        route. setNumFreePlaces (routeDto. getNumFreePlaces ());
        route. setEducationTypes (new ArrayList <> (routeDto. getEducationTypes ()));
        route. setEducationDegrees (new ArrayList <> (routeDto. getEducationDegrees ()));
        EducationRoute educationRoute = educationRouteRepository.
            findById (routeDto. getEducationRouteId ()).
            orElseThrow (() -> new NotFoundException ("education route not found"));
        route. setEducationRoute (educationRoute);
        
        return route;
    }

    public ExamScore mapToExamScore (ExamScoreDto examDto, Short subjectNum)
    {
        ExamScore examScore = new ExamScore ();
        
        examScore. setScore (examDto. getScore ());
        ExamScoreKey examScoreKey = ExamScoreKey. create (
            examDto. getSubject (), subjectNum,
            examDto. getIsFree ());
        examScore. setExamScoreKey (examScoreKey);

        return examScore;
    }
}
