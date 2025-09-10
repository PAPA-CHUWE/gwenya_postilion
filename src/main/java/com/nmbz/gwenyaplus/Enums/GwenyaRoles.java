package com.nmbz.gwenyaplus.Enums;public enum GwenyaRoles {
    Manager,
    Cashier,
    SuperAdmin {
        @Override
        public RoleType getRoleType() {
            return RoleType.ROLE_ADMIN;
        }
    };

    public RoleType getRoleType() {
        return RoleType.ROLE_USER;
    }
}
