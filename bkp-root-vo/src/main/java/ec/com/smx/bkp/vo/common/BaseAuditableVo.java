package ec.com.smx.bkp.vo.common;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.Instant;
import com.fasterxml.jackson.annotation.JsonFormat;

/**
 * Data to audit BaseAuditableVO.
 *
 * @author CWC on 05/11/2026.
 * @version 1.0
 * @since 1.0.0
 */
@Data
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BaseAuditableVo {

    private Integer companyCode;
    private Boolean status;
    private String createdByUser;
    @JsonFormat(shape = JsonFormat.Shape.NUMBER_INT)
    private Instant createdDate;
    private String lastModifiedByUser;
    @JsonFormat(shape = JsonFormat.Shape.NUMBER_INT)
    private Instant lastModifiedDate;
    private String userId;


}
