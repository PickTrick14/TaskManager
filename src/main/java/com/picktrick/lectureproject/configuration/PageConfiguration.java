package com.picktrick.lectureproject.configuration;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.pagination")
public record PageConfiguration(
        int defaultNum,
        int defaultSize
) {
}
