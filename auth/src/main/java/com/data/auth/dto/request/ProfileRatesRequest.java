package com. data. auth. dto. request;

import com. data. auth. dto. AbstractProfileRatesDto;

import lombok. NoArgsConstructor;
import lombok. EqualsAndHashCode;
import lombok. ToString;
import lombok. Data;

@Data
@EqualsAndHashCode (callSuper = true)
@ToString (callSuper = true)
@NoArgsConstructor
public class ProfileRatesRequest
    extends AbstractProfileRatesDto <Long>
{
    public ProfileRatesRequest (ProfileRatesRequest rhs)
    {
        super (rhs);
    }
}
