package com.company.riskengine.rest;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@ComponentScan("com.company.riskengine")
@EntityScan("com.company.riskengine.persistence.entity")
@EnableJpaRepositories(
    value = "com.company.riskengine.persistence",
    considerNestedRepositories = true)
public class FraudPipelineApplication {

  public static void main(String[] args) {
    SpringApplication.run(FraudPipelineApplication.class, args);
  }
}
