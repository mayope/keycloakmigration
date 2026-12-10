package de.klg71.keycloakmigration.keycloakapi.model

/**
 * Keycloak's config key for hiding an identity provider on the login page before 26.0.0, which moved it to the
 * top-level `hideOnLogin`. Keycloak still reads the key on a write, after the field, so it is deprecated but works.
 */
const val LEGACY_HIDE_ON_LOGIN = "hideOnLoginPage"

/** The `hideOnLogin` to write: the field if given, else the deprecated config key. */
fun resolveHideOnLogin(hideOnLogin: Boolean?, config: Map<String, String>?): Boolean? =
    hideOnLogin ?: config?.get(LEGACY_HIDE_ON_LOGIN)?.toBoolean()
