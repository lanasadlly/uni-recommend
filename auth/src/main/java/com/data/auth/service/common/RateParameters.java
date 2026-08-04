package com. data. auth. service. common;

import lombok. Data;

import java. util. List;

@Data
public class RateParameters
{
    Matrix universities;
    Matrix rates;
    List <Long> uniIds;
    List <String> rateNames;
}
