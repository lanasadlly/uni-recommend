package com. data. auth. controller. advice. exception;

public class AlreadyExistsException
    extends RuntimeException
{
    public AlreadyExistsException (String msg)
    {
        super (msg);
    }
}
