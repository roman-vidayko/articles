/*
 * Copyright (c) 2025 Roman Vidayko
 * www.linkedin.com/in/roman-vidayko
 */

package com.vidayko.mapper.external.customerapi;

import com.vidayko.context.external.customerapi.CustomerAgreementContext;
import com.vidayko.mapper.Mapper;
import com.vidayko.model.Agreement;
import com.vidayko.model.external.customerapi.CustomerAgreement;
import org.springframework.stereotype.Service;

@Service
public class CustomerAgreementMapper implements
    Mapper<CustomerAgreementContext, CustomerAgreement> {

  @Override
  public CustomerAgreement map(CustomerAgreementContext source) {
    if (source == null || source.getAgreement() == null || source.getAgreement().getUser() == null) {
      throw new IllegalArgumentException(
          "CustomerAgreementContext, agreement, and user must not be null");
    }

    final Agreement agreement = source.getAgreement();
    return new CustomerAgreement(
        agreement.getUser().getUserId(),
        agreement.getAgreementId(),
        agreement.getAgreementDate());
  }

}
