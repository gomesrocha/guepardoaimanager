package com.fabiogomesrocha.applicationTokenModule.security;


import jakarta.interceptor.AroundInvoke;
import jakarta.interceptor.Interceptor;
import jakarta.interceptor.InvocationContext;
import jakarta.ws.rs.ForbiddenException;

@Interceptor
@RequiresScope("")
public class ScopeInterceptor {

    @AroundInvoke
    public Object check(InvocationContext ctx) throws Exception {
        RequiresScope ann = ctx.getMethod().getAnnotation(RequiresScope.class);
        if (ann == null) ann = ctx.getTarget().getClass().getAnnotation(RequiresScope.class);
        if (ann == null) return ctx.proceed();

        var principal = ServiceAuthContext.get();
        if (principal == null) throw new ForbiddenException("Service token required");

        String needed = ann.value();
        if (!principal.scopes().contains(needed)) {
            throw new ForbiddenException("Missing scope: " + needed);
        }

        return ctx.proceed();
    }
}
