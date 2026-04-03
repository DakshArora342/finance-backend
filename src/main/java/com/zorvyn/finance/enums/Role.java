package com.zorvyn.finance.enums;

/**
 * User roles defining access levels in the system
 */
public enum Role {
    VIEWER("Can only view dashboard data"),
    ANALYST("Can view records and access insights"),
    ADMIN("Full management access including user and record management");
    
    private final String description;
    
    Role(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
}
