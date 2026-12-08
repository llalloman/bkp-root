package ec.com.smx.bkp.city.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import ec.com.smx.bkp.city.entity.CityEntity;
import ec.com.smx.bkp.city.repository.ICityRepository;
import ec.com.smx.bkp.common.service.CatalogContext;
import ec.com.smx.bkp.common.service.CatalogDependencyGuard;
import ec.com.smx.bkp.country.entity.CountryEntity;
import ec.com.smx.bkp.country.repository.ICountryRepository;
import ec.com.smx.bkp.region.entity.RegionEntity;
import ec.com.smx.bkp.region.repository.IRegionRepository;
import ec.com.smx.bkp.vo.city.CityCreateRequest;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class CityServiceTest {
    @Mock private ICityRepository cities;
    @Mock private ICountryRepository countries;
    @Mock private IRegionRepository regions;
    @Mock private CatalogDependencyGuard dependencyGuard;
    private final CatalogContext context = new CatalogContext(17, "editor", "127.0.0.1");

    @Test
    void rejectsRegionFromAnotherCountry() {
        UUID countryId = UUID.randomUUID();
        UUID regionId = UUID.randomUUID();
        CountryEntity country = new CountryEntity();
        country.setCountryId(countryId);
        CountryEntity otherCountry = new CountryEntity();
        otherCountry.setCountryId(UUID.randomUUID());
        RegionEntity region = new RegionEntity();
        region.setCountry(otherCountry);
        when(countries.findActiveById(countryId)).thenReturn(Optional.of(country));
        when(regions.findActiveById(regionId, 17)).thenReturn(Optional.of(region));

        var error = assertThrows(ResponseStatusException.class, () -> new CityService(cities, countries, regions, dependencyGuard)
                .create(context, new CityCreateRequest("City", countryId, regionId)));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
        verify(cities, never()).save(any(CityEntity.class));
    }

    @Test
    void rejectsCountryOutsideAuthenticatedCompany() {
        UUID countryId = UUID.randomUUID();
        when(countries.findActiveById(countryId)).thenReturn(Optional.empty());

        var error = assertThrows(ResponseStatusException.class, () -> new CityService(cities, countries, regions, dependencyGuard)
                .create(context, new CityCreateRequest("City", countryId, null)));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
        verify(cities, never()).save(any(CityEntity.class));
    }
}
