package ec.com.smx.bkp.controller.preferences;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

/** Preferences of the authenticated user; null version means no persisted record yet. */
public record PreferencesRequest(
        @NotNull Boolean commercialNotifications,
        @NotNull Boolean dailySummary,
        @NotNull Boolean inventoryAlerts,
        @PositiveOrZero Integer version) {}
