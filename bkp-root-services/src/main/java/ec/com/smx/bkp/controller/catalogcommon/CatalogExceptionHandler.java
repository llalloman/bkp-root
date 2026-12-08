package ec.com.smx.bkp.controller.catalogcommon;

import jakarta.validation.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Safe HTTP errors for the new catalog controllers. */
@RestControllerAdvice(assignableTypes = {
        ec.com.smx.bkp.controller.country.CountryController.class,
        ec.com.smx.bkp.controller.campaign.CampaignController.class,
        ec.com.smx.bkp.controller.campaign.CampaignContactController.class,
        ec.com.smx.bkp.controller.campaign.CampaignParticipantController.class,
        ec.com.smx.bkp.controller.campaign.EligibleCampaignUserController.class,
        ec.com.smx.bkp.controller.user.CurrentUserCapabilitiesController.class,
        ec.com.smx.bkp.controller.user.CurrentUserSubsidiaryController.class,
        ec.com.smx.bkp.controller.user.CurrentUserEnterpriseController.class,
        ec.com.smx.bkp.controller.enterprise.EnterpriseController.class,
        ec.com.smx.bkp.controller.subsidiary.SubsidiaryController.class,
        ec.com.smx.bkp.controller.region.RegionController.class,
        ec.com.smx.bkp.controller.city.CityController.class,
        ec.com.smx.bkp.controller.format.FormatController.class,
        ec.com.smx.bkp.controller.user.UserController.class,
        ec.com.smx.bkp.controller.role.RoleController.class,
        ec.com.smx.bkp.controller.role.UserRoleAssignmentController.class,
        ec.com.smx.bkp.controller.role.RoleCapabilityController.class,
        ec.com.smx.bkp.controller.establishment.EstablishmentController.class
})
public class CatalogExceptionHandler {
    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail invalidArgument() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Invalid request or pagination");
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ProblemDetail invalidConstraints() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Request validation failed");
    }

    @ExceptionHandler({DataIntegrityViolationException.class, OptimisticLockingFailureException.class})
    public ProblemDetail conflict() {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, "Record conflicts with existing data or was modified");
    }
}
