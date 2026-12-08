package ec.com.smx.bkp.parameter.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import java.time.Instant;
import ec.com.smx.bkp.parameter.entity.ParametersEntity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ParametersEntityTest {

    private static final String PARAMETER_CODE = "TEST_CODE";
    private static final Integer COMPANY_CODE = 1;
    private static final String PARAMETER_DESCRIPTION = "Test Description";
    private static final String PARAMETER_VALUE = "Test Value";
    private static final String SYSTEM_GROUP = "SYS_GROUP";
    private static final String PARAMETER_STATUS = "ACTIVE";
    private static final String REGISTER_USER = "user1";
    private static final Instant REGISTER_DATE = Instant.now();
    private static final String MODIFIER_USER = "user2";
    private static final Instant MODIFIER_DATE = Instant.now();

    @Test
    @DisplayName("Test getter and setter methods")
    void testGettersAndSetters() {
        ParametersEntity entity = new ParametersEntity();
        entity.setParameterCode(PARAMETER_CODE);
        entity.setCompanyCode(COMPANY_CODE);
        entity.setParameterDescription(PARAMETER_DESCRIPTION);
        entity.setParameterValue(PARAMETER_VALUE);
        entity.setSystemGroup(SYSTEM_GROUP);
        entity.setParameterStatus(PARAMETER_STATUS);
        entity.setRegisterUser(REGISTER_USER);
        entity.setRegisterDate(REGISTER_DATE);
        entity.setModifiedUser(MODIFIER_USER);
        entity.setModifiedDate(MODIFIER_DATE);
        assertEquals(PARAMETER_CODE, entity.getParameterCode());
        assertEquals(COMPANY_CODE, entity.getCompanyCode());
        assertEquals(PARAMETER_DESCRIPTION, entity.getParameterDescription());
        assertEquals(PARAMETER_VALUE, entity.getParameterValue());
        assertEquals(SYSTEM_GROUP, entity.getSystemGroup());
        assertEquals(PARAMETER_STATUS, entity.getParameterStatus());
        assertEquals(REGISTER_USER, entity.getRegisterUser());
        assertEquals(REGISTER_DATE, entity.getRegisterDate());
        assertEquals(MODIFIER_USER, entity.getModifiedUser());
        assertEquals(MODIFIER_DATE, entity.getModifiedDate());
    }

    @Test
    @DisplayName("Test AllArgsConstructor and Builder methods")
    void testAllArgsConstructorAndBuilder() {
        ParametersEntity entity = new ParametersEntity(
            PARAMETER_CODE,
            COMPANY_CODE,
            PARAMETER_DESCRIPTION,
            PARAMETER_VALUE,
            SYSTEM_GROUP,
            PARAMETER_STATUS,
            REGISTER_USER,
            REGISTER_DATE,
            MODIFIER_USER,
            MODIFIER_DATE
        );
        assertNotNull(entity);
        assertEquals(PARAMETER_CODE, entity.getParameterCode());
        ParametersEntity builderEntity = ParametersEntity.builder()
            .parameterCode(PARAMETER_CODE)
            .companyCode(COMPANY_CODE)
            .parameterDescription(PARAMETER_DESCRIPTION)
            .parameterValue(PARAMETER_VALUE)
            .systemGroup(SYSTEM_GROUP)
            .parameterStatus(PARAMETER_STATUS)
            .registerUser(REGISTER_USER)
            .registerDate(REGISTER_DATE)
            .modifiedUser(MODIFIER_USER)
            .modifiedDate(MODIFIER_DATE)
            .build();
        assertNotNull(builderEntity);
        assertEquals(PARAMETER_CODE, builderEntity.getParameterCode());
    }

    @Test
    @DisplayName("Test NoArgsConstructor")
    void testNoArgsConstructor() {
        ParametersEntity entity = new ParametersEntity();
        assertNotNull(entity);
    }
}
