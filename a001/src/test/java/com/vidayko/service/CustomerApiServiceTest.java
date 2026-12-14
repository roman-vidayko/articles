/*
 * Copyright (c) 2025 Roman Vidayko
 * www.linkedin.com/in/roman-vidayko
 */

package com.vidayko.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.verify;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vidayko.junk.nomapper.CustomerApiServiceNoMapper;
import com.vidayko.junk.withmapper.CustomerApiServiceWithMapper;
import com.vidayko.model.Agreement;
import com.vidayko.model.User;
import com.vidayko.model.UserService;
import com.vidayko.model.external.customerapi.Customer;
import com.vidayko.model.external.customerapi.CustomerService;
import com.vidayko.repository.PeopleRepository;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import lombok.Data;
import org.apache.commons.io.IOUtils;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest
class CustomerApiServiceTest {

  private static final ObjectMapper mapper = new ObjectMapper();

  @Autowired
  private CustomerApiService fixture;

  @Autowired
  private ApplicationContext applicationContext;

  @MockitoBean
  private PeopleRepository peopleRepository;

  @MockitoBean
  private CustomerApiAdapter customerApiAdapter;

  @Test
  void retrieveServices_mapsOutboundCustomerAndInboundServices() throws IOException {
    final RetrieveServicesTestCase[] testcases = mapper.reader().readValue(
        stringOf(
            "testcases/com/vidayko/service/CustomerApiServiceTest/RetrieveServicesTestCases.json"),
        RetrieveServicesTestCase[].class);

    for (RetrieveServicesTestCase testCase : testcases) {
      doReturn(testCase.customerServices).when(customerApiAdapter).getCustomerServices(any());

      List<UserService> actual = fixture.retrieveServices(testCase.agreement);
      assertEquals(testCase.expected, actual);

      ArgumentCaptor<Customer> customerCaptor = ArgumentCaptor.forClass(Customer.class);
      verify(customerApiAdapter).getCustomerServices(customerCaptor.capture());

      Customer captured = customerCaptor.getValue();
      assertNotNull(captured);
      User user = testCase.agreement.getUser();
      assertEquals(user.getUserName(), captured.getUserName());
      assertEquals(user.getFirstName(), captured.getFirstName());
      assertEquals(user.getLastName(), captured.getLastName());
      assertEquals(user.getDob(), captured.getDob());
      assertNotNull(captured.getAgreement());
      assertEquals(user.getUserId(), captured.getAgreement().getUserId());
      assertEquals(
          testCase.agreement.getAgreementId(),
          captured.getAgreement().getAgreementNumber());
      assertEquals(
          testCase.agreement.getAgreementDate(),
          captured.getAgreement().getAgreementDate());
    }
  }

  @Test
  void getServices_aggregatesServicesAcrossAgreements() {
    User user = new User("u1", "jdoe", "j@example.com", "pw", "Jane", "Doe", new Date(0));
    Agreement a1 = new Agreement(user, "a1", new Date(1000));
    Agreement a2 = new Agreement(user, "a2", new Date(2000));

    doReturn(List.of(a1, a2)).when(peopleRepository).agreements("u1");
    doReturn(List.of(new CustomerService(10, "Svc1", "Desc1", null)))
        .doReturn(List.of(new CustomerService(20, "Svc2", "Desc2", null)))
        .when(customerApiAdapter)
        .getCustomerServices(any());

    List<UserService> result = fixture.getServices("u1");
    assertEquals(
        List.of(
            new UserService(10, "Svc1", "Desc1"),
            new UserService(20, "Svc2", "Desc2")),
        result);
  }

  @Test
  void handlesNullAndEmptyCollectionsSafely() {
    doReturn(null).when(peopleRepository).agreements("u-null");
    assertTrue(fixture.getServices("u-null").isEmpty());

    User user = new User("u2", "jdoe", "j@example.com", "pw", "Jane", "Doe", new Date(0));
    Agreement agreement = new Agreement(user, "a1", new Date(1000));
    doReturn(null).when(customerApiAdapter).getCustomerServices(any());
    assertTrue(fixture.retrieveServices(agreement).isEmpty());
  }

  @Test
  void rejectsNullInputs() {
    assertThrows(IllegalArgumentException.class, () -> fixture.getServices(null));
    assertThrows(IllegalArgumentException.class, () -> fixture.retrieveServices(null));
  }

  @Test
  void junkExamplesAreNotRegisteredAsSpringBeans() {
    assertTrue(applicationContext.getBeansOfType(CustomerApiServiceWithMapper.class).isEmpty());
    assertTrue(applicationContext.getBeansOfType(CustomerApiServiceNoMapper.class).isEmpty());
  }

  @Data
  static class RetrieveServicesTestCase {

    List<CustomerService> customerServices;
    Agreement agreement;
    List<UserService> expected;
  }

  public String stringOf(String path) throws IOException {
    return IOUtils.toString(
        Objects.requireNonNull(this.getClass().getClassLoader().getResourceAsStream(path)),
        StandardCharsets.UTF_8);
  }
}