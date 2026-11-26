
package com.expensetracker.expensetracker.dto;

public class LoginResponseDTO {

    private String accessToken;
    private String tokenType;

    public LoginResponseDTO(String accessToken, String tokenType) {
        this.accessToken = accessToken;
        this.tokenType = tokenType;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public String getTokenType() {
        return tokenType;
    }
}
