package com.nmbz.gwenyaplus.requests;


import lombok.Getter;
import lombok.Setter;

import jakarta.validation.constraints.*;

@Getter
@Setter
public class MerchantSignIn {
    @NotNull
    @Size(min = 10, max = 15, message = "Mobile number must be between 10 and 15 characters")
    @Pattern(regexp = "\\+2637[78]\\d{8}", message = "Invalid mobile number format. It should start with +26377 or +26378.")
    private String mobileNumber;
    @NotNull
    @Size(min = 8, max = 15, message = "Password length must be between 8 and 15 characters")
    @Pattern(
            regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,15}$",
            message = "Invalid password format"
    )
    private String password;
}
