package com.nmbz.gwenyaplus.Enums;

import lombok.Getter;

@Getter
public enum RoleType {
    ROLE_USER("READ"),
    ROLE_ADMIN("CREATE", "READ", "DELETE", "UPDATE");

    private final String[] permissions;

    RoleType(String... permissions) {
        this.permissions = permissions;
    }

}
