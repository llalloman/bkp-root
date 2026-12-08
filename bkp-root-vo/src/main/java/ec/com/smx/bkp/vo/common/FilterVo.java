package ec.com.smx.bkp.vo.common;

import ec.com.kruger.spring.orm.v3.dto.SearchModelDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Collection;

/**
 * Class VO for SearchModelDTO.
 *
 * @author CWC on 05/11/2026.
 * @version 1.0
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FilterVo {

    private Collection<SearchModelDTO<?>> filters;
    private Integer page;
    private Integer size;
}
