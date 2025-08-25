package org.example.vk.controller.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UserGroupResponse {
    @JsonProperty("last_name")
    String lastName;
    @JsonProperty("first_name")
    String firstName;
    @JsonProperty("middle_name")
    String middleName;
    @JsonProperty("member")
    Boolean member;
}
