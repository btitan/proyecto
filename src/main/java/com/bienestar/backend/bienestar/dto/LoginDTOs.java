package com.bienestar.backend.bienestar.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class LoginDTOs {

  public static class LoginReq {
    @NotBlank @Email
    private String email;
    @NotBlank
    private String password;

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
  }

  public static class LoginRes {
    private boolean ok;
    private Long id;
    private String nombre;
    private String email;
    private String token;
    private String rol;

    public LoginRes(boolean ok, Long id, String nombre, String email, String token, String rol) {
      this.ok = ok; this.id = id; this.nombre = nombre; this.email = email; this.token = token; this.rol = rol;
    }

    public boolean isOk() { return ok; }
    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public String getEmail() { return email; }
    public String getToken() { return token; }
    public String getRol() { return rol; }
  }
}
