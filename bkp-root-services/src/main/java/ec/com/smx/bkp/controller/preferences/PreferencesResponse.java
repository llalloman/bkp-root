package ec.com.smx.bkp.controller.preferences;

/** Version is null until the first successful save. */
public record PreferencesResponse(
        boolean commercialNotifications,
        boolean dailySummary,
        boolean inventoryAlerts,
        Integer version) {}
