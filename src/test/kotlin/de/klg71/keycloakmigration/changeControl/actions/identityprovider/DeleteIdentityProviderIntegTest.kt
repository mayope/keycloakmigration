package de.klg71.keycloakmigration.changeControl.actions.identityprovider

import de.klg71.keycloakmigration.AbstractIntegrationTest
import de.klg71.keycloakmigration.keycloakapi.KeycloakClient
import de.klg71.keycloakmigration.keycloakapi.model.AddIdentityProvider
import org.assertj.core.api.Assertions.assertThat
import org.junit.Test
import org.koin.core.component.inject

class DeleteIdentityProviderIntegTest : AbstractIntegrationTest() {

    val client by inject<KeycloakClient>()

    @Test
    fun testDeleteIdentityProvider() {
        val config = mapOf(
            "authorizationUrl" to "https://testUrl",
            "tokenUrl" to "https://testUrl",
            "issuer" to "issuer",
            "defaultScopes" to "scope1,scope2"
        )
        AddIdentityProviderAction(
            testRealm, "test", "keycloak-oidc", config, displayName = "displayName", true, true, true, true,
            "first broker login", ""
        ).executeIt()

        assertThat(client.identityProviders(testRealm).size).isOne()
        DeleteIdentityProviderAction(testRealm, "test").executeIt()
        assertThat(client.identityProviders(testRealm).size).isZero()
    }

    @Test
    fun testDeleteIdentityProvider_not_existing() {
        assertThat(client.identityProviders(testRealm).size).isZero()
        DeleteIdentityProviderAction(testRealm, "test").executeIt()
        assertThat(client.identityProviders(testRealm).size).isZero()
    }

    @Test
    fun testDeleteIdentityProvider_undoKeepsTopLevelFields() {
        val config = mapOf(
            "authorizationUrl" to "https://testUrl",
            "tokenUrl" to "https://testUrl"
        )
        // All three set away from their defaults, so the undo has to restore each of them
        client.addIdentityProvider(
            AddIdentityProvider(
                "keycloak-oidc", "test", null, true, config, false, false, false, "first broker login", "",
                hideOnLogin = true, addReadTokenRoleOnCreate = true, authenticateByDefault = true
            ), testRealm
        )
        val created = client.identityProvider(testRealm, "test")
        assertThat(created.hideOnLogin).isTrue()
        assertThat(created.addReadTokenRoleOnCreate).isTrue()
        assertThat(created.authenticateByDefault).isTrue()

        val deleteAction = DeleteIdentityProviderAction(testRealm, "test")
        deleteAction.executeIt()
        deleteAction.undoIt()

        val restored = client.identityProvider(testRealm, "test")
        assertThat(restored.hideOnLogin).isTrue()
        assertThat(restored.addReadTokenRoleOnCreate).isTrue()
        assertThat(restored.authenticateByDefault).isTrue()
    }
}
