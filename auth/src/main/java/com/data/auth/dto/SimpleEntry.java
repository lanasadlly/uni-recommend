package com. data. auth. dto;

import lombok.Data;

@Data
public class SimpleEntry
    <K, V>
{
    private K key;
    private V value;
    
    public SimpleEntry (K k, V v)
    {
        key = k;
        value = v;
    }
}
