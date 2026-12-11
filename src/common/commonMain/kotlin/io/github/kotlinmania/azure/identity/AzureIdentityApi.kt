package io.github.kotlinmania.azure.identity

import io.github.kotlinmania.azure.identity.credentials.chainedtokencredential.ChainedTokenCredential as RawChainedTokenCredential
import io.github.kotlinmania.azure.identity.credentials.clientsecretcredential.ClientSecretCredential as RawClientSecretCredential
import io.github.kotlinmania.azure.identity.credentials.defaultazurecredential.DefaultAzureCredential as RawDefaultAzureCredential
import io.github.kotlinmania.azure.identity.credentials.managedidentitycredential.index.ManagedIdentityCredential as RawManagedIdentityCredential
import io.github.kotlinmania.tsruntime.Value
import io.github.kotlinmania.tsruntime.getValue
import io.github.kotlinmania.tsruntime.invokeMethod
import io.github.kotlinmania.tsruntime.makeTsObject
import io.github.kotlinmania.tsruntime.setValue

public data class AccessToken(
    public val token: String,
    public val expiresOnTimestamp: Long,
    public val refreshAfterTimestamp: Long? = null,
    public val tokenType: String = "Bearer",
)

public data class TokenRequestContext(
    public val scopes: List<String>,
    public val tenantId: String? = null,
    public val claims: String? = null,
    public val enableCae: Boolean = false,
)

public interface TokenCredential {
    public fun getToken(
        scopes: List<String>,
        options: TokenRequestContext? = null,
    ): AccessToken?

    public fun getToken(scope: String): AccessToken? = getToken(listOf(scope), null)
}

public data class ManagedIdentityCredentialOptions(
    public val clientId: String? = null,
    public val resourceId: String? = null,
    public val objectId: String? = null,
)

internal fun accessTokenFromRaw(raw: Value): AccessToken? {
    if (raw is Value.Null) return null
    val tok = getValue(raw, Value.Str("token"))
    if (tok is Value.Null) return null
    val exp = getValue(raw, Value.Str("expiresOnTimestamp")).toJsDouble().toLong()
    val refresh = getValue(raw, Value.Str("refreshAfterTimestamp")).let { if (it is Value.Null) null else it.toJsDouble().toLong() }
    val typ = getValue(raw, Value.Str("tokenType")).let { if (it is Value.Null) "Bearer" else it.toJsString() }
    return AccessToken(token = tok.toJsString(), expiresOnTimestamp = exp, refreshAfterTimestamp = refresh, tokenType = typ)
}

internal fun accessTokenToRaw(token: AccessToken?): Value {
    if (token == null) return Value.Null
    val m = Value.mapNew()
    setValue(m, Value.Str("token"), Value.Str(token.token))
    setValue(m, Value.Str("expiresOnTimestamp"), Value.Int(token.expiresOnTimestamp))
    token.refreshAfterTimestamp?.let { setValue(m, Value.Str("refreshAfterTimestamp"), Value.Int(it)) }
    setValue(m, Value.Str("tokenType"), Value.Str(token.tokenType))
    return m
}

internal fun optionsToRaw(options: TokenRequestContext?): Value {
    if (options == null) return Value.mapNew()
    val m = Value.mapNew()
    options.tenantId?.let { setValue(m, Value.Str("tenantId"), Value.Str(it)) }
    options.claims?.let { setValue(m, Value.Str("claims"), Value.Str(it)) }
    setValue(m, Value.Str("enableCae"), Value.Bool(options.enableCae))
    return m
}

internal fun tokenCredentialToRaw(cred: TokenCredential): Value =
    makeTsObject(
        ref = cred,
        invokeFn = { m, a ->
            when (m.toJsString()) {
                "getToken" -> {
                    val rawScopes = getValue(a, Value.Int(0L))
                    val scopes =
                        when (rawScopes) {
                            is Value.Array -> rawScopes.items.map { it.toJsString() }
                            is Value.Str -> listOf(rawScopes.value)
                            else -> emptyList()
                        }
                    accessTokenToRaw(cred.getToken(scopes, null))
                }
                else -> Value.Null
            }
        },
        getFn = { k ->
            if (k.toJsString() == "constructor") {
                Value.Map(linkedMapOf("name" to Value.Str(cred::class.simpleName ?: "TokenCredential")))
            } else {
                Value.Null
            }
        },
        setFn = { _, _ -> },
    )

/**
 * Strongly-typed idiomatic Kotlin facade over the transpiled `@azure/identity` [RawManagedIdentityCredential].
 */
public open class ManagedIdentityCredential(
    public val options: ManagedIdentityCredentialOptions = ManagedIdentityCredentialOptions(),
) : TokenCredential {
    public constructor(clientId: String) : this(ManagedIdentityCredentialOptions(clientId = clientId))

    public val rawInstance: Value

    init {
        val opts = Value.mapNew()
        options.clientId?.let { setValue(opts, Value.Str("clientId"), Value.Str(it)) }
        options.resourceId?.let { setValue(opts, Value.Str("resourceId"), Value.Str(it)) }
        options.objectId?.let { setValue(opts, Value.Str("objectId"), Value.Str(it)) }
        rawInstance = RawManagedIdentityCredential.new(listOf(opts))
    }

    override fun getToken(
        scopes: List<String>,
        options: TokenRequestContext?,
    ): AccessToken? {
        val scopesVal =
            if (scopes.size == 1) {
                Value.Str(scopes[0])
            } else {
                Value.Array(scopes.map { Value.Str(it) }.toMutableList())
            }
        val raw = invokeMethod(rawInstance, "getToken", listOf(scopesVal, optionsToRaw(options)))
        return accessTokenFromRaw(raw)
    }
}

/**
 * Strongly-typed idiomatic Kotlin facade over the transpiled `@azure/identity` [RawClientSecretCredential].
 */
public open class ClientSecretCredential(
    public val tenantId: String,
    public val clientId: String,
    clientSecret: String,
    public val additionallyAllowedTenants: List<String> = emptyList(),
) : TokenCredential {
    public val rawInstance: Value

    init {
        val opts = Value.mapNew()
        if (additionallyAllowedTenants.isNotEmpty()) {
            setValue(opts, Value.Str("additionallyAllowedTenants"), Value.Array(additionallyAllowedTenants.map { Value.Str(it) }.toMutableList()))
        }
        rawInstance = RawClientSecretCredential.new(listOf(Value.Str(tenantId), Value.Str(clientId), Value.Str(clientSecret), opts))
    }

    override fun getToken(
        scopes: List<String>,
        options: TokenRequestContext?,
    ): AccessToken? {
        val scopesVal = Value.Array(scopes.map { Value.Str(it) }.toMutableList())
        val raw = invokeMethod(rawInstance, "getToken", listOf(scopesVal, optionsToRaw(options)))
        return accessTokenFromRaw(raw)
    }
}

/**
 * Strongly-typed idiomatic Kotlin facade over the transpiled `@azure/identity` [RawChainedTokenCredential].
 */
public open class ChainedTokenCredential(
    vararg sources: TokenCredential,
) : TokenCredential {
    public val rawInstance: Value = RawChainedTokenCredential.new(sources.map { tokenCredentialToRaw(it) })

    override fun getToken(
        scopes: List<String>,
        options: TokenRequestContext?,
    ): AccessToken? {
        val scopesVal = Value.Array(scopes.map { Value.Str(it) }.toMutableList())
        val raw = invokeMethod(rawInstance, "getToken", listOf(scopesVal, optionsToRaw(options)))
        return accessTokenFromRaw(raw)
    }
}

/**
 * Strongly-typed idiomatic Kotlin facade over the transpiled `@azure/identity` [RawDefaultAzureCredential].
 */
public open class DefaultAzureCredential(
    public val tenantId: String? = null,
    public val managedIdentityClientId: String? = null,
) : TokenCredential {
    public val rawInstance: Value

    init {
        val opts = Value.mapNew()
        tenantId?.let { setValue(opts, Value.Str("tenantId"), Value.Str(it)) }
        managedIdentityClientId?.let { setValue(opts, Value.Str("managedIdentityClientId"), Value.Str(it)) }
        rawInstance = RawDefaultAzureCredential.new(listOf(opts))
    }

    override fun getToken(
        scopes: List<String>,
        options: TokenRequestContext?,
    ): AccessToken? {
        val scopesVal = Value.Array(scopes.map { Value.Str(it) }.toMutableList())
        val raw = invokeMethod(rawInstance, "getToken", listOf(scopesVal, optionsToRaw(options)))
        return accessTokenFromRaw(raw)
    }
}
