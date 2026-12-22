package com.parkinglot.parkinglot.rest;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

import java.util.Map;

@ApplicationPath("/resources")
public class ParkingLotApplication extends Application {
    @Override
    public Map<String, Object> getProperties() {
        // makes Jersey enforce @RolesAllowed on the REST controllers
        return Map.of("jersey.config.server.provider.classnames",
                "org.glassfish.jersey.server.filter.RolesAllowedDynamicFeature");
    }
}
