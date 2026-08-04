package com. data. auth. controller. advice. exception;

public class NotFoundException
    extends RuntimeException
{
    public NotFoundException (String msg)
    {
        super (msg);
    }
}
