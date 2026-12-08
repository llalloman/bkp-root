package ec.com.smx.bkp.parameter.repository;

import ec.com.smx.bkp.parameter.entity.ParametersEntity;
import ec.com.smx.bkp.vo.parameter.ParameterVo;
import ec.com.smx.bkp.vo.common.FilterVo;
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

/**
 * Parameter repository test.
 *
 * @author CWC on 05/11/2026.
 */
@ExtendWith(SpringExtension.class)
@DataJpaTest
public class ParametersRepositoryTest {

    ParameterVo parameters1 = new ParameterVo();
    ParametersEntity parameters2;
    ParametersEntity parameter1;
    private final Faker faker = new Faker();

    @Autowired
    private TestEntityManager entityManager;
    @Autowired
    private IParametersRepository repository;

    /**
     * Setup.
     */
    @BeforeEach
    void setup() {
        parameters2 = entityManager.persist(ParametersEntity.builder()
            .companyCode(1)
            .parameterCode("PRUB035")
            .parameterDescription(faker.numerify("PRU#B####"))
            .parameterValue(faker.numerify("####=######:####"))
            .systemGroup("KBASE")
            .parameterStatus("ACT")
            .registerUser("FRM0")
            .build());

        parameter1 = entityManager.persist(ParametersEntity.builder()
            .companyCode(1)
            .parameterCode(faker.numerify("PRU##"))
            .parameterDescription(faker.numerify("PRU#B####"))
            .parameterValue(faker.numerify("####=######:####"))
            .systemGroup("KBASE")
            .parameterStatus("ACT")
            .registerUser("FRM0")
            .build());
    }

    /**
     * Test.
     */
    @Test
    void testSaveParameter() {
        ParametersEntity parameter = ParametersEntity.builder()
            .companyCode(1)
            .parameterCode(faker.numerify("PRU##"))
            .parameterDescription(faker.numerify("PRU#B####"))
            .parameterValue(faker.numerify("PRUB##=######:####"))
            .systemGroup("KBASE")
            .parameterStatus("ACT")
            .registerUser("FRM0")
            .build();
        repository.save(parameter);
        ParametersEntity parametersEntity = repository.findById(parameter.getParameterCode(),
            parameter.getCompanyCode(), parameter.getSystemGroup());
        Assertions.assertEquals(parameter.getParameterCode(), parametersEntity.getParameterCode());
    }

    @Test
    void testFindList() throws Exception {
        FilterVo filter = FilterVo.builder()
            .filters(null)
            .page(1)
            .size(2)
            .build();

        Page<ParametersEntity> parametersEntityList = repository.findByFilter(filter, 1, "KBASE");
        Assertions.assertEquals(2, parametersEntityList.getSize());
    }

    @Test
    void testExist() {
        Boolean test = repository.exist(parameters2.getParameterCode(),
            parameters2.getCompanyCode());
        Assertions.assertEquals(Boolean.TRUE, test);
    }

    @Test
    void testFindById() {
        ParametersEntity parametersEntity = repository.findById(parameters2.getParameterCode(),
            parameters2.getCompanyCode(), parameters2.getSystemGroup());
        Assertions.assertEquals(parameters2.getParameterCode(),
            parametersEntity.getParameterCode());
    }

    @Test
    void testUpdateValues() {
        parameters1.setParameterCode("PRUB035");
        parameters1.setCompanyCode(1);
        parameters1.setSystemGroup("KBASE");
        parameters1.setParameterDescription("Test");
        repository.updateValues(parameters1);
        ParametersEntity parametersEntity = repository.findById(parameters1.getParameterCode(),
            parameters1.getCompanyCode(), parameters1.getSystemGroup());
        Assertions.assertEquals("Test", parametersEntity.getParameterDescription());
    }

    @Test
    void testUpdateStatus() {
        parameters1.setParameterCode("PRUB035");
        parameters1.setCompanyCode(1);
        parameters1.setSystemGroup("KBASE");
        repository.updateStatus(parameters1.getParameterCode(), parameters1.getCompanyCode(),
            parameters1.getSystemGroup());
        ParametersEntity parametersEntity = repository.findById(parameters1.getParameterCode(),
            parameters1.getCompanyCode(), parameters1.getSystemGroup());
        Assertions.assertEquals("INA", parametersEntity.getParameterStatus());
    }
}
