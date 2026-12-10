package de.klg71.keycloakmigration.changeControl.actions.identityprovider

import de.klg71.keycloakmigration.AbstractIntegrationTest
import de.klg71.keycloakmigration.changeControl.actions.MigrationException
import de.klg71.keycloakmigration.keycloakapi.KeycloakClient
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.Test
import org.koin.core.component.inject

class UpdateKeycloakIdentityProviderIntegTest : AbstractIntegrationTest() {

    val client by inject<KeycloakClient>()

    @Test
    fun testUpdateKeycloakIdentityProvider() {
        val authUrl = "https://testUrl"
        val tokenUrl = "https://tokenUrl"
        val clientId = "clientId"
        val clientSecret = "clientSecret"
        val issuer = "issuer"
        val issuerNew = "issuer new"
        val scopes = listOf("scope1", "scope2")
        val config = mapOf(
            "authorizationUrl" to authUrl,
            "tokenUrl" to tokenUrl,
            "issuer" to issuerNew,
            "defaultScope" to "scope1,scope2"
        )
        AddKeycloakIdentityProviderAction(
            testRealm, "test", authUrl, tokenUrl, clientId, clientSecret, displayName = "displayName",
            defaultScopes = scopes, issuer = issuer
        ).executeIt()
        UpdateKeycloakIdentityProviderAction(
            testRealm, "test", displayName = "displayName new", issuer = issuerNew
        ).executeIt()

        val identityProvider = client.identityProvider(
            testRealm, "test"
        )

        assertThat(identityProvider.alias).isEqualTo("test")
        assertThat(identityProvider.providerId).isEqualTo("keycloak-oidc")
        assertThat(identityProvider.displayName).isEqualTo("displayName new")
        assertThat(identityProvider.enabled).isEqualTo(true)
        assertThat(identityProvider.trustEmail).isEqualTo(false)
        assertThat(identityProvider.storeToken).isEqualTo(false)
        assertThat(identityProvider.linkOnly).isEqualTo(false)
        assertThat(identityProvider.firstBrokerLoginFlowAlias).isEqualTo("first broker login")
        assertThat(identityProvider.postBrokerLoginFlowAlias).isEqualTo("")
        config.forEach {
            assertThat(identityProvider.config).containsEntry(it.key, it.value)
        }
    }

    @Test
    fun testUpdateKeycloakIdentityProvider_keepsHideOnLogin() {
        AddKeycloakIdentityProviderAction(
            testRealm, "test", "https://testUrl", "https://tokenUrl", "clientId", "clientSecret",
            hideOnLoginPage = true
        ).executeIt()
        assertThat(client.identityProvider(testRealm, "test").hideOnLogin).isTrue()

        UpdateKeycloakIdentityProviderAction(testRealm, "test", syncMode = "FORCE").executeIt()

        val updated = client.identityProvider(testRealm, "test")
        assertThat(updated.config).containsEntry("syncMode", "FORCE")
        assertThat(updated.hideOnLogin).isTrue()
    }

    @Test
    fun testUpdateKeycloakIdentityProvider_hideOnLogin() {
        AddKeycloakIdentityProviderAction(
            testRealm, "test", "https://testUrl", "https://tokenUrl", "clientId", "clientSecret",
            hideOnLogin = true
        ).executeIt()
        val added = client.identityProvider(testRealm, "test")
        assertThat(added.hideOnLogin).isTrue()
        assertThat(added.config).doesNotContainKey("hideOnLoginPage")

        UpdateKeycloakIdentityProviderAction(testRealm, "test", hideOnLogin = false).executeIt()
        assertThat(client.identityProvider(testRealm, "test").hideOnLogin).isFalse()

        UpdateKeycloakIdentityProviderAction(testRealm, "test", hideOnLoginPage = true).executeIt()
        assertThat(client.identityProvider(testRealm, "test").hideOnLogin).isTrue()
    }

    @Test
    fun testUpdateKeycloakIdentityProvider_undo() {
        val authUrl = "https://testUrl"
        val tokenUrl = "https://tokenUrl"
        val clientId = "clientId"
        val clientSecret = "clientSecret"
        val issuer = "issuer"
        val issuerNew = "issuer new"
        val scopes = listOf("scope1", "scope2")
        val config = mapOf(
            "authorizationUrl" to authUrl,
            "tokenUrl" to tokenUrl,
            "issuer" to issuer,
            "defaultScope" to "scope1,scope2"
        )
        AddKeycloakIdentityProviderAction(
            testRealm, "test", authUrl, tokenUrl, clientId, clientSecret, displayName = "displayName",
            defaultScopes = scopes, issuer = issuer
        ).executeIt()
        val updateAction = UpdateKeycloakIdentityProviderAction(
            testRealm, "test", authUrl, tokenUrl, clientId, clientSecret, displayName = "displayName new",
            defaultScopes = scopes, issuer = issuerNew
        )
        updateAction.executeIt()
        updateAction.undoIt()

        val identityProvider = client.identityProvider(
            testRealm, "test"
        )

        assertThat(identityProvider.alias).isEqualTo("test")
        assertThat(identityProvider.providerId).isEqualTo("keycloak-oidc")
        assertThat(identityProvider.displayName).isEqualTo("displayName")
        assertThat(identityProvider.enabled).isEqualTo(true)
        assertThat(identityProvider.trustEmail).isEqualTo(false)
        assertThat(identityProvider.storeToken).isEqualTo(false)
        assertThat(identityProvider.linkOnly).isEqualTo(false)
        assertThat(identityProvider.firstBrokerLoginFlowAlias).isEqualTo("first broker login")
        assertThat(identityProvider.postBrokerLoginFlowAlias).isEqualTo("")
        config.forEach {
            assertThat(identityProvider.config).containsEntry(it.key, it.value)
        }
    }

    @Test
    fun testUpdateKeycloakIdentityProvider_not_existing() {
        val authUrl = "https://testUrl"
        val tokenUrl = "https://tokenUrl"
        val clientId = "clientId"
        val clientSecret = "clientSecret"

        assertThatThrownBy {
            UpdateKeycloakIdentityProviderAction(
                testRealm, "test", authUrl, tokenUrl, clientId, clientSecret, displayName = "displayName"
            ).executeIt()
        }.isInstanceOf(MigrationException::class.java)
            .hasMessage("Identity Provider with alias: test does not exist in realm: test!")

    }
}
