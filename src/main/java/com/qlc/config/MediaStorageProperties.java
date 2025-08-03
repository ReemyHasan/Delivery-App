package com.qlc.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "media.storage")
@Data
public class MediaStorageProperties {

    private String type;
    private String localPath;
    private String baseUrl;


}