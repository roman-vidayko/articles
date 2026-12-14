/*
 * Copyright (c) 2025 Roman Vidayko
 * www.linkedin.com/in/roman-vidayko
 */

package com.vidayko.mapper.external.customerapi;

import com.vidayko.context.external.customerapi.CustomerAgreementContext;
import com.vidayko.context.external.customerapi.CustomerAgreementContextPojo;
import com.vidayko.context.external.customerapi.CustomerContext;
import com.vidayko.mapper.Mapper;
import com.vidayko.model.Agreement;
import com.vidayko.model.User;
import com.vidayko.model.external.customerapi.Customer;
import com.vidayko.model.external.customerapi.CustomerAgreement;
import java.util.Objects;
import org.springframework.stereotype.Service;

@Service
public class CustomerMapper implements Mapper<CustomerContext, Customer> {

  private final Mapper<CustomerAgreementContext, CustomerAgreement> customerAgreementMapper;

  public CustomerMapper(
      Mapper<CustomerAgreementContext, CustomerAgreement> customerAgreementMapper) {
    this.customerAgreementMapper = Objects.requireNonNull(
        customerAgreementMapper, "customerAgreementMapper must not be null");
  }

  @Override
  public Customer map(CustomerContext source) {
    if (source == null || source.getAgreement() == null || source.getAgreement().getUser() == null) {
      throw new IllegalArgumentException("CustomerContext, agreement, and user must not be null");
    }

    final Agreement agreement = source.getAgreement();
    final User user = agreement.getUser();
    return new Customer(
        user.getUserName(),
        user.getFirstName(),
        user.getLastName(),
        user.getDob(),
        customerAgreementMapper.map(new CustomerAgreementContextPojo(agreement)));
  }
}
