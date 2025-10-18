package com.bienestar.backend.bienestar.util;

import jakarta.servlet.http.HttpServletRequest;

public class AuthUtil {
  public static AuthInfo from(HttpServletRequest req) {
    String rol = req.getHeader("X-Role");
    String userId = req.getHeader("X-UserId");
    Long uid = null;
    try { uid = (userId == null) ? null : Long.valueOf(userId); } catch (Exception ignored) {}
    return new AuthInfo(rol, uid);
  }
}
