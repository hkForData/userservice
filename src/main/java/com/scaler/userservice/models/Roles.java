package com.scaler.userservice.models;

import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;
import tools.jackson.databind.annotation.JsonDeserialize;

@Entity
@Getter
@Setter
@JsonDeserialize(as = Roles.class)
public class Roles extends BaseModel{
    String name;
}
