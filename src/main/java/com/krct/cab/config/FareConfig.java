package com.krct.cab.config;
import org.springframework.stereotype.Component;
import java.util.Map;

@Component
public class FareConfig {
    public final Map<String, Integer> fares = Map.of(
        "Central Bus Stand", 100,
        "Chathiram Bus Stand", 150,
        "Srirangam", 200,
        "TVS Tollgate", 150
    );
}
