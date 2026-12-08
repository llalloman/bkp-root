package ec.com.smx.bkp.person.entity;

import org.junit.jupiter.api.Test;
import  org.junit.jupiter.api.Assertions;

class PersonEntityTest {

    @Test
    void testGetId() {
        PersonEntity personEntity = PersonEntity.builder()
            .documentNumber("1752387504")
            .email("test@krugercorp.ec")
            .firstName("faker.name().firstName()")
            .lastName("faker.name().lastName()")
            .build();
        Assertions.assertEquals(personEntity.getPersonId(), personEntity.getId());
    }
}
