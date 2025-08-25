package org.example.vk.controller.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class UserGroupRequest {
    @NotNull
    @Schema(description = "Идентификатор пользователя в VK")
    @JsonProperty("user_id")
    Long userId;
    @NotNull
    @Schema(description = "Идентификатор группы в VK")
    @JsonProperty("group_id")
    Long groupId;
}
