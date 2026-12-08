package ec.com.smx.bkp.vo.file;

import ec.com.kruger.validation.v3.javax.constraint.NotBlankConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Class VO for a file external process.
 *
 * @author CWC on 05/11/2026.
 * @version 1.0
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FileVo {
    @NotBlankConstraint
    private String keyId;
    @NotBlankConstraint
    private String fileName;
    @NotBlankConstraint
    private String contentType;
}
