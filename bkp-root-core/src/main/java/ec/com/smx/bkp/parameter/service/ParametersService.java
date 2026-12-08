package ec.com.smx.bkp.parameter.service;

import ec.com.kruger.spring.service.jpa.v3.BaseService;
import ec.com.smx.bkp.common.BkpRootConstants;
import ec.com.smx.bkp.parameter.entity.ParametersEntity;
import ec.com.smx.bkp.parameter.repository.IParametersRepository;
import ec.com.smx.bkp.util.ProjectUtil;
import ec.com.smx.bkp.vo.parameter.ParameterVo;
import ec.com.smx.bkp.vo.common.FilterVo;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

import java.time.Instant;

/**
 * Parameters service implementation.
 *
 * @author CWC on 05/11/2026.
 * @version 1.0
 */
@Lazy
@Service
public class ParametersService extends
    BaseService<ParametersEntity, IParametersRepository> implements IParametersService {

    /**
     * Constructor with dependencies.
     *
     * @param repository The repository to inject
     */
    public ParametersService(IParametersRepository repository) {
        super(repository);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public Page<ParametersEntity> findByFilter(FilterVo request, Integer companyCode) {
        String systemGroup = BkpRootConstants.SYSTEM_ID;
        return this.repository.findByFilter(request, companyCode, systemGroup);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public Boolean exist(String parameterCode, Integer companyId) {
        return this.repository.exist(parameterCode, companyId);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public void createParameter(ParameterVo parameterVo) {
        ParametersEntity parametersEntity = ProjectUtil.convert(parameterVo,
            ParametersEntity.class);
        parametersEntity.setRegisterDate(Instant.now());
        parametersEntity.setParameterStatus(BkpRootConstants.STATUS_ACT);
        parametersEntity.setSystemGroup(BkpRootConstants.SYSTEM_ID);
        this.repository.save(parametersEntity);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public void update(ParameterVo parameterVo) {
        this.repository.updateValues(parameterVo);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public void delete(String parameterCode, Integer companyCode) {
        this.repository.updateStatus(parameterCode, companyCode, BkpRootConstants.SYSTEM_ID);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ParameterVo> list() {
        return this.repository.list();
    }
}
