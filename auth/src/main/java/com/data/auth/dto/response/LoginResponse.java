package com. data. auth. dto. response;

import com. data. auth. domain. enumerations. Role;

import lombok. Data;

@Data
public class LoginResponse
{
    private String token;
    private Role role;
}
