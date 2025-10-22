package com.bienestar.backend.bienestar.util;

public record AuthInfo(Long userId, String role) {
  public boolean isCliente() { return "CLIENTE".equalsIgnoreCase(role); }
  public boolean isRecep()   { return "RECEPCIONISTA".equalsIgnoreCase(role); }
  public boolean isAdmin()   { return "ADMIN".equalsIgnoreCase(role); }
}
