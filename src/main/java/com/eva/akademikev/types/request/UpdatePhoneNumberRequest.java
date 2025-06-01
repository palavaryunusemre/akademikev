package com.eva.akademikev.types.request;

import com.eva.akademikev.utilities.validation.abstracts.TurkishPhoneNumber;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class UpdatePhoneNumberRequest {
    @TurkishPhoneNumber
    private String phoneNumber;
}
