package com. data. auth. dto. response;

import com. data. auth. dto. AbstractProfileRatesDto;

import lombok. NoArgsConstructor;
import lombok. EqualsAndHashCode;
import lombok. ToString;
import lombok. Data;

@Data
@EqualsAndHashCode (callSuper = true)
@ToString (callSuper = true)
@NoArgsConstructor
public class ProfileRatesResponse
    extends AbstractProfileRatesDto <String>
{
    public ProfileRatesResponse (ProfileRatesResponse rhs)
    {
        super (rhs);
    }
}
