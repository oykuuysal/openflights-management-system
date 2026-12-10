package com.flightsystem.model;

import java.util.List;

public class PathResponse {

    private List<String> path;

    private Integer stops;

    public List<String> getPath() {
        return path;
    }

    public void setPath(List<String> path) {
        this.path = path;
    }

    public Integer getStops() {
        return stops;
    }

    public void setStops(Integer stops) {
        this.stops = stops;
    }
}