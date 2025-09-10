package com.nmbz.gwenyaplus.requests;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
public class SubUserLoginRequest {
    private String subUserPhone;
    private String password;
    @Override
    public String toString() {
        return "SubUserLoginRequest{" +
                "username='" + subUserPhone + '\'' +
                ", password='" + password + '\'' +
                '}';
    }
}
