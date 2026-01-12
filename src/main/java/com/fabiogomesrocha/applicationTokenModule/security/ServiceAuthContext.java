package com.fabiogomesrocha.applicationTokenModule.security;


import java.util.Set;

public class ServiceAuthContext {
    private static final ThreadLocal<ServicePrincipal> TL = new ThreadLocal<>();

    public static void set(ServicePrincipal p) { TL.set(p); }
    public static ServicePrincipal get() { return TL.get(); }
    public static void clear() { TL.remove(); }

    public record ServicePrincipal(Long tenantId, Long clientId, Set<String> scopes) {}
}