package com.company.riskengine.api.config;

import jakarta.validation.Validator;
import org.springframework.beans.factory.config.AutowireCapableBeanFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;
import org.springframework.validation.beanvalidation.SpringConstraintValidatorFactory;

@Configuration
public class ValidationConfig {

  @Bean
  public Validator validator(AutowireCapableBeanFactory beanFactory) {
    LocalValidatorFactoryBean factoryBean = new LocalValidatorFactoryBean();
    factoryBean.setConstraintValidatorFactory(new SpringConstraintValidatorFactory(beanFactory));
    return factoryBean;
  }
}
