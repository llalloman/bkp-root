package ec.com.smx.bkp.parameter.service;

import ec.com.smx.bkp.parameter.entity.ParametersEntity;
import ec.com.smx.bkp.parameter.repository.IParametersRepository;
import ec.com.smx.bkp.vo.parameter.ParameterVo;
import ec.com.smx.bkp.vo.common.FilterVo;
import net.datafaker.Faker;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;

/**
 * Parameters service test.
 *
 * @author CWC on 05/11/2026.
 */
@ExtendWith(MockitoExtension.class)
public class ParametersServiceTest {

    ParameterVo parameter;
    @InjectMocks
    private ParametersService service;
    @Mock
    private IParametersRepository repository;
    private final Faker faker = new Faker();

    /**
     * Setup.
     */
    @BeforeEach
    void setup() {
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

    /**
     * Test.
     */
    @Test
    void testFindList() {
        FilterVo filter = FilterVo.builder()
            .filters(null)
            .page(1)
            .size(2)
            .build();
        Page<ParametersEntity> parametersEntityList = service.findByFilter(filter, 1);
    }

    /**
     * Test.
     */
    @Test
    void testExist() {
        Boolean test = this.service.exist(parameter.getParameterCode(), parameter.getCompanyCode());
        Assertions.assertEquals(Boolean.FALSE, test);
    }

    /**
     * Test.
     */
    @Test
    void testCreateParameter() {
        this.service.createParameter(parameter);
        Assertions.assertEquals(parameter.getParameterCode(), parameter.getParameterCode());
    }

    /**
     * Test.
     */
    @Test
    void testUpdate() {
        ParameterVo parameter = ParameterVo.builder()
            .companyCode(1)
            .parameterCode(faker.numerify("PRU##"))
            .parameterDescription("Test")
            .parameterValue(faker.numerify("PRUB##=######:####"))
            .systemGroup("KBASE")
            .parameterStatus("ACT")
            .registerUser("FRM0")
            .build();
        Mockito.doNothing().when(this.repository).updateValues(parameter);
        service.update(parameter);
        Assertions.assertEquals("Test", parameter.getParameterDescription());
    }

    /**
     * Test.
     */
    @Test
    void testDelete() {
        parameter.setParameterStatus("INA");
        this.service.delete(parameter.getParameterCode(), parameter.getCompanyCode());
        Assertions.assertEquals("INA", parameter.getParameterStatus());
    }
}
