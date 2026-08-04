package com. data. auth. controller. advice;

import com. data. auth. controller. advice. exception. AlreadyExistsException;
import com. data. auth. controller. advice. exception. BadCrException;
import com. data. auth. controller. advice. exception. BadParameterException;
import com. data. auth. controller. advice. exception. NotFoundException;

import org. springframework. dao. DataAccessException;

import org. springframework. http. HttpStatus;
import org. springframework. http. ResponseEntity;
import org. springframework. http. converter. HttpMessageNotReadableException;

import org. springframework. security. access. AccessDeniedException;
import org. springframework. security. authentication. BadCredentialsException;

import org. springframework. web. bind. annotation. ExceptionHandler;
import org. springframework. web. bind. annotation. RestControllerAdvice;

@RestControllerAdvice
public class ExceptionAdvice
{
    @ExceptionHandler (Exception. class)
    public ResponseEntity <String> handleException (Exception e)
    {
        return ResponseEntity.
            status (HttpStatus. INTERNAL_SERVER_ERROR).
            body ("internal server error");
    }
    
    @ExceptionHandler (NotFoundException. class)
    public ResponseEntity <String> handleNotFoundException (NotFoundException e)
    {
        return ResponseEntity.
            status (HttpStatus. NOT_FOUND).
            body ("resource not found");
    }
    
    @ExceptionHandler (HttpMessageNotReadableException. class)
    public ResponseEntity <String> handleHttpMessageNotReadableException
        (HttpMessageNotReadableException e)
    {
        return ResponseEntity.
            status (HttpStatus. BAD_REQUEST).
            body ("inappropriate request body");
    }
        
    @ExceptionHandler (DataAccessException. class)
    public ResponseEntity <String> handleDataAccessException
        (DataAccessException e)
    {
        return ResponseEntity.
            status (HttpStatus. INTERNAL_SERVER_ERROR).
            body ("could not access data");
    }
       
    @ExceptionHandler (BadParameterException. class)
    public ResponseEntity <String> handleBadParameterException
        (BadParameterException e)
    {
        return ResponseEntity.
            status (HttpStatus. UNPROCESSABLE_ENTITY).
            body ("inappropriate request parameter");
    }
        
    @ExceptionHandler (AlreadyExistsException. class)
    public ResponseEntity <String> handleAlreadyExistsException
        (AlreadyExistsException e)
    {
        return ResponseEntity.
            status (HttpStatus. CONFLICT).
            body ("requested to create already exists");
    }

    @ExceptionHandler (BadCredentialsException. class)
    public ResponseEntity <String> handleBadCredentialsException
        (BadCredentialsException e)
    {
        return ResponseEntity.
            status (HttpStatus. UNPROCESSABLE_ENTITY).
            body ("bad credentials");
    }
        
    @ExceptionHandler (AccessDeniedException. class)
    public ResponseEntity <String> handleAccessDeniedException
        (AccessDeniedException e)
    {
        return ResponseEntity.
            status (HttpStatus. FORBIDDEN).
            body ("access denied");
    }
        
    @ExceptionHandler (BadCrException. class)
    public ResponseEntity <String> handleBadCrException
        (AccessDeniedException e)
    {
        return ResponseEntity.
            status (HttpStatus. UNPROCESSABLE_ENTITY).
            body ("bad CR coefficient");
    }
}