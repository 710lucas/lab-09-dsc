package br.ufpb.dcx.dsc.repositorios.dto;

public class LoginResponseDTO {
    private String token;
    private String type = "Bearer";
    private String username;
    private boolean admin;

    public LoginResponseDTO(String token, String username, boolean admin) {
        this.token = token;
        this.username = username;
        this.admin = admin;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public boolean isAdmin() {
        return admin;
    }

    public void setAdmin(boolean admin) {
        this.admin = admin;
    }
}
