package com. data. auth. security;

import com. data. auth. domain. enumerations. Role;

import io. jsonwebtoken. ExpiredJwtException;
import io. jsonwebtoken. Jwts;
import io. jsonwebtoken. MalformedJwtException;
import io. jsonwebtoken. UnsupportedJwtException;
import io. jsonwebtoken. security. Keys;
import io. jsonwebtoken. security. SignatureException;

import org. springframework. beans. factory. annotation. Value;
import org. springframework. stereotype. Component;

import java. security. Key;

import java. util. Date;

@Component
public class JwtTokenProvider
{
    @Value ("${jwt.secret}")
    private String jwtSecret;
    
    @Value ("${jwt.expiration}")
    private long jwtExpiration;

    private Key getSigningKey()
    {
        return Keys. hmacShaKeyFor (jwtSecret. getBytes ());
    }

    public String generateToken (String login, Role role, Long id)
    {
        Date now = new Date ();
        Date expiryDate = new Date (now. getTime () + jwtExpiration);

        return Jwts. builder ().
            setSubject (login).
            claim ("role", role. name ()).
            claim ("id", id).
            setIssuedAt (now).
            setExpiration (expiryDate).
            signWith (getSigningKey ()).
            compact ();
    }

    public String getLoginFromToken (String token)
    {
        return Jwts. parserBuilder ().
            setSigningKey (getSigningKey ()).
            build ().
            parseClaimsJws (token).
            getBody ().
            getSubject ();
    }
    
    public String getRoleFromToken (String token)
    {
        return (String) Jwts. parserBuilder ().
            setSigningKey (getSigningKey ()).
            build ().
            parseClaimsJws (token).
            getBody ().
            get ("role");
    }
    
    public Long getIdFromToken (String token)
    {
        return Jwts. parserBuilder ().
            setSigningKey (getSigningKey ()).
            build ().
            parseClaimsJws (token).
            getBody ().
            get ("id", Long. class);
    }

    public boolean validateToken (String token)
    {
        try
        {
            Jwts. parserBuilder ().
                setSigningKey (getSigningKey ()).
                build ().
                parseClaimsJws (token);
            
            return true;
        }
        catch
        (
            ExpiredJwtException |MalformedJwtException |
            UnsupportedJwtException | SignatureException |
            IllegalArgumentException e
        )
        {
            return false;
        }
    }
}