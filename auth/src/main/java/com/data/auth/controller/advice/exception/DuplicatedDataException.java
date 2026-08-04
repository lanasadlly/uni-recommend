package com. data. auth. controller. advice. exception;

public class DuplicatedDataException
    extends RuntimeException
{
    public DuplicatedDataException (String msg)
    {
        super (msg);
    }
}
