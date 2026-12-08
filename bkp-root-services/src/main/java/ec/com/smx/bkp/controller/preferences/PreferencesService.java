package ec.com.smx.bkp.controller.preferences;

import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** Own preferences with optimistic concurrency and tenant isolation. */
@Service
public class PreferencesService {
    private final JdbcTemplate jdbc;

    public PreferencesService(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @Transactional(readOnly = true)
    public PreferencesResponse get(PreferencesIdentity.Identity identity) {
        List<PreferencesResponse> rows = jdbc.query(
                "select commercial_notifications, daily_summary, inventory_alerts, version "
                        + "from bkp_user_preferences where company_code = ? and user_id = ?",
                (row, number) -> new PreferencesResponse(row.getBoolean(1), row.getBoolean(2),
                        row.getBoolean(3), row.getInt(4)),
                identity.companyCode(), identity.userId());
        return rows.isEmpty() ? new PreferencesResponse(false, false, false, null) : rows.get(0);
    }

    @Transactional
    public PreferencesResponse save(PreferencesIdentity.Identity identity, PreferencesRequest request) {
        if (request.version() == null) {
            try {
                jdbc.update("insert into bkp_user_preferences "
                                + "(company_code, user_id, commercial_notifications, daily_summary, inventory_alerts, version) "
                                + "values (?, ?, ?, ?, ?, 0)",
                        identity.companyCode(), identity.userId(), request.commercialNotifications(),
                        request.dailySummary(), request.inventoryAlerts());
            } catch (DataIntegrityViolationException ex) {
                throw conflict();
            }
            return new PreferencesResponse(request.commercialNotifications(), request.dailySummary(), request.inventoryAlerts(), 0);
        }
        int updated = jdbc.update("update bkp_user_preferences set commercial_notifications = ?, daily_summary = ?, "
                        + "inventory_alerts = ?, version = version + 1 where company_code = ? and user_id = ? and version = ?",
                request.commercialNotifications(), request.dailySummary(), request.inventoryAlerts(),
                identity.companyCode(), identity.userId(), request.version());
        if (updated != 1) { throw conflict(); }
        return new PreferencesResponse(request.commercialNotifications(), request.dailySummary(),
                request.inventoryAlerts(), request.version() + 1);
    }

    private ResponseStatusException conflict() {
        return new ResponseStatusException(HttpStatus.CONFLICT, "Preferences changed; reload and retry");
    }
}
