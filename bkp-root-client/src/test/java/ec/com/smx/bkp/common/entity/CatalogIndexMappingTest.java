package ec.com.smx.bkp.common.entity;

import static org.junit.jupiter.api.Assertions.assertTrue;

import ec.com.smx.bkp.city.entity.CityEntity;
import ec.com.smx.bkp.country.entity.CountryEntity;
import ec.com.smx.bkp.enterprise.entity.EnterpriseEntity;
import ec.com.smx.bkp.establishment.entity.EstablishmentEntity;
import ec.com.smx.bkp.format.entity.FormatEntity;
import ec.com.smx.bkp.region.entity.RegionEntity;
import ec.com.smx.bkp.role.entity.RoleEntity;
import ec.com.smx.bkp.user.entity.UserEntity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

class CatalogIndexMappingTest {
    @Test
    void declaresIndexesForCompanyStatusAndCatalogRelationships() {
        for (Class<?> entity : new Class<?>[] {CountryEntity.class, EnterpriseEntity.class, RegionEntity.class,
                CityEntity.class, FormatEntity.class, RoleEntity.class, UserEntity.class, EstablishmentEntity.class}) {
            assertIndex(entity, "COMPANY_CODE, STATUS");
        }
        assertIndex(EnterpriseEntity.class, "country_uuid");
        assertIndex(RegionEntity.class, "country_uuid");
        assertIndex(CityEntity.class, "country_uuid");
        assertIndex(CityEntity.class, "region_uuid");
        assertIndex(FormatEntity.class, "enterprise_uuid");
        assertIndex(RoleEntity.class, "enterprise_uuid");
        for (String column : new String[] {"city_uuid", "format_uuid", "enterprise_uuid", "manager_uuid", "region_uuid"}) {
            assertIndex(EstablishmentEntity.class, column);
        }
    }

    private static void assertIndex(Class<?> entity, String columns) {
        assertTrue(Arrays.stream(entity.getAnnotation(Table.class).indexes())
                .map(Index::columnList).anyMatch(columns::equals),
                () -> entity.getSimpleName() + " lacks index on " + columns);
    }
}
