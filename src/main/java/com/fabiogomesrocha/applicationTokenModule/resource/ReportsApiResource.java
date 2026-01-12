package com.fabiogomesrocha.applicationTokenModule.resource;

import com.fabiogomesrocha.applicationTokenModule.security.RequiresScope;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;

@Path("/api/reports")
public class ReportsApiResource {

    @GET
    @RequiresScope("read:reports")
    public String list() {
        return "reports ok";
    }
}
