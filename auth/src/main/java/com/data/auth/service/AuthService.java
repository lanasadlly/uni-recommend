package com. data. auth. service;

import com. data. auth. controller. advice. exception. AlreadyExistsException;
import com. data. auth. controller. advice. exception. BadParameterException;
import com. data. auth. controller. advice. exception. NotFoundException;
import com. data. auth. domain. entities. Member;
import com. data. auth. domain. enumerations. Role;
import com. data. auth. dto. request. LoginRequest;
import com. data. auth. dto. request. RegisterRequest;
import com. data. auth. dto. response. LoginResponse;
import com. data. auth. repository. MemberRepository;
import com. data. auth. security. JwtTokenProvider;

import jakarta. transaction. Transactional;

import lombok. RequiredArgsConstructor;

import org. springframework. security. access. AccessDeniedException;
import org. springframework. security. authentication. BadCredentialsException;
import org. springframework. security. crypto. password. PasswordEncoder;
import org. springframework. stereotype. Service;

@Service
@Transactional
@RequiredArgsConstructor
public class AuthService
{
    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    public LoginResponse authenticate (LoginRequest request)
    {
        Member member = memberRepository.
            findByLogin (request. getLogin ())
            .orElseThrow (() -> new BadCredentialsException ("invalid credentials"));

        if (!passwordEncoder. matches
            (request. getPassword (), member. getPassword ()))
        {
            throw new BadCredentialsException ("invalid credentials");
        }

        String token = jwtTokenProvider. generateToken
            (member. getLogin (), member. getRole (), member. getId ());
        
        LoginResponse response = new LoginResponse ();
        response. setToken (token);
        response. setRole (member. getRole ());
        
        return response;
    }

    public void register (RegisterRequest request)
    {
        if (memberRepository. existsByLogin (request. getLogin ()))
            throw new AlreadyExistsException ("login already exists");

        Member member = new Member ();
        member. setLogin (request. getLogin ());
        member. setPassword (passwordEncoder. encode (request. getPassword ()));
        member. setRole (Role. ORD);

        memberRepository. save (member);
    }

    public void changeUserRole (String adminLogin, String userLogin)
    {
        Member admin = memberRepository.
            findByLogin (adminLogin).
            orElseThrow (() -> new NotFoundException ("admin not found"));

        if (admin. getRole () != Role. ADMIN)
            throw new AccessDeniedException ("access denied");

        Member user = memberRepository.
            findByLogin (userLogin).
            orElseThrow(() -> new NotFoundException ("user not found"));

        if (user. getRole () == Role. ADMIN)
            throw new BadParameterException ("user is already admin");

        user. setRole (Role. ADMIN);
        memberRepository. save (user);
    }
}