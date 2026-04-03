package com.zorvyn.finance.dto;

import com.zorvyn.finance.enums.Role;
import com.zorvyn.finance.enums.UserStatus;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * DTO for updating user information
 */
@Data
public class UserUpdateRequest {
    
    @Size(min = 2, max = 100, message = "Full name must be between 2 and 100 characters")
    private String fullName;
    
    private Role role;
    
    private UserStatus status;
}
