package com.lms.lms.domain;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("COACH")
public class Coach extends User{
}
