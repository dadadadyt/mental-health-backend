package org.example.aispingboot.util;

import com.auth0.jwt.interfaces.DecodedJWT;

public final class CurrentUserUtil {

    private CurrentUserUtil() {
    }

    public static String getToken() {
        return JwtTokenUtil.getCurrentToken();
    }

    public static Long getUserId() {
        String token = getToken();
        if (token == null) {
            return null;
        }
        DecodedJWT jwt = JwtTokenUtil.verifyToken(token);
        return jwt.getClaim("userId").asLong();
    }

    public static Integer getRoleType() {
        String token = getToken();
        if (token == null) {
            return null;
        }
        DecodedJWT jwt = JwtTokenUtil.verifyToken(token);
        return jwt.getClaim("roleType").asInt();
    }

    public static boolean isAdmin() {
        Integer roleType = getRoleType();
        return roleType != null && roleType == 2;
    }
}
