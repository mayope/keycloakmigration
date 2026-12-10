package de.klg71.keycloakmigration.changeControl.actions.identityprovider

import de.klg71.keycloakmigration.changeControl.actions.Action
import de.klg71.keycloakmigration.changeControl.actions.MigrationException
import de.klg71.keycloakmigration.keycloakapi.KeycloakApiException
import de.klg71.keycloakmigration.keycloakapi.identityProviderExistsByAlias
import de.klg71.keycloakmigration.keycloakapi.isSuccessful
import de.klg71.keycloakmigration.keycloakapi.model.AddIdentityProvider
import de.klg71.keycloakmigration.keycloakapi.model.LEGACY_HIDE_ON_LOGIN
import de.klg71.keycloakmigration.keycloakapi.model.resolveHideOnLogin

@Suppress("LongParameterList")
class AddIdentityProviderAction(
    realm: String? = null,
    private val alias: String,
    private val providerId: String,
    private val config: Map<String, String>,
    private val displayName: String = "",
    private val enabled: Boolean = true,
    private val trustEmail: Boolean = false,
    private val storeToken: Boolean = false,
    private val linkOnly: Boolean = false,
    private val firstBrokerLoginFlowAlias: String = "first broker login",
    private val postBrokerLoginFlowAlias: String = "",
    private val hideOnLogin: Boolean? = null,
) : Action(realm) {


    override fun execute() {
        if (client.identityProviderExistsByAlias(alias, realm())) {
            throw MigrationException("Identity Provider with alias: $alias already exists in realm: ${realm()}!")
        }
        warnIfLegacyHideOnLogin()
        client.addIdentityProvider(addIdentityProvider(), realm()).apply {
            if (!isSuccessful()) {
                throw KeycloakApiException(this.body().asReader().readText(),status())
            }
        }
    }

    private fun addIdentityProvider(): AddIdentityProvider =
        AddIdentityProvider(
            providerId, alias, displayName, enabled, config - LEGACY_HIDE_ON_LOGIN, trustEmail, storeToken, linkOnly,
            firstBrokerLoginFlowAlias, postBrokerLoginFlowAlias,
            hideOnLogin = resolveHideOnLogin(hideOnLogin, config)
        )

    private fun warnIfLegacyHideOnLogin() {
        if (LEGACY_HIDE_ON_LOGIN in config) {
            LOG.warn("$alias: hideOnLoginPage is deprecated, use hideOnLogin. Keycloak 26.0.0 moved the setting " +
                "out of the identity provider's config.")
        }
    }

    override fun undo() {
        client.identityProviders(realm()).find {
            it.alias == alias
        }?.let {
            client.deleteIdentityProvider(realm(), it.alias)
        }
    }


    override fun name() = "AddIdentityProvider $alias"

}
