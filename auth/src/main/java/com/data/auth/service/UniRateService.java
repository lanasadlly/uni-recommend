package com. data. auth. service;

import com. data. auth. dto. response. ProfileResponse;
import com. data. auth. dto. response. UniversityWithRoutesResponse;
import com. data. auth. service. common. Matrix;
import com. data. auth. service. common. RateParameters;
import com. data. auth. service. mapper. UniRateServiceHelper;

import org. springframework. transaction. annotation. Transactional;
import org. springframework. stereotype. Service;

import lombok. RequiredArgsConstructor;

import java. util. List;

@Service
@Transactional
@RequiredArgsConstructor
public class UniRateService
{
    private final ProfileService profileService;
    private final UniService uniService;
    private final UniRateServiceHelper helper;
    
    public RateParameters rateUniversities (Long id, List <Long> uniIds)
    {
        ProfileResponse profile = profileService. getProfileById (id);
        RateParameters rateParameters =
            helper. fillRateMatrix (profileService. getRatesById (id));
        rateParameters. setUniIds (uniIds);

        Matrix universities = new Matrix (new Double
            [uniIds. size ()]
            [rateParameters. getRateNames (). size ()]);

        for (Integer i = 0; i < uniIds. size (); i++)
        {
            UniversityWithRoutesResponse uni = uniService.
                getUniversityWithRoutesById (uniIds. get (i));
            List <String> rateNames = rateParameters. getRateNames ();

            for (Integer j = 0; j < rateNames. size (); j++)
            {
                universities. set (i, j, rateUniParameter
                    (profile, uni, rateNames. get (j)));
            }
        }
        
        rateParameters. setUniversities (universities);
        return rateParameters;
    }
    
    public RateParameters rateUniversitiesByFeature
        (Long id, List <Long> uniIds, Long featureId)
    {
        ProfileResponse profile = profileService. getProfileById (id);
        RateParameters rateParameters = helper. fillRateMatrix (featureId);
        rateParameters. setUniIds (uniIds);
        
        Matrix universities = new Matrix
            (new Double [uniIds. size ()] [1]);
        
        for (Integer i = 0; i < uniIds. size (); i++)
        {
            UniversityWithRoutesResponse uni = uniService.
                getUniversityWithRoutesById (uniIds. get (i));
            List <String> rateNames = rateParameters. getRateNames ();
            
            universities. set (i, 0, rateUniParameter
                (profile, uni, rateNames. get (0)));
        }
        
        rateParameters. setUniversities (universities);
        return rateParameters;
    }

    private Double rateUniParameter
        (ProfileResponse profile, UniversityWithRoutesResponse uni, String feature)
    {
        switch (feature)
        {
            case "рейтинг" ->
            {
                return (double) Math. min (10,
                    Math. max (1, 10 - uni. getRanking () / 20));
            }

            case "стоимость обучения" ->
            {
                int avgC = 0;
                if (uni. getUniRoutes (). isEmpty ())
                    avgC = 10;
                for (Integer i = 0; i < uni. getUniRoutes (). size (); i++)
                {
                    avgC += uni. getUniRoutes ().
                        get (i). getTermBudget () /
                        uni. getUniRoutes (). size ();
                }
                return (double) Math. min (10,
                    Math. max (1, 10 - ((avgC - 50000) / 30000)));
            }

            case "локация" ->
            {
                return (double) ((profile. getCities ().
                    contains (uni. getCity ())) ? (10) : (1));
            }

            case "наличие общежитие" ->
            {
                return (double) ((uni.getOwnsDormitory () == true) ? (10) : (1));
            }

            case "наличие ВУЦ" ->
            {
                return (double) ((uni. getOwnsWtc () == true) ? (10) : (1));
            }

            case "стипендиальные программы" ->
            {
                int avgS = (uni. getMinScholarship () +
                    uni. getMaxScholarship ()) / 2;
                return (double) Math. min (10, Math. max (1, avgS / 1000));
            }

            case "государственный вуз" ->
            {
                return (double) ((uni. getIsState () == true) ? (10) : (1));
            }

            case "качество образования" ->
            {
                return (double) uni. getEducationQuality ();
            }

            case "возможности трудоустройства выпускников" ->
            {
                return (double) uni. getStudentEmployment ();
            }

            case "наличие научных лабораторий и исследовательских центров" ->
            {
                return (double) uni. getLaboratories ();
            }

            case "культурная жизнь университета" ->
            {
                return (double) uni. getCulture ();
            }

            case "спортивная инфраструктур" ->
            {
                return (double) uni. getSports ();
            }

            default ->
            {
                throw new IllegalArgumentException ("inappropriate feature name");
            }
        }
    }
}