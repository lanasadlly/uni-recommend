package com. data. auth. security;

import jakarta. servlet .FilterChain;
import jakarta. servlet. ServletException;
import jakarta. servlet. http. HttpServletRequest;
import jakarta. servlet. http. HttpServletResponse;

import lombok. RequiredArgsConstructor;

import java. io. IOException;
import java. util. List;

import org. springframework. security. authentication. UsernamePasswordAuthenticationToken;
import org. springframework. security. core. authority. SimpleGrantedAuthority;
import org. springframework. security. core. context. SecurityContextHolder;

import org. springframework. web. filter. OncePerRequestFilter;

@RequiredArgsConstructor
public class JwtAuthFilter
    extends OncePerRequestFilter
{
    private final JwtTokenProvider jwtTokenProvider;
    
    @Override
    protected void doFilterInternal
    (
        HttpServletRequest request,
        HttpServletResponse response,
        FilterChain chain
    )
        throws IOException, ServletException
    {
        try
        {
            String authHeader = request. getHeader ("Authorization");
            if (authHeader == null || !authHeader. startsWith ("Bearer "))
            {
                chain. doFilter (request, response);
                return;
            }

            String token = authHeader. substring (7);
            if (jwtTokenProvider. validateToken (token))
            {
                String login = jwtTokenProvider. getLoginFromToken (token);
                String role = jwtTokenProvider. getRoleFromToken (token);
                UsernamePasswordAuthenticationToken auth =
                    new UsernamePasswordAuthenticationToken
                (
                    login,
                    null,
                    List. of (new SimpleGrantedAuthority ("ROLE_" + role))
                );
                SecurityContextHolder. getContext (). setAuthentication (auth);
            }
        }
        catch (ServletException | IOException e)
        {
            SecurityContextHolder. clearContext ();
            response. sendError (HttpServletResponse. SC_UNAUTHORIZED, "invalid JWT");
            return;
        }

        chain. doFilter (request, response);
    }
}