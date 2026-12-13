package com.findit.dto;
import jakarta.validation.constraints.*;
public class MessageDTO {
    @NotBlank(message="Message cannot be empty") @Size(max=3000)
    private String message;
    public String getMessage(){return message;} public void setMessage(String v){message=v;}
}
