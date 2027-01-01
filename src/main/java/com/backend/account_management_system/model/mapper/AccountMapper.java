package com.backend.account_management_system.model.mapper;

import org.mapstruct.Mapper;

import com.backend.account_management_system.dao.entity.Account;
import com.backend.account_management_system.model.dto.account.AccountResponse;

@Mapper(componentModel = "spring")
public interface AccountMapper {

    AccountResponse toDto(Account account);
}
