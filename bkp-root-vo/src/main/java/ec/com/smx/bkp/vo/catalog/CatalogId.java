package ec.com.smx.bkp.vo.catalog;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Class VO for catalog id.
 *
 * @author CWC on 05/11/2026.
 * @version 1.0
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CatalogId {
  private String codeCatalogValue;
  private Integer codeCatalogType;
}
