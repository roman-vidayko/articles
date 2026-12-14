/*
 * Copyright (c) 2025 Roman Vidayko
 * www.linkedin.com/in/roman-vidayko
 */

package com.vidayko.service;

import com.vidayko.context.UserServiceContextPojo;
import com.vidayko.context.external.customerapi.CustomerContextPojo;
import com.vidayko.mapper.MapperLocator;
import com.vidayko.model.Agreement;
import com.vidayko.model.UserService;
import com.vidayko.model.external.customerapi.Customer;
import com.vidayko.model.external.customerapi.CustomerService;
import com.vidayko.repository.PeopleRepository;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Service;

@Service
public class CustomerApiService {

  private final MapperLocator mapperLocator;
  private final PeopleRepository peopleRepository;
  private final CustomerApiAdapter customerApiAdapter;

  public CustomerApiService(
      MapperLocator mapperLocator,
      PeopleRepository peopleRepository,
      CustomerApiAdapter customerApiAdapter) {
    this.mapperLocator = Objects.requireNonNull(mapperLocator, "mapperLocator must not be null");
    this.peopleRepository = Objects.requireNonNull(
        peopleRepository, "peopleRepository must not be null");
    this.customerApiAdapter = Objects.requireNonNull(
        customerApiAdapter, "customerApiAdapter must not be null");
  }

  public List<UserService> getServices(String userId) {
    if (userId == null) {
      throw new IllegalArgumentException("userId must not be null");
    }
    final List<Agreement> agreements = peopleRepository.agreements(userId);
    if (agreements == null || agreements.isEmpty()) {
      return List.of();
    }
    return agreements.stream()
        .filter(Objects::nonNull)
        .map(this::retrieveServices)
        .flatMap(Collection::stream)
        .toList();
  }

  List<UserService> retrieveServices(Agreement agreement) {
    if (agreement == null) {
      throw new IllegalArgumentException("agreement must not be null");
    }

    // Mapping to remote API datatype
    final Customer customer = mapperLocator.map(
        new CustomerContextPojo(agreement), Customer.class);

    // Calling remote API
    final List<CustomerService> customerServices = customerApiAdapter.getCustomerServices(customer);
    if (customerServices == null || customerServices.isEmpty()) {
      return List.of();
    }

    // Mapping to local datatype from remote API datatype
    return customerServices.stream()
        .filter(Objects::nonNull)
        .map(service -> mapperLocator.map(new UserServiceContextPojo(service), UserService.class))
        .toList();
  }
}
