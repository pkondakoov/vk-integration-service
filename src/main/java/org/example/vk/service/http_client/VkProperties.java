package org.example.vk.service.http_client;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.context.annotation.Configuration;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Configuration
@RefreshScope
public class VkProperties {
    @Value("${app.vk.base-uri:https://api.vk.com}")
    private String baseUri;
    @Value("${app.vk.version:5.154}")
    private String apiVersion;
}
