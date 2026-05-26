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

package org.trebol.testing;

import com.querydsl.core.types.Predicate;
import org.trebol.api.models.RegistrationPojo;
import org.trebol.common.exceptions.BadInputException;
import org.trebol.jpa.entities.Person;
import org.trebol.jpa.entities.UserRole;
import org.trebol.jpa.repositories.PeopleRepository;
import org.trebol.jpa.repositories.UsersRepository;
import org.trebol.jpa.services.conversion.PeopleConverterService;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

public class RegistrationTestHelper {

    private final PeopleTestHelper peopleTestHelper = new PeopleTestHelper();

    public static final String REGISTRATION_NAME = "testuser";
    public static final String REGISTRATION_PASSWORD = "password";
    public static final long CUSTOMER_ROLE_ID = 4L;
    public static final String CUSTOMER_ROLE_NAME = "Customer";

    public RegistrationPojo validRegistrationPojo() {
        return RegistrationPojo.builder()
            .name(REGISTRATION_NAME)
            .password(REGISTRATION_PASSWORD)
            .profile(peopleTestHelper.personPojoBeforeCreation())
            .build();
    }

    public UserRole customerRole() {
        return UserRole.builder()
            .id(CUSTOMER_ROLE_ID)
            .name(CUSTOMER_ROLE_NAME)
            .build();
    }

    public void setupUsernameDoesNotExist(UsersRepository usersRepository) {
        when(usersRepository.exists(any(Predicate.class))).thenReturn(false);
    }

    public void setupIdNumberDoesNotExist(PeopleRepository peopleRepository) {
        when(peopleRepository.exists(any(Predicate.class))).thenReturn(false);
    }

    public void setupPersonConversion(
        PeopleConverterService peopleConverterService
    ) throws BadInputException {
        when(peopleConverterService.convertToNewEntity(any()))
            .thenReturn(peopleTestHelper.personEntityBeforeCreation());
    }

    public void setupPersonPersistence(PeopleRepository peopleRepository) {
        when(peopleRepository.saveAndFlush(any(Person.class)))
            .thenReturn(peopleTestHelper.personEntityBeforeCreation());
    }
}
