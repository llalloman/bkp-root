package ec.com.smx.bkp.util;

import static org.junit.jupiter.api.Assertions.assertThrows;
import com.fasterxml.jackson.databind.ObjectMapper;
import ec.com.smx.bkp.parameter.entity.ParametersEntity;
import ec.com.smx.bkp.vo.parameter.ParameterVo;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Projects util test.
 *
 * @author CWC on 05/11/2026.
 */
class ProjectUtilTest {

    ParameterVo parameters;

    /**
     * Setup.
     */
    @BeforeEach
    void setup() {
        parameters = ParameterVo.builder()
            .companyCode(1)
            .parameterCode("PRUB035")
            .parameterDescription("PRU2B5")
            .parameterValue("Num52 = 3452")
            .systemGroup("BASE")
            .parameterStatus("ACT")
            .registerUser("FRM0")
            .build();
    }

    /**
     * Test.
     */
    @Test
    void convertTest() {
        ParametersEntity parameters1 = ProjectUtil.convert(parameters, ParametersEntity.class);
        Assertions.assertEquals(parameters.getParameterCode(), parameters1.getParameterCode());
    }

    /**
     * Test.
     */
    @Test
    void convertTestFail() {
        Exception thrown = assertThrows(Exception.class, () -> {
            ParametersEntity parameters3 = ProjectUtil.convert(null, ParametersEntity.class);
            Assertions.assertEquals(null, parameters3.getParameterCode());
        });
    }

    /**
     * Test.
     */
    @Test
    void convertMapperTest() {
        ObjectMapper objectMapper = new ObjectMapper(null);
        ParametersEntity parameters1 = ProjectUtil.convert(parameters, ParametersEntity.class,
            objectMapper);
        Assertions.assertEquals(parameters.getParameterCode(), parameters1.getParameterCode());
    }

    /**
     * Test.
     */
    @Test
    void convertMapperTestFail() {
        Exception thrown = assertThrows(Exception.class, () -> {
            ObjectMapper objectMapper = new ObjectMapper(null);
            ParametersEntity parameters1 = ProjectUtil.convert(null, ParametersEntity.class,
                objectMapper);
            Assertions.assertEquals(parameters.getParameterCode(), parameters1.getParameterCode());
        });
    }
}
