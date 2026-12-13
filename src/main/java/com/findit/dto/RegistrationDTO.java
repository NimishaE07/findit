package com.findit.dto;
import jakarta.validation.constraints.*;
public class RegistrationDTO {
    @NotBlank(message="Full name is required")
    private String fullName;
    @NotBlank(message="Email is required") @Email(message="Enter a valid email")
    private String email;
    @NotBlank(message="Phone number is required") @Pattern(regexp="[0-9]{10,15}", message="Enter a valid phone number")
    private String phone;
    @NotBlank(message="Password is required") @Size(min=8,message="Password must be at least 8 characters")
    private String password;
    @NotBlank(message="Confirm password is required")
    private String confirmPassword;
    public String getFullName(){return fullName;} public void setFullName(String v){fullName=v;}
    public String getEmail(){return email;} public void setEmail(String v){email=v;}
    public String getPhone(){return phone;} public void setPhone(String v){phone=v;}
    public String getPassword(){return password;} public void setPassword(String v){password=v;}
    public String getConfirmPassword(){return confirmPassword;} public void setConfirmPassword(String v){confirmPassword=v;}
}
