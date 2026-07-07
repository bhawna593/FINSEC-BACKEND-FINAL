package com.ds.app.dto;

import jakarta.validation.constraints.NotBlank;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * DTO for accepting invitation and creating company admin account
 */
public class AcceptInvitationRequestDTO {

    @NotBlank(message = "Invitation token is required")
    @JsonProperty("invitationToken")
    private String invitationToken;

    @NotBlank(message = "Username is required")
    private String username;

    @NotBlank(message = "Password is required")
    private String password;

    public AcceptInvitationRequestDTO() {
    }

    public AcceptInvitationRequestDTO(String invitationToken, String username, String password) {
        this.invitationToken = invitationToken;
        this.username = username;
        this.password = password;
    }

    public String getInvitationToken() {
        return invitationToken;
    }

    public void setInvitationToken(String invitationToken) {
        this.invitationToken = invitationToken;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
