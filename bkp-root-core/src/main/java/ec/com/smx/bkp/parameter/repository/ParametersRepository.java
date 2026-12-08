package ec.com.smx.bkp.parameter.repository;


import static com.querydsl.core.types.Projections.bean;
import static ec.com.smx.bkp.parameter.entity.QParametersEntity.parametersEntity;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.jpa.JPQLQuery;
import ec.com.kruger.spring.orm.jpa.v3.repository.JPAQueryDslBaseRepository;
import ec.com.smx.bkp.common.BkpRootConstants;
import ec.com.smx.bkp.parameter.entity.ParametersEntity;
import ec.com.smx.bkp.vo.parameter.ParameterVo;
import ec.com.smx.bkp.vo.common.FilterVo;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import java.util.List;

import java.time.Instant;


/**
 * Parameters repository compiles with JPA and QUERYDSL.
 *
 * @author CWC on 05/11/2026.
 * @version 1.0
 */
@Lazy
@Repository
public class ParametersRepository extends JPAQueryDslBaseRepository<ParametersEntity> implements
    IParametersRepository {

    /**
     * Constructor.
     */
    public ParametersRepository() {
        super(ParametersEntity.class);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Page<ParametersEntity> findByFilter(FilterVo request, Integer companycode,
        String systemGroup) {
        BooleanBuilder where = new BooleanBuilder();
        where.and(parametersEntity.companyCode.eq(companycode));
        where.and(parametersEntity.systemGroup.eq(systemGroup));
        JPQLQuery<ParametersEntity> query = from(parametersEntity).select(
                    bean(ParametersEntity.class,
                    parametersEntity.parameterCode,
                    parametersEntity.parameterValue,
                    parametersEntity.parameterDescription,
                    parametersEntity.parameterStatus,
                    parametersEntity.systemGroup,
                    parametersEntity.registerDate))
            .where(where);
        Pageable pageable = PageRequest.of(request.getPage(), request.getSize());
        return this.findPagedData(query, pageable, request.getFilters());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Boolean exist(String parameterCode, Integer companyId) {
        BooleanBuilder where = new BooleanBuilder();
        where.and(parametersEntity.parameterCode.eq(parameterCode));
        where.and(parametersEntity.companyCode.eq(companyId));
        JPQLQuery<String> query = from(parametersEntity)
            .select(parametersEntity.parameterCode)
            .where(where);
        String response = query.fetchFirst();
        return StringUtils.isNotBlank(response);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public ParametersEntity findById(String parameterCode, Integer companyId, String systemGroup) {
        BooleanBuilder where = new BooleanBuilder();
        where.and(parametersEntity.parameterCode.eq(parameterCode));
        where.and(parametersEntity.companyCode.eq(companyId));
        JPQLQuery<ParametersEntity> query = from(parametersEntity)
            .select(bean(ParametersEntity.class,
                parametersEntity.parameterCode,
                parametersEntity.parameterValue,
                parametersEntity.parameterDescription,
                parametersEntity.parameterStatus,
                parametersEntity.systemGroup,
                parametersEntity.registerDate))
            .where(where);
        return query.fetchFirst();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void updateValues(ParameterVo parameterVo) {
        BooleanBuilder where = new BooleanBuilder();
        where.and(parametersEntity.parameterCode.eq(parameterVo.getParameterCode()));
        where.and(parametersEntity.companyCode.eq(parameterVo.getCompanyCode()));
        where.and(parametersEntity.systemGroup.eq(parameterVo.getSystemGroup()));
        update(parametersEntity).where(where)
            .set(parametersEntity.parameterDescription, parameterVo.getParameterDescription())
            .set(parametersEntity.parameterValue, parameterVo.getParameterValue())
            .set(parametersEntity.modifiedUser, parameterVo.getModifiedUser())
            .set(parametersEntity.modifiedDate, Instant.now()).execute();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void updateStatus(String parameterCode, Integer companyCode, String systemGroup) {
        BooleanBuilder where = new BooleanBuilder();
        where.and(parametersEntity.parameterCode.eq(parameterCode));
        where.and(parametersEntity.companyCode.eq(companyCode));
        where.and(parametersEntity.systemGroup.eq(systemGroup));
        update(parametersEntity).where(where)
            .set(parametersEntity.parameterStatus, BkpRootConstants.STATUS_INA)
            .set(parametersEntity.modifiedDate, Instant.now()).execute();
    }

    @Override
    public List<ParameterVo> list() {
        return from(parametersEntity)
                .select(bean(ParameterVo.class,
                        parametersEntity.parameterCode,
                        parametersEntity.companyCode,
                        parametersEntity.parameterDescription,
                        parametersEntity.parameterValue,
                        parametersEntity.systemGroup,
                        parametersEntity.modifiedDate,
                        parametersEntity.parameterStatus))
                .fetch();
    }
}
