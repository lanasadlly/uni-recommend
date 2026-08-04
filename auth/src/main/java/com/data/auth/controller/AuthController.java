package com. data. auth. controller;

import com. data. auth. dto. request. LoginRequest;
import com. data. auth. dto. request. RegisterRequest;
import com. data. auth. dto. response. LoginResponse;
import com. data. auth. security. JwtTokenProvider;
import com. data. auth. service. AuthService;

import lombok. RequiredArgsConstructor;

import org. springframework. http. ResponseEntity;
import org. springframework. web. bind. annotation. CrossOrigin;
import org. springframework. web. bind. annotation. PathVariable;
import org. springframework. web. bind. annotation. PostMapping;
import org. springframework. web. bind. annotation. PutMapping;
import org. springframework. web. bind. annotation. RequestBody;
import org. springframework. web. bind. annotation. RequestHeader;
import org. springframework. web. bind. annotation. RequestMapping;
import org. springframework. web. bind. annotation. RestController;

@RestController
@RequestMapping ("/auth")
@RequiredArgsConstructor
@CrossOrigin (origins = "*")
public class AuthController
{
    private final AuthService authService;
    private final JwtTokenProvider jwtTokenProvider;

    @PostMapping ("/login")
    public ResponseEntity <LoginResponse> login (@RequestBody LoginRequest request)
    {
        return ResponseEntity. ok
            (authService. authenticate (request));
    }

    @PostMapping ("/register")
    public ResponseEntity <Void>
        register (@RequestBody RegisterRequest request)
    {
        authService. register (request);
        return ResponseEntity. noContent (). build ();
    }

    @PutMapping ("/change-role/{userLogin}")
    public ResponseEntity <Void> changeUserRole
    (
        @RequestHeader ("Authorization") String authHeader,
        @PathVariable String userLogin
    )
    {
        String token = authHeader. substring (7);

        String adminLogin = jwtTokenProvider.
            getLoginFromToken (token);

        authService. changeUserRole (adminLogin, userLogin);
        return ResponseEntity. noContent (). build ();
    }
}
