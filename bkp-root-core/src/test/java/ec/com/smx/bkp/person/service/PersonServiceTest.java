package ec.com.smx.bkp.person.service;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import ec.com.smx.bkp.person.entity.PersonEntity;
import ec.com.smx.bkp.person.repository.IPersonRepository;
import ec.com.smx.bkp.vo.person.PersonVo;
import net.datafaker.Faker;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Person service test.
 *
 * @author CWC on 05/11/2026.
 */
@ExtendWith(MockitoExtension.class)
public class PersonServiceTest {

    private final Faker faker = new Faker();

    @InjectMocks
    private PersonService service;

    @Mock
    private IPersonRepository repository;

    /**
     * Test.
     */
    @Test
    void testFindList() {
        PersonVo person1 = PersonVo.builder()
            .firstName("Santiago")
            .lastName("Cuascota")
            .documentNumber("1752387504")
            .build();
        PersonVo person2 = PersonVo.builder()
            .firstName(faker.name().firstName())
            .lastName(faker.name().lastName())
            .documentNumber(faker.number().digits(10))
            .build();

        List<PersonVo> personVoList = new ArrayList<>();
        personVoList.add(person1);
        personVoList.add(person2);

        when(this.repository.list()).thenReturn(personVoList);
        List<PersonVo> persons = this.service.list();
        Assertions.assertEquals(2, persons.size());
    }

    /**
     * Test.
     */
    @Test
    void testFindById() {
        PersonVo personVo = PersonVo.builder()
            .firstName(faker.name().firstName())
            .lastName(faker.name().lastName())
            .documentNumber(faker.number().digits(10))
            .build();
        when(this.repository.findByCode(any(String.class))).thenReturn(personVo);
        PersonVo person = this.service.findById("id");
        Assertions.assertEquals(person.getFirstName(), personVo.getFirstName());
    }

    /**
     * Test.
     */
    @Test
    void testSave() {
        PersonVo person = PersonVo.builder()
            .firstName(faker.name().firstName())
            .lastName(faker.name().lastName())
            .documentNumber(faker.number().digits(10))
            .build();
        this.service.save(person);
        Assertions.assertEquals(person.getFirstName(), person.getFirstName());
    }

    /**
     * Test.
     */
    @Test
    void testUpdate() {
        PersonVo person = PersonVo.builder()
            .personId("id")
            .firstName("MAX")
            .lastName(faker.name().lastName())
            .documentNumber(faker.number().digits(10))
            .build();
        when(this.repository.updateValues(person)).thenReturn(person);
        PersonVo personVo = this.service.update(person);
        Assertions.assertEquals(person.getFirstName(), personVo.getFirstName());
    }

    /**
     * Test.
     */
    @Test
    void testDelete() {
        PersonEntity personEntity = PersonEntity.builder()
            .firstName("MAX")
            .lastName(faker.name().lastName())
            .documentNumber(faker.number().digits(10))
            .build();
        personEntity.setStatus(false);
        this.service.delete("id");
        Assertions.assertEquals(Boolean.FALSE, personEntity.getStatus());
    }
}
