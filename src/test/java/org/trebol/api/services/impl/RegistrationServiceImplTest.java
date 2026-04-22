/*
 * Copyright (c) 2020-2024 The Trebol eCommerce Project
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy of this software
 * and associated documentation files (the "Software"), to deal in the Software without restriction,
 * including without limitation the rights to use, copy, modify, merge, publish, distribute, sublicense,
 * and/or sell copies of the Software, and to permit persons to whom the Software is furnished
 * to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all copies or substantial
 * portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED,
 * INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A
 * PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT
 * HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION
 * OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION WITH THE
 * SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */

package org.trebol.api.services.impl;

import com.querydsl.core.types.Predicate;
import jakarta.persistence.EntityExistsException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.trebol.common.exceptions.BadInputException;
import org.trebol.jpa.entities.Customer;
import org.trebol.jpa.entities.Person;
import org.trebol.jpa.entities.User;
import org.trebol.jpa.repositories.CustomersRepository;
import org.trebol.jpa.repositories.PeopleRepository;
import org.trebol.jpa.repositories.UserRolesRepository;
import org.trebol.jpa.repositories.UsersRepository;
import org.trebol.jpa.services.conversion.PeopleConverterService;
import org.trebol.testing.RegistrationTestHelper;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RegistrationServiceImplTest {

    @InjectMocks
    RegistrationServiceImpl instance;

    @Mock
    UsersRepository usersRepository;

    @Mock
    PeopleConverterService peopleConverterService;

    @Mock
    PeopleRepository peopleRepository;

    @Mock
    UserRolesRepository rolesRepository;

    @Mock
    PasswordEncoder passwordEncoder;

    @Mock
    CustomersRepository customersRepository;

    private final RegistrationTestHelper helper = new RegistrationTestHelper();

    @Test
    @DisplayName("register: dados válidos não devem lançar exceção")
    void register_validData_doesNotThrow() throws BadInputException {
        helper.setupUsernameDoesNotExist(usersRepository);
        helper.setupIdNumberDoesNotExist(peopleRepository);
        helper.setupPersonConversion(peopleConverterService);
        helper.setupPersonPersistence(peopleRepository);
        when(rolesRepository.findByName(anyString())).thenReturn(Optional.of(helper.customerRole()));
        when(passwordEncoder.encode(anyString())).thenReturn("encoded-password");

        assertDoesNotThrow(() -> instance.register(helper.validRegistrationPojo()));
    }

    @Test
    @DisplayName("register: dados válidos devem persistir pessoa, usuário e cliente")
    void register_validData_persistsAllThreeEntities() throws BadInputException {
        helper.setupUsernameDoesNotExist(usersRepository);
        helper.setupIdNumberDoesNotExist(peopleRepository);
        helper.setupPersonConversion(peopleConverterService);
        helper.setupPersonPersistence(peopleRepository);
        when(rolesRepository.findByName(anyString())).thenReturn(Optional.of(helper.customerRole()));
        when(passwordEncoder.encode(anyString())).thenReturn("encoded-password");

        instance.register(helper.validRegistrationPojo());

        verify(peopleRepository, times(1)).saveAndFlush(any(Person.class));
        verify(usersRepository, times(1)).saveAndFlush(any(User.class));
        verify(customersRepository, times(1)).saveAndFlush(any(Customer.class));
    }

    @Test
    @DisplayName("register: username já existente deve lançar EntityExistsException")
    void register_duplicateUsername_throwsEntityExistsException() {
        when(usersRepository.exists(any(Predicate.class))).thenReturn(true);

        assertThrows(
            EntityExistsException.class,
            () -> instance.register(helper.validRegistrationPojo())
        );
    }

    @Test
    @DisplayName("register: username já existente não deve persistir nenhuma entidade")
    void register_duplicateUsername_doesNotPersistAnyEntity() {
        when(usersRepository.exists(any(Predicate.class))).thenReturn(true);

        assertThrows(
            EntityExistsException.class,
            () -> instance.register(helper.validRegistrationPojo())
        );

        verify(peopleRepository, never()).saveAndFlush(any());
        verify(usersRepository, never()).saveAndFlush(any());
        verify(customersRepository, never()).saveAndFlush(any());
    }

    @Test
    @DisplayName("register: idNumber já cadastrado deve lançar EntityExistsException")
    void register_duplicateIdNumber_throwsEntityExistsException() throws BadInputException {
        helper.setupUsernameDoesNotExist(usersRepository);
        helper.setupPersonConversion(peopleConverterService);
        when(peopleRepository.exists(any(Predicate.class))).thenReturn(true);

        assertThrows(
            EntityExistsException.class,
            () -> instance.register(helper.validRegistrationPojo())
        );
    }

    @Test
    @DisplayName("register: idNumber duplicado não deve persistir usuário nem cliente")
    void register_duplicateIdNumber_doesNotPersistUserOrCustomer() throws BadInputException {
        helper.setupUsernameDoesNotExist(usersRepository);
        helper.setupPersonConversion(peopleConverterService);
        when(peopleRepository.exists(any(Predicate.class))).thenReturn(true);

        assertThrows(
            EntityExistsException.class,
            () -> instance.register(helper.validRegistrationPojo())
        );

        verify(usersRepository, never()).saveAndFlush(any());
        verify(customersRepository, never()).saveAndFlush(any());
    }

    @Test
    @DisplayName("register: role 'Customer' ausente no banco deve lançar IllegalStateException")
    void register_customerRoleNotFound_throwsIllegalStateException() throws BadInputException {
        helper.setupUsernameDoesNotExist(usersRepository);
        helper.setupIdNumberDoesNotExist(peopleRepository);
        helper.setupPersonConversion(peopleConverterService);
        helper.setupPersonPersistence(peopleRepository);
        when(rolesRepository.findByName(anyString())).thenReturn(Optional.empty());
        when(passwordEncoder.encode(anyString())).thenReturn("encoded-password");

        assertThrows(
            IllegalStateException.class,
            () -> instance.register(helper.validRegistrationPojo())
        );
    }

    @Test
    @DisplayName("register: role ausente não deve persistir usuário nem cliente")
    void register_customerRoleNotFound_doesNotPersistUserOrCustomer() throws BadInputException {
        helper.setupUsernameDoesNotExist(usersRepository);
        helper.setupIdNumberDoesNotExist(peopleRepository);
        helper.setupPersonConversion(peopleConverterService);
        helper.setupPersonPersistence(peopleRepository);
        when(rolesRepository.findByName(anyString())).thenReturn(Optional.empty());
        when(passwordEncoder.encode(anyString())).thenReturn("encoded-password");

        assertThrows(
            IllegalStateException.class,
            () -> instance.register(helper.validRegistrationPojo())
        );

        verify(usersRepository, never()).saveAndFlush(any());
        verify(customersRepository, never()).saveAndFlush(any());
    }
}
