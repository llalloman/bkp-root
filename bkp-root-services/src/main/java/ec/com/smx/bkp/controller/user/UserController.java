package ec.com.smx.bkp.controller.user;

import ec.com.smx.bkp.controller.catalogcommon.CatalogAccess;
import ec.com.smx.bkp.user.service.IUserService;
import ec.com.smx.bkp.vo.user.UserCreateRequest;
import ec.com.smx.bkp.vo.user.UserUpdateRequest;
import ec.com.smx.bkp.vo.user.UserResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.PositiveOrZero;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** REST operations for user. */
@Validated
@Tag(name = "Users")
@RestController
@RequestMapping("/api/v1/users")
public class UserController {
    private final IUserService service;
    private final CatalogAccess access;

    public UserController(IUserService service, CatalogAccess access) {
        this.service = service;
        this.access = access;
    }

    @Operation(operationId = "listUsers", summary = "List user records")
    @GetMapping
    public PagedModel<UserResponse> list(Pageable pageable, HttpServletRequest request) {
        return new PagedModel<>(service.list(access.globalContext(request, true), pageable));
    }

    @Operation(operationId = "getUser", summary = "Get a user by ID")
    @GetMapping("/{id}")
    public UserResponse get(@PathVariable UUID id, HttpServletRequest request) {
        return service.get(access.globalContext(request, true), id);
    }

    @Operation(operationId = "createUser", summary = "Create a user")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse create(@Valid @RequestBody UserCreateRequest body, HttpServletRequest request) {
        return service.create(access.globalContext(request, true), body);
    }

    @Operation(operationId = "updateUser", summary = "Update a user")
    @PutMapping("/{id}")
    public UserResponse update(@PathVariable UUID id, @Valid @RequestBody UserUpdateRequest body,
            HttpServletRequest request) {
        return service.update(access.globalContext(request, true), id, body);
    }

    @Operation(operationId = "deactivateUser", summary = "Deactivate a user")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivate(@PathVariable UUID id, @RequestParam @PositiveOrZero Integer version, HttpServletRequest request) {
        service.deactivate(access.globalContext(request, true), id, version);
    }
}
