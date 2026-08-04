package com. data. auth. controller. advice. exception;

public class BadParameterException
    extends RuntimeException
{
    public BadParameterException (String msg)
    {
        super (msg);
    }
}
