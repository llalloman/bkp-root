package ec.com.smx.bkp.person.repository;

import static com.querydsl.core.types.Projections.bean;
import static ec.com.smx.bkp.person.entity.QPersonEntity.personEntity;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.jpa.JPQLQuery;
import ec.com.kruger.spring.orm.jpa.v3.repository.JPAQueryDslBaseRepository;
import ec.com.smx.bkp.person.entity.PersonEntity;
import ec.com.smx.bkp.vo.person.PersonVo;
import ec.com.smx.bkp.vo.common.FilterVo;
import ec.com.smx.frameworkv2.security.view.v3.QUserView;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import java.util.List;


/**
 * Person repository compiles with JPA and QUERYDSL.
 *
 * @author CWC on 05/11/2026.
 * @version 1.0
 */
@Lazy
@Repository
public class PersonRepository extends JPAQueryDslBaseRepository<PersonEntity> implements
    IPersonRepository {

    /**
     * Constructor.
     */
    public PersonRepository() {
        super(PersonEntity.class);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<PersonVo> list() {
        return from(personEntity)
            .select(bean(PersonVo.class,
                personEntity.personId,
                personEntity.firstName,
                personEntity.lastName,
                personEntity.documentNumber,
                personEntity.email,
                personEntity.createdDate,
                personEntity.status))
            .where(personEntity.status.isTrue())
            .fetch();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Page<PersonVo> findByFilter(FilterVo request, Integer companyId) {
        QUserView qUserView = new QUserView("userView");
        QUserView qUserViewUpdated = new QUserView("qUserViewUpdated");
        JPQLQuery<PersonVo> query = from(personEntity)
            .select(bean(PersonVo.class,
                personEntity.personId,
                personEntity.firstName,
                personEntity.lastName,
                personEntity.documentNumber,
                personEntity.email,
                personEntity.createdDate,
                personEntity.status,
                qUserView.userName.as("createdUsername"),
                qUserViewUpdated.userName.as("modifiedUsername")));
        query.innerJoin(personEntity.userView, qUserView);
        query.leftJoin(personEntity.lastModifiedBy, qUserViewUpdated);
        BooleanBuilder where = new BooleanBuilder();
        where.and(personEntity.companyCode.eq(companyId));
        where.and(personEntity.status.isTrue());
        query.where(where);
        Pageable pageable = PageRequest.of(request.getPage(), request.getSize());
        return this.findPaged(query, pageable, request.getFilters());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Boolean exist(String documentNumber) {
        JPQLQuery<String> query = from(personEntity)
            .select(personEntity.personId);
        BooleanBuilder where = new BooleanBuilder();
        where.and(personEntity.documentNumber.eq(documentNumber));
        where.and(personEntity.status.isTrue());
        query.where(where);
        String response = query.fetchFirst();
        return StringUtils.isNotBlank(response);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public PersonVo updateValues(PersonVo personVo) {
        BooleanBuilder where = new BooleanBuilder();
        where.and(personEntity.personId.eq(personVo.getPersonId()));
        where.and(personEntity.companyCode.eq(personVo.getCompanyCode()));
        updateWithAuth(personEntity).where(where)
            .set(personEntity.firstName, personVo.getFirstName())
            .set(personEntity.lastName, personVo.getLastName())
            .set(personEntity.email, personVo.getEmail()).execute();
        return personVo;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void updateStatus(String personId, Boolean status) {
        BooleanBuilder where = new BooleanBuilder();
        where.and(personEntity.personId.eq(personId));
        updateWithAuth(personEntity).where(where)
            .set(personEntity.status, status).execute();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public PersonVo findByCode(String personId) {
        JPQLQuery<PersonVo> query = from(personEntity)
            .select(bean(PersonVo.class,
                personEntity.personId,
                personEntity.documentNumber,
                personEntity.firstName,
                personEntity.lastName,
                personEntity.email))
            .where(personEntity.personId.eq(personId));
        return query.fetchFirst();
    }
}
