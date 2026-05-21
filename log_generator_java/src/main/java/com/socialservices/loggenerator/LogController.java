package com.socialservices.loggenerator;

import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

@RestController
public class LogController {

    @GetMapping(value = "/logs", produces = MediaType.APPLICATION_JSON_VALUE)
    public void getLogs(HttpServletResponse response) throws IOException {
        ClassPathResource resource = new ClassPathResource("social_services_2025.json");
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);

        try (InputStream in = resource.getInputStream();
             OutputStream out = response.getOutputStream()) {
            in.transferTo(out);
        }
    }
}