/*
 * Copyright (c) 2025 Roman Vidayko
 * www.linkedin.com/in/roman-vidayko
 */

package com.vidayko.mapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.vidayko.context.UserServiceContextPojo;
import com.vidayko.context.external.customerapi.CustomerAgreementContextPojo;
import com.vidayko.context.external.customerapi.CustomerContextPojo;
import com.vidayko.mapper.external.customerapi.CustomerAgreementMapper;
import com.vidayko.mapper.external.customerapi.CustomerMapper;
import com.vidayko.model.Agreement;
import com.vidayko.model.User;
import com.vidayko.model.UserService;
import com.vidayko.model.external.customerapi.Customer;
import com.vidayko.model.external.customerapi.CustomerAgreement;
import com.vidayko.model.external.customerapi.CustomerService;
import java.util.Date;
import org.junit.jupiter.api.Test;

class MappersTest {

  private final CustomerAgreementMapper agreementMapper = new CustomerAgreementMapper();
  private final CustomerMapper customerMapper = new CustomerMapper(agreementMapper);
  private final UserServiceMapper userServiceMapper = new UserServiceMapper();

  @Test
  void mapsCustomerAndAgreementWithoutSpringContext() {
    Date dob = new Date(1000L);
    Date agreementDate = new Date(2000L);
    User user = new User("u1", "jdoe", "j@example.com", "top-secret", "Jane", "Doe", dob);
    Agreement agreement = new Agreement(user, "agr-1", agreementDate);

    Customer customer = customerMapper.map(new CustomerContextPojo(agreement));
    assertEquals("jdoe", customer.getUserName());
    assertEquals("Jane", customer.getFirstName());
    assertEquals("Doe", customer.getLastName());
    assertEquals(dob, customer.getDob());

    CustomerAgreement mappedAgreement = customer.getAgreement();
    assertEquals("u1", mappedAgreement.getUserId());
    assertEquals("agr-1", mappedAgreement.getAgreementNumber());
    assertEquals(agreementDate, mappedAgreement.getAgreementDate());

    assertFalse(user.toString().contains("top-secret"));
  }

  @Test
  void mapsUserService() {
    UserService mapped = userServiceMapper.map(
        new UserServiceContextPojo(new CustomerService(42, "Alpha", "Desc", null)));
    assertEquals(new UserService(42, "Alpha", "Desc"), mapped);
  }

  @Test
  void mappersRejectNullInputs() {
    assertThrows(IllegalArgumentException.class, () -> agreementMapper.map(null));
    assertThrows(
        IllegalArgumentException.class,
        () -> agreementMapper.map(new CustomerAgreementContextPojo(null)));
    assertThrows(
        IllegalArgumentException.class,
        () -> agreementMapper.map(new CustomerAgreementContextPojo(new Agreement())));

    assertThrows(IllegalArgumentException.class, () -> customerMapper.map(null));
    assertThrows(
        IllegalArgumentException.class,
        () -> customerMapper.map(new CustomerContextPojo(null)));
    assertThrows(
        IllegalArgumentException.class,
        () -> customerMapper.map(new CustomerContextPojo(new Agreement())));

    assertThrows(IllegalArgumentException.class, () -> userServiceMapper.map(null));
    assertThrows(
        IllegalArgumentException.class,
        () -> userServiceMapper.map(new UserServiceContextPojo(null)));
  }
}
