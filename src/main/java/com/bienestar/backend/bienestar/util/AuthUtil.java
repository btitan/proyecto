package com.bienestar.backend.bienestar.util;

import jakarta.servlet.http.HttpServletRequest;

public class AuthUtil {
  public static AuthInfo from(HttpServletRequest req) {
    if (req == null) return null;
    String role = req.getHeader("X-Role");
    String idStr = req.getHeader("X-UserId");
    if (role == null || idStr == null) return null;
    try {
      Long id = Long.valueOf(idStr);
      return new AuthInfo(id, role);
    } catch (NumberFormatException e) {
      return null;
    }
  }
}
