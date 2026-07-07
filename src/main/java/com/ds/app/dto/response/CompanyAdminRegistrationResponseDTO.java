package com.ds.app.dto.response;

/**
 * DTO for company admin registration response
 * Returned after user successfully accepts invitation and creates account
 */
public class CompanyAdminRegistrationResponseDTO {

    private boolean success;
    private Long adminId;
    private String adminEmail;
    private String username;
    private Long companyId;
    private String companyName;
    private String jwtToken;
    private String message;

    public CompanyAdminRegistrationResponseDTO() {
    }

    public CompanyAdminRegistrationResponseDTO(boolean success, Long adminId, String adminEmail,
                                              String username, Long companyId, String companyName,
                                              String jwtToken, String message) {
        this.success = success;
        this.adminId = adminId;
        this.adminEmail = adminEmail;
        this.username = username;
        this.companyId = companyId;
        this.companyName = companyName;
        this.jwtToken = jwtToken;
        this.message = message;
    }

    // Getters and Setters
    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public Long getAdminId() {
        return adminId;
    }

    public void setAdminId(Long adminId) {
        this.adminId = adminId;
    }

    public String getAdminEmail() {
        return adminEmail;
    }

    public void setAdminEmail(String adminEmail) {
        this.adminEmail = adminEmail;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public Long getCompanyId() {
        return companyId;
    }

    public void setCompanyId(Long companyId) {
        this.companyId = companyId;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getJwtToken() {
        return jwtToken;
    }

    public void setJwtToken(String jwtToken) {
        this.jwtToken = jwtToken;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    @Override
    public String toString() {
        return "CompanyAdminRegistrationResponseDTO{" +
                "success=" + success +
                ", adminId=" + adminId +
                ", adminEmail='" + adminEmail + '\'' +
                ", username='" + username + '\'' +
                ", companyId=" + companyId +
                ", companyName='" + companyName + '\'' +
                ", message='" + message + '\'' +
                '}';
    }
}
