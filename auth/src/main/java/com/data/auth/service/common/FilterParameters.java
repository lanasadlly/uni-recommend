package com. data. auth. service. common;

import lombok. Data;

@Data
public class FilterParameters
{
    private Long cityId;
    private Integer maxRanking;
    private Long routeId;
    private Boolean ownsDormitory;
    private Boolean ownsWtc;
    private Boolean isState;
    private Long profileId;
}