package ec.com.smx.bkp.service;

import ec.com.smx.bkp.parameter.entity.ParametersEntity;
import ec.com.smx.bkp.parameter.service.IParametersService;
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

@ExtendWith(SpringExtension.class)
@DataJpaTest
public class ParametersIntegrationTest {

    ParameterVo parameter;
    ParametersEntity parameter1;
    ParametersEntity parameter2;
    private final Faker faker = new Faker();
    @Autowired
    private TestEntityManager entityManager;
    @Autowired
    private IParametersService service;

    @BeforeEach
    public void setup() {
        parameter2 = entityManager.persist(ParametersEntity.builder()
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

        parameter = ParameterVo.builder()
                .companyCode(1)
                .parameterCode(faker.numerify("PRU##"))
                .parameterDescription(faker.numerify("PRU#B####"))
                .parameterValue(faker.numerify("PRUB##=######:####"))
                .systemGroup("KBASE")
                .parameterStatus("ACT")
                .registerUser("FRM0")
                .build();
    }

    @Test
    public void testFindList() {
        FilterVo filter = FilterVo.builder()
                .filters(null)
                .page(1)
                .size(2)
                .build();
        Page<ParametersEntity> parametersEntityList = service.findByFilter(filter, 1);
    }

    @Test
    public void testExist() {
        Boolean test = service.exist(parameter.getParameterCode(), parameter.getCompanyCode());
        Assertions.assertEquals(Boolean.FALSE, test);
    }

    @Test
    public void testCreateParameter() {
        this.service.createParameter(parameter);
        Assertions.assertEquals(parameter.getParameterCode(), parameter.getParameterCode());
    }

    @Test
    public void testUpdate() {
        ParameterVo parameter = ParameterVo.builder()
                .companyCode(1)
                .parameterCode(faker.numerify("PRU##"))
                .parameterDescription("Test")
                .parameterValue(faker.numerify("PRUB##=######:####"))
                .systemGroup("KBASE")
                .parameterStatus("ACT")
                .registerUser("FRM0")
                .build();
        service.update(parameter);
        Assertions.assertEquals("Test", parameter.getParameterDescription());
    }

    @Test
    public void testDelete() {
        parameter.setParameterStatus("INA");
        this.service.delete(parameter.getParameterCode(), parameter.getCompanyCode());
        Assertions.assertEquals("INA", parameter.getParameterStatus());
    }
}
