package com.footballclub.dto;

import com.footballclub.entity.PlayerPosition;
import jakarta.validation.constraints.*;

/**
 * Public registration form filled in by visitors.
 */
public class RegistrationForm {

    @NotBlank(message = "Full name is required")
    @Size(min = 2, max = 100, message = "Full name must have 2 to 100 characters")
    private String fullName;

    @NotNull(message = "Age is required")
    @Min(value = 15, message = "You must be at least 15 years old")
    @Max(value = 45, message = "Age must be at most 45")
    private Integer age;

    @NotNull(message = "Choose a position")
    private PlayerPosition position;

    @NotBlank(message = "Email is required")
    @Email(message = "Enter a valid email address")
    @Size(max = 120)
    private String email;

    @NotBlank(message = "Phone is required")
    @Pattern(regexp = "^\\+?[0-9 ()-]{7,20}$", message = "Enter a valid phone number, e.g. +996 555 123 456")
    private String phone;

    @Size(max = 1000, message = "Message must be at most 1000 characters")
    private String message;

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public PlayerPosition getPosition() {
        return position;
    }

    public void setPosition(PlayerPosition position) {
        this.position = position;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
