package ec.com.smx.bkp.person.repository;

import ec.com.kruger.spring.orm.v3.repository.IQueryDslBaseRepository;
import ec.com.smx.bkp.person.entity.PersonEntity;
import ec.com.smx.bkp.vo.person.PersonVo;
import ec.com.smx.bkp.vo.common.FilterVo;
import org.springframework.data.domain.Page;

import java.util.List;

/**
 * Person repository specification.
 *
 * @author CWC on 05/11/2026.
 * @version 1.0
 */
public interface IPersonRepository extends IQueryDslBaseRepository<PersonEntity> {

    /**
     * Find persons active list.
     *
     * @return An array of persons
     */
    List<PersonVo> list();

    /**
     * Get a list of persons by filter and paginated.
     *
     * @param request FilterVo
     * @param companyId company Id
     * @return Page PersonVo
     */
    Page<PersonVo> findByFilter(FilterVo request, Integer companyId);


    /**
     * Verify existing person.
     *
     * @param documentNumber document number
     * @return Boolean
     */
    Boolean exist(String documentNumber);

    /**
     * Update Person.
     *
     * @param personVo person Object
     * @return PersonVo updated in DB
     */
    PersonVo updateValues(PersonVo personVo);

    /**
     * Update status person.
     *
     * @param personId person Id
     */
    void updateStatus(String personId, Boolean status);


    /**
     * Find by id.
     *
     * @param personId person Id
     * @return PersonVo
     */
    PersonVo findByCode(String personId);
}
