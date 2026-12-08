package ec.com.smx.bkp.person.entity;

import ec.com.kruger.spring.orm.v3.entity.AbstractBaseAuditableLockingIp;
import ec.com.smx.frameworkv2.security.view.v3.UserView;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.io.Serial;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.FetchType;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.annotations.UuidGenerator.Style;


/**
 * Person entity.
 *
 * @author CWC on 05/11/2026.
 * @version 1.0
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity(name = "KSSEGTPERSONEXAMPLE")
public class PersonEntity extends AbstractBaseAuditableLockingIp<UserView, String> {

    @Serial
    private static final long serialVersionUID = 2L;

    @Id
    @UuidGenerator(style = Style.VERSION_7)
    @Column(name = "PERSON_CODE")
    private String personId;

    @Column(name = "DOCUMENT_NUMBER")
    private String documentNumber;

    @Column(name = "FIRST_NAME")
    private String firstName;

    @Column(name = "LAST_NAME")
    private String lastName;

    @Column(name = "EMAIL")
    private String email;

    @JoinColumn(name = "CREATED_BY_USER", insertable = false, updatable = false)
    @ManyToOne(fetch = FetchType.LAZY)
    private UserView userView;

    /**
     * Get entity id.
     */
    @Override
    public String getId() {
        return this.personId;
    }
}
