package com. data. auth. service;

import com. data. auth. controller. advice. exception. NotFoundException;
import com. data. auth. domain. entities. ExamScore;
import com. data. auth. domain. entities. Member;
import com. data. auth. domain. entities. UniRoute;
import com. data. auth. domain. entities. University;
import com. data. auth. domain. enumerations. Role;
import com. data. auth. dto. ExamScoreDto;
import com. data. auth. dto. UniversityRouteDto;
import com. data. auth. dto. request. UniversityWithRoutesRequest;
import com. data. auth. dto. response. UniversityResponse;
import com. data. auth. dto. response. UniversityWithRoutesResponse;
import com. data. auth. repository. ExamScoresRepository;
import com. data. auth. repository. MemberRepository;
import com. data. auth. repository. UniRepository;
import com. data. auth. repository. UniRouteRepository;
import com. data. auth. service. common. FilterParameters;
import com. data. auth. service. mapper. UniServiceMapper;

import lombok. RequiredArgsConstructor;

import org. springframework. stereotype. Service;
import org. springframework. transaction. annotation. Transactional;
import org. springframework. security. access. AccessDeniedException;

import java. util. List;

@Service
@Transactional
@RequiredArgsConstructor
public class UniService
{
    private final UniRepository uniRepository;
    private final UniRouteRepository uniRouteRepository;
    private final ExamScoresRepository examScoresRepository;
    private final MemberRepository memberRepository;
    private final UniServiceMapper mapper;

    public UniversityResponse getUniversityById (Long id)
    {
        University university = uniRepository.
            findById (id).
            orElseThrow (() -> new NotFoundException ("university not found"));

        return mapper. mapToUniversityResponse (university, false);
    }

    public UniversityWithRoutesResponse getUniversityWithRoutesById (Long id)
    {
        University university = uniRepository.
            findById (id).
            orElseThrow (() -> new NotFoundException ("university not found"));

        return mapper. mapToUniversityWithRoutesResponse (university);
    }
    
    public void deleteUniversityById (Long id, Long adminId)
    {
        Member admin = memberRepository.
            findById (adminId).
            orElseThrow (() -> new NotFoundException ("admin not found"));

        if (admin. getRole () != Role. ADMIN)
            throw new AccessDeniedException ("access denied");
        
        University university = uniRepository.
            findById (id).
            orElseThrow (() -> new NotFoundException ("university not found"));
        
        List <UniRoute> routes = uniRouteRepository. findAllByUniversityId (id);
        for (Integer i = 0; i < routes. size (); i++)
        {
            examScoresRepository. deleteAllByUniRouteId (routes. get (i). getId ());
            routes. get (i). getExamScores (). clear ();
            examScoresRepository. flush ();
        }
        
        uniRouteRepository. deleteAllByUniversityId (id);
        university. getUniRoutes (). clear ();
        uniRepository. flush ();
        
        uniRepository. delete (university);
    }
    
    public void createUniversity (UniversityWithRoutesRequest request, Long adminId)
    {
        Member admin = memberRepository.
            findById (adminId).
            orElseThrow (() -> new NotFoundException ("admin not found"));

        if (admin. getRole () != Role. ADMIN)
            throw new AccessDeniedException ("access denied");
        
        University university = mapper. mapToUniversity (request);
        
        uniRepository. save (university);
        
        List <UniversityRouteDto> routeDtos = request. getUniRoutes ();
        List <UniRoute> routes = university. getUniRoutes ();
        
        for (Integer i = 0; i < routeDtos. size (); i++)
        {
            UniRoute route = mapper. mapToUniRoute (routeDtos. get (i));
            route. setUniversity (university);
            uniRouteRepository. save (route);
            routes. add (route);
        }
        
        for (Integer k = 0; k < routes. size (); k++)
        {
            List <List <ExamScoreDto>> examDtos = routeDtos. get (k). getExams ();
            for (Short i = 0; i < examDtos. size (); i++)
            {
                for (Integer j = 0; j < examDtos. get (i). size (); j++)
                {
                    ExamScore exam = mapper.
                        mapToExamScore (examDtos. get (i). get (j), i);
                    exam. setUniRoute (routes. get (k));
                    examScoresRepository. save (exam);
                }
            }
        }
    }

    public void updateUniversity (Long id, UniversityWithRoutesRequest request, Long adminId)
    {
        Member admin = memberRepository.
            findById (adminId).
            orElseThrow (() -> new NotFoundException ("admin not found"));

        if (admin. getRole () != Role. ADMIN)
            throw new AccessDeniedException ("access denied");
        
        University university = uniRepository.
            findById (id).
            orElseThrow (() -> new NotFoundException ("university not found"));
        
        List <UniRoute> routes = uniRouteRepository. findAllByUniversityId (id);
        for (Integer i = 0; i < routes. size (); i++)
        {
            examScoresRepository. deleteAllByUniRouteId (routes. get (i). getId ());
            routes. get (i). getExamScores (). clear ();
            examScoresRepository. flush ();
        }
        
        uniRouteRepository. deleteAllByUniversityId (id);
        university. getUniRoutes (). clear ();
        uniRepository. flush ();
        
        University newUniversity = mapper. mapToUniversity (request);
        newUniversity. setId (id);
        uniRepository. save (newUniversity);
        
        List <UniversityRouteDto> routeDtos = request. getUniRoutes ();
        routes = newUniversity. getUniRoutes ();
        
        for (Integer i = 0; i < routeDtos. size (); i++)
        {
            UniRoute route = mapper. mapToUniRoute (routeDtos. get (i));
            route. setUniversity (newUniversity);
            uniRouteRepository. save (route);
            routes. add (route);
        }
        
        for (Integer k = 0; k < routes. size (); k++)
        {
            List <List <ExamScoreDto>> examDtos = routeDtos. get (k). getExams ();
            for (Short i = 0; i < examDtos. size (); i++)
            {
                for (Integer j = 0; j < examDtos. get (i). size (); j++)
                {
                    ExamScore exam = mapper.
                        mapToExamScore (examDtos. get (i). get (j), i);
                    exam. setUniRoute (routes. get (k));
                    examScoresRepository. save (exam);
                }
            }
        }
    }
    
    public List <Long> getFilteredIds (FilterParameters filter)
    {
        return uniRepository. findFilteredIds (filter);
    }
}