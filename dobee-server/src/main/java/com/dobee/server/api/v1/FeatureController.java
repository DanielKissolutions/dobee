package com.dobee.server.api.v1;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/features")
public class FeatureController {

    // Example deprecated endpoint; kept for N and N-1 compatibility
    @GetMapping("/legacy")
    public ResponseEntity<String> legacyFeature() {
        HttpHeaders headers = new HttpHeaders();
        headers.add("Deprecation", "true");
        headers.add("Sunset", OffsetDateTime.now(ZoneOffset.UTC).plusMonths(3).toString());
        headers.add("Link", "</api/v1/features/new>; rel=successor-version");
        return ResponseEntity.ok().headers(headers).body("legacy");
    }

    @GetMapping("/new")
    public ResponseEntity<String> newFeature() {
        return ResponseEntity.ok("new");
    }
}


