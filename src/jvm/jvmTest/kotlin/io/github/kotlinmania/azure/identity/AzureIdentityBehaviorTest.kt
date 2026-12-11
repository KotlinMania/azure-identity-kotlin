package io.github.kotlinmania.azure.identity

import com.sun.net.httpserver.HttpServer
import io.github.kotlinmania.azure.identity.credentials.chainedtokencredential.ChainedTokenCredential as RawChainedTokenCredential
import io.github.kotlinmania.azure.identity.errors.CredentialUnavailableError
import io.github.kotlinmania.azure.identity.msal.utils.deserializeAuthenticationRecord
import io.github.kotlinmania.azure.identity.msal.utils.getMSALLogLevel
import io.github.kotlinmania.azure.identity.msal.utils.serializeAuthenticationRecord
import io.github.kotlinmania.azure.identity.regionalauthority.calculateRegionalAuthority
import io.github.kotlinmania.azure.identity.util.tenantidutils.checkTenantId
import io.github.kotlinmania.azure.identity.util.tenantidutils.resolveTenantId
import io.github.kotlinmania.tsruntime.JsThrownException
import io.github.kotlinmania.tsruntime.Value
import io.github.kotlinmania.tsruntime.createClientLogger
import io.github.kotlinmania.tsruntime.getValue
import io.github.kotlinmania.tsruntime.invokeMethod
import io.github.kotlinmania.tsruntime.jsThrow
import io.github.kotlinmania.tsruntime.makeTsObject
import io.github.kotlinmania.tsruntime.process
import io.github.kotlinmania.tsruntime.registerJvmHostPlatform
import io.github.kotlinmania.tsruntime.setValue
import java.net.InetSocketAddress
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class AzureIdentityBehaviorTest {
    @Test
    fun chainedTokenCredentialFallsBackOnCredentialUnavailable() {
        registerJvmHostPlatform()
        val unavailableCred =
            makeTsObject(
                ref = "UnavailableCred",
                invokeFn = { m, _ ->
                    if (m.toJsString() == "getToken") {
                        jsThrow(CredentialUnavailableError.new(listOf(Value.Str("not configured"))))
                    }
                    Value.Null
                },
                getFn = { k ->
                    if (k.toJsString() == "constructor") {
                        Value.Map(linkedMapOf("name" to Value.Str("UnavailableCred")))
                    } else {
                        Value.Null
                    }
                },
                setFn = { _, _ -> },
            )
        val workingCred =
            makeTsObject(
                ref = "WorkingCred",
                invokeFn = { m, _ ->
                    if (m.toJsString() == "getToken") {
                        Value.Map(
                            linkedMapOf(
                                "token" to Value.Str("eyJ.real-fallback-token.sig"),
                                "expiresOnTimestamp" to Value.Int(1_900_000_000_000L),
                            ),
                        )
                    } else {
                        Value.Null
                    }
                },
                getFn = { k ->
                    if (k.toJsString() == "constructor") {
                        Value.Map(linkedMapOf("name" to Value.Str("WorkingCred")))
                    } else {
                        Value.Null
                    }
                },
                setFn = { _, _ -> },
            )

        val chain = RawChainedTokenCredential.new(listOf(unavailableCred, workingCred))
        val token = invokeMethod(chain, "getToken", listOf(Value.Str("https://management.azure.com/.default"), Value.Null))
        assertEquals("eyJ.real-fallback-token.sig", getValue(token, Value.Str("token")).toJsString())
        assertEquals(1_900_000_000_000L, getValue(token, Value.Str("expiresOnTimestamp")).asI64())
    }

    @Test
    fun tenantIdValidationAndRegionalAuthorityAndAuthRecordRoundTrip() {
        registerJvmHostPlatform()
        val logger = createClientLogger(Value.Str("test"))
        checkTenantId(logger, Value.Str("72f988bf-86f1-41af-91ab-2d7cd011db47"))
        assertFailsWith<JsThrownException> {
            checkTenantId(logger, Value.Str("bad tenant / invalid!"))
        }
        assertEquals(
            "72f988bf-86f1-41af-91ab-2d7cd011db47",
            resolveTenantId(logger, Value.Str("72f988bf-86f1-41af-91ab-2d7cd011db47"), Value.Null).toJsString(),
        )
        assertEquals("common", resolveTenantId(logger, Value.Null, Value.Str("custom-client-id")).toJsString())

        setValue(process.env, Value.Str("AZURE_REGIONAL_AUTHORITY_NAME"), Value.Str("westus2"))
        try {
            assertEquals("westus2", calculateRegionalAuthority(Value.Null).toJsString())
        } finally {
            process.clearEnvOverrides()
        }

        val record =
            Value.Map(
                linkedMapOf(
                    "authority" to Value.Str("https://login.microsoftonline.com"),
                    "homeAccountId" to Value.Str("uid.utid"),
                    "tenantId" to Value.Str("tenant-1"),
                    "username" to Value.Str("user@contoso.com"),
                    "clientId" to Value.Str("client-1"),
                    "version" to Value.Str("1.0"),
                ),
            )
        val serialized = serializeAuthenticationRecord(record)
        assertTrue(serialized.toJsString().contains("\"version\":\"1.0\""))
        val parsed = deserializeAuthenticationRecord(serialized)
        assertEquals("user@contoso.com", getValue(parsed, Value.Str("username")).toJsString())
        assertEquals("tenant-1", getValue(parsed, Value.Str("tenantId")).toJsString())

        assertTrue(getMSALLogLevel(Value.Str("error")) != Value.Null)
    }

    @Test
    fun stronglyTypedChainedAndManagedIdentityFacadesWorkEndToEnd() {
        registerJvmHostPlatform()

        // 1. Strongly-typed ChainedTokenCredential facade falling back to second Kotlin TokenCredential
        val failingCred =
            object : TokenCredential {
                override fun getToken(
                    scopes: List<String>,
                    options: TokenRequestContext?,
                ): AccessToken? {
                    jsThrow(CredentialUnavailableError.new(listOf(Value.Str("unavailable in test"))))
                }
            }
        val staticCred =
            object : TokenCredential {
                override fun getToken(
                    scopes: List<String>,
                    options: TokenRequestContext?,
                ): AccessToken =
                    AccessToken(
                        token = "eyJ.typed-facade-token.sig",
                        expiresOnTimestamp = 1_950_000_000_000L,
                    )
            }
        val typedChain = ChainedTokenCredential(failingCred, staticCred)
        val chainedToken = typedChain.getToken("https://management.azure.com/.default")
        assertNotNull(chainedToken)
        assertEquals("eyJ.typed-facade-token.sig", chainedToken.token)
        assertEquals(1_950_000_000_000L, chainedToken.expiresOnTimestamp)

        // 2. Strongly-typed ManagedIdentityCredential facade calling MSAL -> real loopback HTTP App Service MSI
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/msi/token") { ex ->
            val expiresOn = (System.currentTimeMillis() / 1000L) + 3600L
            val body =
                """{"access_token":"eyJ.azure-identity-msi.sig","expires_on":"$expiresOn","resource":"https://management.azure.com","token_type":"Bearer"}"""
            val bytes = body.encodeToByteArray()
            ex.responseHeaders.add("Content-Type", "application/json")
            ex.sendResponseHeaders(200, bytes.size.toLong())
            ex.responseBody.use { it.write(bytes) }
        }
        server.start()
        try {
            val port = server.address.port
            setValue(process.env, Value.Str("IDENTITY_ENDPOINT"), Value.Str("http://127.0.0.1:$port/msi/token"))
            setValue(process.env, Value.Str("IDENTITY_HEADER"), Value.Str("azure-identity-secret"))
            val mic = ManagedIdentityCredential(clientId = "44444444-4444-4444-4444-444444444444")
            val msiToken = mic.getToken("https://management.azure.com/.default")
            assertNotNull(msiToken, "ManagedIdentityCredential.getToken must acquire real token from loopback MSI")
            assertEquals("eyJ.azure-identity-msi.sig", msiToken.token)
            assertTrue(msiToken.expiresOnTimestamp > 0L)
        } finally {
            process.clearEnvOverrides()
            server.stop(0)
        }
    }
}
