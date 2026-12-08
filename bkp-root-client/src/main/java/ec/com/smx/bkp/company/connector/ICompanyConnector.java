package ec.com.smx.bkp.company.connector;

import ec.com.smx.bkp.vo.company.CompanyVo;

/**
 * Company Connector specification.
 *
 * @author CWC on 05/11/2026.
 * @version 1.0
 */
@FunctionalInterface
public interface ICompanyConnector {

    /**
     * Find company.
     *
     * @param companyCode A company code
     * @return CompanyVo
     */
    CompanyVo findUniqueCompany(Integer companyCode);

}
