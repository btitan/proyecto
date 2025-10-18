package com.bienestar.backend.bienestar.util;

public record AuthInfo(String rol, Long userId) {
  public boolean isCliente() { return "CLIENTE".equalsIgnoreCase(rol); }
  public boolean isRecep() { return "RECEPCIONISTA".equalsIgnoreCase(rol); }
}
