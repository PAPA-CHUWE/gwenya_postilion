package com.nmbz.gwenyaplus.requests;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SubUserRequest {
    private String subUserPhone;
    private String subUserEmail;
    private String subUserIdNumber;
    private String firstName;
    private String surname;
    private String role;

    @Getter
    @Setter
    public static class SalesProductRequest {
        private String productId;
        private Integer productQuantity;
    }
}
