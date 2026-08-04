package com. data. auth. service. common;

import java. util. Objects;

public class Matrix
{
    private Double [] [] matrix;

    public Matrix (Double [] [] m)
    {
        matrix = m;
    }

    public Double [] [] data ()
    {
        return matrix;
    }

    public Double item (Integer i, Integer j)
    {
        if (height () < i || width () < j)
            throw new IndexOutOfBoundsException ("index does not exist");

        return matrix [i] [j];
    }

    public void set (Integer i, Integer j, Double d)
    {
        if (height () < i || width () < j)
            throw new IndexOutOfBoundsException ("index does not exist");

        matrix [i] [j] = d;
    }

    public Integer height ()
    {
        return matrix. length;
    }

    public Integer width ()
    {
        if (height () == 0)
            return 0;

        return matrix [0]. length;
    }

    public Double [] row (Integer i)
    {
        if (height () < i)
            throw new IndexOutOfBoundsException ("index does not exist");

        Double [] row = new Double [width ()];

        for (Integer j = 0; j < width (); j++)
            row [j] = matrix [i] [j];

        return row;
    }

    public Double [] column (Integer j)
    {
        if (width () < j)
            throw new IndexOutOfBoundsException ("index does not exist");

        Double [] column = new Double [height ()];

        for (Integer i = 0; i < height (); i++)
            column [i] = matrix [i] [j];

        return column;
    }

    public Matrix normalize ()
    {
        Double [] sums = new Double [width ()];

        for (Integer j = 0; j < width (); j++)
        {
            sums [j] = (double) 0;

            for (Integer i = 0; i < height (); i++)
                sums [j] += matrix [i] [j];

            if (sums [j] == 0)
                throw new ArithmeticException ("column size iz zero");
        }

        for (Integer j = 0; j < width (); j++)
        {
            for (Integer i = 0; i < height (); i++)
                matrix [i] [j] =  matrix [i] [j] / sums [j];
        }

        return this;
    }

    public Matrix transpose ()
    {
        Double [] [] newMatrix = new Double [width ()] [height ()];

        if (width () == 0)
        {
            matrix = newMatrix;
            return this;
        }

        for (Integer i = 0; i < height (); i++)
        {
            for (Integer j = 0; j < width (); j++)
                newMatrix [j] [i] = matrix [i] [j];
        }

        matrix = newMatrix;
        return this;
    }

    public Double [] weights ()
    {
        normalize ();

        Double [] weights = new Double [height ()];

        for (Integer i = 0; i < height (); i++)
        {
            weights [i] = (double) 0;
            for (Integer j = 0; j < width (); j++)
                weights [i] += matrix [i] [j] / width ();
        }

        return weights;
    }

    public Matrix multipliedBy (Matrix rightMatrix)
    {
        if (! Objects. equals (width (), rightMatrix. height ()))
            throw new IllegalArgumentException ("wrong sizes for matrix multiplication");

        Double [] [] resMatrix = new Double [height ()] [width ()];

        for (Integer i = 0; i < height (); i++)
        {
            for (Integer j = 0; j < width (); j++)
            {
                Double multiVec = 0.0;
                for (Integer k = 0; k < width (); k++)
                {
                    if (!Double. isNaN (item (i, k) * rightMatrix. item (k, j)))
                        multiVec += item (i, k) * rightMatrix. item (k, j);
                }

                resMatrix [i] [j] = multiVec;
            }
        }

        return new Matrix (resMatrix);
    }
}
