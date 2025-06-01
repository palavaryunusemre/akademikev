package com.eva.akademikev.types.request;

import com.eva.akademikev.utilities.validation.abstracts.ValidIdentityNumber;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class UpdateIdentityNumberRequest {
    @ValidIdentityNumber(message = "Geçersiz T.C. Kimlik numarası.")
    private Long identityNumber;
}
