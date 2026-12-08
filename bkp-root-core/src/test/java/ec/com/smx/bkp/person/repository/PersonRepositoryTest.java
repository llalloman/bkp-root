package ec.com.smx.bkp.person.repository;

import ec.com.smx.bkp.person.entity.PersonEntity;
import ec.com.smx.bkp.vo.person.PersonVo;
import ec.com.smx.bkp.vo.common.FilterVo;
import ec.com.smx.frameworkv2.security.view.v3.UserView;
import net.datafaker.Faker;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.data.domain.Page;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.time.Instant;
import java.util.List;

@ExtendWith(SpringExtension.class)
@DataJpaTest
class PersonRepositoryTest {

    PersonEntity person1;
    PersonEntity person2;
    PersonVo person = new PersonVo();
    private final Faker faker = new Faker();
    @Autowired
    private TestEntityManager entityManager;
    @Autowired
    private IPersonRepository repository;

    @BeforeEach
    void setup() {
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
            .firstName("Santiago")
            .lastName("Cuascota")
            .documentNumber("1752387504")
            .build());
        person2 = entityManager.persist(PersonEntity.builder()
            .firstName(faker.name().firstName())
            .lastName(faker.name().lastName())
            .documentNumber(faker.number().digits(10))
            .build());
        entityManager.persist(PersonEntity.builder()
            .firstName(faker.name().firstName())
            .lastName(faker.name().lastName())
            .documentNumber(faker.number().digits(10))
            .build());
        entityManager.persist(PersonEntity.builder()
            .firstName(faker.name().firstName())
            .lastName(faker.name().lastName())
            .documentNumber(faker.number().digits(10))
            .build());
        entityManager.persist(PersonEntity.builder()
            .firstName(faker.name().firstName())
            .lastName(faker.name().lastName())
            .documentNumber(faker.number().digits(10))
            .build());
        entityManager.persist(PersonEntity.builder()
            .firstName(faker.name().firstName())
            .lastName(faker.name().lastName())
            .documentNumber(faker.number().digits(10))
            .build());
        entityManager.persist(PersonEntity.builder()
            .firstName(faker.name().firstName())
            .lastName(faker.name().lastName())
            .documentNumber(faker.number().digits(10))
            .build());
    }

    @Test
    void testFindFilter() throws Exception {
        FilterVo filter = FilterVo.builder()
            .filters(null)
            .page(1)
            .size(2)
            .build();
        Page<PersonVo> personEntities = repository.findByFilter(filter, 1);
        Assertions.assertEquals(2, personEntities.getSize());

    }

    @Test
    void testExist() {
        Boolean test = repository.exist(person1.getDocumentNumber());
        Assertions.assertEquals(Boolean.TRUE, test);
    }


    @Test
    void testFindPersonList() {
        List<PersonVo> personEntityList = repository.list();
        Assertions.assertEquals(7, personEntityList.size());
    }

    @Test
    void testFindPersonById() {
        PersonEntity personEntity = repository.findById(person1.getId());
        Assertions.assertEquals(person1.getPersonId(), personEntity.getId());
    }

    @Test
    void testSavePerson() {
        PersonEntity person3 = PersonEntity.builder()
            .firstName(faker.name().firstName())
            .lastName(faker.name().lastName())
            .documentNumber(faker.number().digits(10))
            .build();
        repository.save(person3);
        PersonEntity personEntity = repository.findById(person3.getId());
        Assertions.assertEquals(person3.getId(), personEntity.getId());
    }

    @Test
    void testUpdatePerson() {
        person1.setFirstName("SERGIO");
        repository.update(person1);
        PersonEntity personEntity = repository.findById(person1.getId());
        Assertions.assertEquals("SERGIO", personEntity.getFirstName());
    }

    @Test
    void testUpdateValues() {
        person.setFirstName(faker.name().firstName());
        person.setLastName("Test");
        person.setDocumentNumber(faker.number().digits(10));
        person.setPersonId(person1.getPersonId());
        person.setCompanyCode(1);
        person.setEmail("email@g.com");
        person.setLastModifiedByUser("FRM0");

        repository.updateValues(person);
        Assertions.assertNotNull(person);
    }

    @Test
    void testUpdateStatus() {
        repository.updateStatus(person1.getId(), Boolean.FALSE);
        Assertions.assertNotNull(person1);
    }
}
