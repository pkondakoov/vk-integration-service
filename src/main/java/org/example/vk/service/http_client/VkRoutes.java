package org.example.vk.service.http_client;

import lombok.RequiredArgsConstructor;
import org.apache.camel.builder.RouteBuilder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class VkRoutes extends RouteBuilder {

    private final VkProperties properties;

    @Override
    public void configure() throws Exception {
        // users.get
        from("direct:vkUsersGet")
                .routeId("vkUsersGetRoute")
                .setHeader("CamelHttpMethod", constant("GET"))
                .toD(properties.getBaseUri() + "/method/users.get?v=" + properties.getApiVersion());

        // groups.isMember
        from("direct:vkGroupsIsMember")
                .routeId("vkGroupsIsMemberRoute")
                .setHeader("CamelHttpMethod", constant("GET"))
                .toD(properties.getBaseUri() + "/method/groups.isMember?v=" + properties.getApiVersion());
    }
}
