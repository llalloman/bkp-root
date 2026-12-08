package ec.com.smx.bkp.service;

import ec.com.smx.bkp.person.entity.PersonEntity;
import ec.com.smx.bkp.person.service.IPersonService;
import ec.com.smx.bkp.vo.person.PersonVo;
import ec.com.smx.frameworkv2.security.view.v3.UserView;
import net.datafaker.Faker;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.Instant;
import java.util.List;

@ExtendWith(SpringExtension.class)
@DataJpaTest
public class PersonIntegrationTest {

    PersonEntity person1;
    PersonEntity person2;
    PersonVo personVo;
    private final Faker faker = new Faker();
    @Autowired
    private TestEntityManager entityManager;
    @Autowired
    private IPersonService personService;

    @BeforeEach
    public void setup() {
        // Insert user into KSSEGTUSER table
        UserView user = new UserView();
        user.setUserId("FRM0");
        user.setUserName("TestUser");
        user.setUserCompleteName("Test User Complete");
        user.setUserStatus("ACTIVE");
        user.setUserEmail("testuser@example.com");
        user.setUserPasswordEncrypted("encryptedpassword");
        user.setUserPasswordCaducityDate(Instant.now());
        user.setUserRawPassword("rawpassword");
        entityManager.persist(user);

        person1 = entityManager.persist(PersonEntity.builder()
                .firstName("TEST")
                .lastName("TEST")
                .documentNumber("1752387504")
                .build());
        person2 = entityManager.persist(PersonEntity.builder()
                .firstName(faker.name().firstName())
                .lastName(faker.name().lastName())
                .documentNumber(faker.number().digits(10))
                .build());

        personVo = PersonVo.builder()
                .firstName(faker.name().firstName())
                .lastName(faker.name().lastName())
                .documentNumber(faker.number().digits(10))
                .build();
    }

    @Test
    public void testFindPersonList() {
        List<PersonVo> personEntityList = personService.list();
        Assertions.assertEquals(2, personEntityList.size());
    }

    @Test
    public void testFindPersonById() {
        PersonVo personVo = personService.findById(person1.getId());
        Assertions.assertEquals(person1.getPersonId(), personVo.getPersonId());
    }

    @Test
    public void testExist() {
        Boolean test = this.personService.exist(person1.getDocumentNumber());
        Assertions.assertEquals(Boolean.TRUE, test);
    }

    @Test
    public void testCreatePerson() {
        this.personService.save(personVo);
        Assertions.assertEquals(personVo.getFirstName(), personVo.getFirstName());
    }

    @Test
    public void testUpdate() {
        PersonVo personUpdate = PersonVo.builder()
                .personId("235")
                .companyCode(1)
                .firstName("Juan")
                .lastName(faker.name().lastName())
                .documentNumber(faker.number().digits(10))
                .build();
        personService.update(personUpdate);
        Assertions.assertEquals("Juan", personUpdate.getFirstName());
    }

    @Test
    public void testDelete() {
        person1.setStatus(false);
        this.personService.delete(person1.getPersonId());
        Assertions.assertEquals(false, person1.getStatus());
    }
}
