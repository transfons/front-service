package com.vibank.frontservice.security;

import java.util.Set;

public record AuthPrincipal(
        Long userId,
        String username,
        Set<String> roles,
        Long sessionId
) {}