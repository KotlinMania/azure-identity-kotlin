// port-lint: source msal/nodeFlows/msalClient.rs
package io.github.kotlinmania.azure.identity.msal.nodeflows.msalclient

import io.github.kotlinmania.azure.identity.client.identityclient.IdentityClient
import io.github.kotlinmania.azure.identity.errors.AuthenticationRequiredError
import io.github.kotlinmania.azure.identity.msal.nodeflows.msalplugins.MSAL_PLUGINS
import io.github.kotlinmania.azure.identity.msal.utils.defaultLoggerCallback
import io.github.kotlinmania.azure.identity.msal.utils.ensureValidMsalToken
import io.github.kotlinmania.azure.identity.msal.utils.getAuthority
import io.github.kotlinmania.azure.identity.msal.utils.getKnownAuthorities
import io.github.kotlinmania.azure.identity.msal.utils.getMSALLogLevel
import io.github.kotlinmania.azure.identity.msal.utils.handleMsalError
import io.github.kotlinmania.azure.identity.msal.utils.msalToPublic
import io.github.kotlinmania.azure.identity.msal.utils.publicToMsal
import io.github.kotlinmania.azure.identity.regionalauthority.calculateRegionalAuthority
import io.github.kotlinmania.azure.identity.util.authorityhost.getAuthorityHost
import io.github.kotlinmania.azure.identity.util.logging.credentialLogger
import io.github.kotlinmania.azure.identity.util.logging.formatSuccess
import io.github.kotlinmania.azure.identity.util.tenantidutils.resolveTenantId
import io.github.kotlinmania.msal.node.client.confidentialclientapplication.ConfidentialClientApplication
import io.github.kotlinmania.msal.node.client.publicclientapplication.PublicClientApplication
import io.github.kotlinmania.rustlang.alloc.alloc.Global
import io.github.kotlinmania.rustlang.alloc.string.RustAllocString
import io.github.kotlinmania.rustlang.alloc.vec.Vec
import io.github.kotlinmania.rustlang.core.clone.clone
import io.github.kotlinmania.tsruntime.*
import io.github.kotlinmania.tsruntime.ALL_OPERATION_METHODS
import io.github.kotlinmania.tsruntime.AUTH_TYPE_IS_NOT_SUPPORTED
import io.github.kotlinmania.tsruntime.AbortController
import io.github.kotlinmania.tsruntime.AbortError
import io.github.kotlinmania.tsruntime.AdaptiveCardGenerator
import io.github.kotlinmania.tsruntime.AdaptiveCardUpdateStrategy
import io.github.kotlinmania.tsruntime.AdmZip
import io.github.kotlinmania.tsruntime.Ajv
import io.github.kotlinmania.tsruntime.ApiSpecErrorType
import io.github.kotlinmania.tsruntime.AppManifestUtils
import io.github.kotlinmania.tsruntime.AsyncLocalStorage
import io.github.kotlinmania.tsruntime.Base64
import io.github.kotlinmania.tsruntime.BigInt
import io.github.kotlinmania.tsruntime.BlobServiceClient
import io.github.kotlinmania.tsruntime.Buffer
import io.github.kotlinmania.tsruntime.CONVERT_SWAGGER_TO_OPEN_API
import io.github.kotlinmania.tsruntime.Client
import io.github.kotlinmania.tsruntime.Cryptr
import io.github.kotlinmania.tsruntime.Date
import io.github.kotlinmania.tsruntime.DeclarativeAgentManifestConverter
import io.github.kotlinmania.tsruntime.DeclarativeAgentManifestWrapper
import io.github.kotlinmania.tsruntime.DeclarativeCopilotCapabilityName
import io.github.kotlinmania.tsruntime.Error
import io.github.kotlinmania.tsruntime.FormData
import io.github.kotlinmania.tsruntime.Handlebars
import io.github.kotlinmania.tsruntime.Headers
import io.github.kotlinmania.tsruntime.HttpsProxyAgent
import io.github.kotlinmania.tsruntime.IndentationText
import io.github.kotlinmania.tsruntime.Infinity
import io.github.kotlinmania.tsruntime.JSON
import io.github.kotlinmania.tsruntime.M365SpecParserConstantString
import io.github.kotlinmania.tsruntime.M365SpecParserUtils
import io.github.kotlinmania.tsruntime.MISSING_OPERATION_ID
import io.github.kotlinmania.tsruntime.ManagementApiVersions
import io.github.kotlinmania.tsruntime.ManifestFileNotFoundError
import io.github.kotlinmania.tsruntime.ManifestFileReferenceOutsideManifestDirectoryError
import io.github.kotlinmania.tsruntime.ManifestInvalidFunctionError
import io.github.kotlinmania.tsruntime.ManifestInvalidFunctionParameterError
import io.github.kotlinmania.tsruntime.ManifestMissingEnvironmentVariablesError
import io.github.kotlinmania.tsruntime.ManifestReadFileError
import io.github.kotlinmania.tsruntime.ManifestType
import io.github.kotlinmania.tsruntime.ManifestUnsupportedFileFormatError
import io.github.kotlinmania.tsruntime.ManifestUtil
import io.github.kotlinmania.tsruntime.Math
import io.github.kotlinmania.tsruntime.Number
import io.github.kotlinmania.tsruntime.OPEN_API31CONVERT_TO30
import io.github.kotlinmania.tsruntime.OPERATION_ID_CONTAINS_SPECIAL_CHARACTERS
import io.github.kotlinmania.tsruntime.Object
import io.github.kotlinmania.tsruntime.OpenApiSpecVersion
import io.github.kotlinmania.tsruntime.Project
import io.github.kotlinmania.tsruntime.Promise
import io.github.kotlinmania.tsruntime.Proxy
import io.github.kotlinmania.tsruntime.REGISTRATION_ID_POSTFIX
import io.github.kotlinmania.tsruntime.ResourceManagementClient
import io.github.kotlinmania.tsruntime.RestError
import io.github.kotlinmania.tsruntime.SSEClientTransport
import io.github.kotlinmania.tsruntime.ServiceClient
import io.github.kotlinmania.tsruntime.SpecParser
import io.github.kotlinmania.tsruntime.SpecParserError
import io.github.kotlinmania.tsruntime.StorageManagementClient
import io.github.kotlinmania.tsruntime.StreamableHTTPClientTransport
import io.github.kotlinmania.tsruntime.SubscriptionClient
import io.github.kotlinmania.tsruntime.Symbol
import io.github.kotlinmania.tsruntime.SyntaxError
import io.github.kotlinmania.tsruntime.SyntaxKind
import io.github.kotlinmania.tsruntime.TeamsManifestConverter
import io.github.kotlinmania.tsruntime.TeamsManifestWrapper
import io.github.kotlinmania.tsruntime.TextDecoder
import io.github.kotlinmania.tsruntime.TunnelManagementHttpClient
import io.github.kotlinmania.tsruntime.URL
import io.github.kotlinmania.tsruntime.URLSearchParams
import io.github.kotlinmania.tsruntime.ValidationStatus
import io.github.kotlinmania.tsruntime.Value
import io.github.kotlinmania.tsruntime.VariableDeclarationKind
import io.github.kotlinmania.tsruntime.WeakMap
import io.github.kotlinmania.tsruntime.WeakSet
import io.github.kotlinmania.tsruntime.WebSiteManagementClient
import io.github.kotlinmania.tsruntime.X509Certificate
import io.github.kotlinmania.tsruntime.asn1
import io.github.kotlinmania.tsruntime.assign
import io.github.kotlinmania.tsruntime.axiosModule
import io.github.kotlinmania.tsruntime.axiosRetry
import io.github.kotlinmania.tsruntime.basename
import io.github.kotlinmania.tsruntime.cancelToken
import io.github.kotlinmania.tsruntime.checkServerUrl
import io.github.kotlinmania.tsruntime.computeArtifactDigest
import io.github.kotlinmania.tsruntime.consumerOperation
import io.github.kotlinmania.tsruntime.cp
import io.github.kotlinmania.tsruntime.deepDiff
import io.github.kotlinmania.tsruntime.deflateSync
import io.github.kotlinmania.tsruntime.detectPort
import io.github.kotlinmania.tsruntime.dirname
import io.github.kotlinmania.tsruntime.dotenv
import io.github.kotlinmania.tsruntime.draft6MetaSchema
import io.github.kotlinmania.tsruntime.ensureSymlink
import io.github.kotlinmania.tsruntime.eol
import io.github.kotlinmania.tsruntime.escape
import io.github.kotlinmania.tsruntime.expandEnvironmentVariable
import io.github.kotlinmania.tsruntime.expandFileFunctionMacros
import io.github.kotlinmania.tsruntime.extname
import io.github.kotlinmania.tsruntime.extract
import io.github.kotlinmania.tsruntime.finished
import io.github.kotlinmania.tsruntime.fromJSON
import io.github.kotlinmania.tsruntime.getAuthArray
import io.github.kotlinmania.tsruntime.getEnvironmentVariables
import io.github.kotlinmania.tsruntime.getKiotaTree
import io.github.kotlinmania.tsruntime.getSafeRegistrationIdEnvName
import io.github.kotlinmania.tsruntime.getUri
import io.github.kotlinmania.tsruntime.glob
import io.github.kotlinmania.tsruntime.https
import io.github.kotlinmania.tsruntime.iconv
import io.github.kotlinmania.tsruntime.ignore
import io.github.kotlinmania.tsruntime.intersects
import io.github.kotlinmania.tsruntime.isAPIKeyAuthButNotInCookie
import io.github.kotlinmania.tsruntime.isAxiosError
import io.github.kotlinmania.tsruntime.isBearerTokenAuth
import io.github.kotlinmania.tsruntime.isCancel
import io.github.kotlinmania.tsruntime.isOAuthWithAuthCodeFlow
import io.github.kotlinmania.tsruntime.jsString
import io.github.kotlinmania.tsruntime.jsonPermissionList
import io.github.kotlinmania.tsruntime.kiota
import io.github.kotlinmania.tsruntime.klaw
import io.github.kotlinmania.tsruntime.load
import io.github.kotlinmania.tsruntime.lt
import io.github.kotlinmania.tsruntime.maxSatisfying
import io.github.kotlinmania.tsruntime.md
import io.github.kotlinmania.tsruntime.mime
import io.github.kotlinmania.tsruntime.mkdirs
import io.github.kotlinmania.tsruntime.nodeFs
import io.github.kotlinmania.tsruntime.officeAddinProject
import io.github.kotlinmania.tsruntime.parseHTML
import io.github.kotlinmania.tsruntime.parseYaml
import io.github.kotlinmania.tsruntime.pathExistsSync
import io.github.kotlinmania.tsruntime.pathToFileURL
import io.github.kotlinmania.tsruntime.pki
import io.github.kotlinmania.tsruntime.posix
import io.github.kotlinmania.tsruntime.privateKeyFromPem
import io.github.kotlinmania.tsruntime.promisify
import io.github.kotlinmania.tsruntime.resolveEnv
import io.github.kotlinmania.tsruntime.resolveManifest
import io.github.kotlinmania.tsruntime.rpj
import io.github.kotlinmania.tsruntime.setKiotaConfig
import io.github.kotlinmania.tsruntime.shellQuote
import io.github.kotlinmania.tsruntime.storageConfigArgs
import io.github.kotlinmania.tsruntime.stream
import io.github.kotlinmania.tsruntime.structuredClone
import io.github.kotlinmania.tsruntime.tmp
import io.github.kotlinmania.tsruntime.tsRequire
import io.github.kotlinmania.tsruntime.updateFirstLetter
import io.github.kotlinmania.tsruntime.uuidValidate
import io.github.kotlinmania.tsruntime.uuidv4
import io.github.kotlinmania.tsruntime.v4
import io.github.kotlinmania.tsruntime.valid
import io.github.kotlinmania.tsruntime.writeToPath
import io.github.kotlinmania.tsruntime.xml2js

/**
 * * The default logger used if no logger was passed in by the credential.
 */
public val MSAL_LOGGER: Value = credentialLogger(Value.Str("MsalClient"), Value.Null)

/**
 * * Represents the options for acquiring a token using flows that support silent authentication.
 */
public open class GetTokenWithSilentAuthOptions(
    public var disableAutomaticAuthentication: Boolean?,
    public var tsData: Value,
) {
    public open fun clone(): GetTokenWithSilentAuthOptions = GetTokenWithSilentAuthOptions(disableAutomaticAuthentication, tsData)

    override fun toString(): String = "GetTokenWithSilentAuthOptions(disableAutomaticAuthentication=$disableAutomaticAuthentication, tsData=$tsData)"

    public companion object
}

/**
 * * Represents the options for acquiring a token interactively.
 */
public open class GetTokenInteractiveOptions internal constructor(
    parentWindowHandleCtorArg: Vec<UByte, Global>?,
    public var browserCustomizationOptions: Value,
    public var loginHint: RustAllocString?,
) {
    public var parentWindowHandle: Vec<UByte, Global>? = parentWindowHandleCtorArg
        internal set

    public open fun clone(): GetTokenInteractiveOptions = GetTokenInteractiveOptions(parentWindowHandle, browserCustomizationOptions, loginHint)

    override fun toString(): String = "GetTokenInteractiveOptions(parentWindowHandle=$parentWindowHandle, browserCustomizationOptions=$browserCustomizationOptions, loginHint=$loginHint)"

    public companion object {
        public operator fun invoke(
            parentWindowHandle: Vec<UByte, Global>?,
            browserCustomizationOptions: Value,
            loginHint: RustAllocString?,
        ): GetTokenInteractiveOptions = GetTokenInteractiveOptions(
            parentWindowHandleCtorArg = parentWindowHandle,
            browserCustomizationOptions = browserCustomizationOptions,
            loginHint = loginHint,
        )
    }
}

/**
 * * Represents a client for interacting with the Microsoft Authentication Library (MSAL).
 */
public interface MsalClient {
    public fun getTokenOnBehalfOf(scopes: Vec<RustAllocString, Global>, userAssertionToken: RustAllocString, clientCredentials: Value, options: Value): Value

    public fun getTokenByInteractiveRequest(scopes: Vec<RustAllocString, Global>, options: GetTokenInteractiveOptions): Value

    public fun getTokenByUsernamePassword(scopes: Vec<RustAllocString, Global>, username: RustAllocString, password: RustAllocString, options: Value): Value

    public fun getTokenByDeviceCode(scopes: Vec<RustAllocString, Global>, userPromptCallback: Value, options: GetTokenWithSilentAuthOptions?): Value

    public fun getTokenByClientCertificate(scopes: Vec<RustAllocString, Global>, certificate: Value, options: Value): Value

    public fun getTokenByClientAssertion(scopes: Vec<RustAllocString, Global>, clientAssertion: Value, options: Value): Value

    public fun getTokenByClientSecret(scopes: Vec<RustAllocString, Global>, clientSecret: RustAllocString, options: Value): Value

    public fun getTokenByAuthorizationCode(scopes: Vec<RustAllocString, Global>, redirectUri: RustAllocString, authorizationCode: RustAllocString, clientSecret: RustAllocString?, options: GetTokenWithSilentAuthOptions?): Value

    public fun getActiveAccount(): Value

    public fun getBrokeredToken(scopes: Vec<RustAllocString, Global>, useDefaultBrokerAccount: Boolean, options: GetTokenInteractiveOptions?): Value
}

/**
 * * Represents the options for configuring the MsalClient.
 */
public open class MsalClientOptions(
    public var brokerOptions: Value,
    public var tokenCachePersistenceOptions: Value,
    public var isVSCodeCredential: Boolean?,
    public var authorityHost: RustAllocString?,
    public var loggingOptions: Value,
    public var disableInstanceDiscovery: Boolean?,
    public var logger: Value,
    public var authenticationRecord: Value,
) {
    public open fun clone(): MsalClientOptions = MsalClientOptions(brokerOptions, tokenCachePersistenceOptions, isVSCodeCredential, authorityHost, loggingOptions, disableInstanceDiscovery, logger, authenticationRecord)

    override fun toString(): String = "MsalClientOptions(brokerOptions=$brokerOptions, tokenCachePersistenceOptions=$tokenCachePersistenceOptions, isVSCodeCredential=$isVSCodeCredential, authorityHost=$authorityHost, loggingOptions=$loggingOptions, disableInstanceDiscovery=$disableInstanceDiscovery, logger=$logger, authenticationRecord=$authenticationRecord)"

    public companion object
}

/**
 * * Generates the configuration for MSAL (Microsoft Authentication Library).
 * *
 * * @param clientId - The client ID of the application.
 * * @param  tenantId - The tenant ID of the Azure Active Directory.
 * * @param  msalClientOptions - Optional. Additional options for creating the MSAL client.
 * * @returns  The MSAL configuration object.
 */
public fun generateMsalConfiguration(clientId: Value, tenantId: Value, msalClientOptions: Value): Value {
    var msalClientOptions1 = msalClientOptions
    if (isNull(msalClientOptions1)) {
        msalClientOptions1 = Value.from(Value.mapNew())
    }
    val resolvedTenant: Value = resolveTenantId(coalesce(getValue(msalClientOptions1, Value.Str("logger")), MSAL_LOGGER), tenantId, clientId)
    val authority: Value = getAuthority(resolvedTenant, getAuthorityHost(msalClientOptions1))
    var httpClient =
        IdentityClient.new(listOf(Value.from(run {
            val m201 = Value.mapNew()
            mergeObject(m201, (msalClientOptions1))
            setValue(m201, Value.Str("authorityHost"), Value.from(authority.clone()))
            setValue(m201, Value.Str("loggingOptions"), Value.from(getValue(msalClientOptions1, Value.Str("loggingOptions"))))
            m201
        })))
    var msalConfig: Value = run {
        val m202 = Value.mapNew()
        setValue(m202, Value.Str("auth"), Value.from(run {
            val m203 = Value.mapNew()
            setValue(m203, Value.Str("clientId"), Value.from(clientId.clone()))
            setValue(m203, Value.Str("authority"), Value.from(authority.clone()))
            setValue(m203, Value.Str("knownAuthorities"), Value.from(getKnownAuthorities(resolvedTenant, authority, getValue(msalClientOptions1, Value.Str("disableInstanceDiscovery")))))
            m203
        }))
        setValue(m202, Value.Str("system"), Value.from(run {
            val m204 = Value.mapNew()
            setValue(m204, Value.Str("networkClient"), Value.from(httpClient.clone()))
            setValue(m204, Value.Str("loggerOptions"), Value.from(run {
                val m205 = Value.mapNew()
                setValue(m205, Value.Str("loggerCallback"), Value.from(defaultLoggerCallback(coalesce(getValue(msalClientOptions1, Value.Str("logger")), MSAL_LOGGER), Value.Null)))
                setValue(m205, Value.Str("logLevel"), Value.from(getMSALLogLevel(getLogLevel())))
                setValue(m205, Value.Str("piiLoggingEnabled"), Value.from(getValue(getValue(msalClientOptions1, Value.Str("loggingOptions")), Value.Str("enableUnsafeSupportLogging"))))
                m205
            }))
            m204
        }))
        m202
    }
    return Value.Map(msalConfig)
}

/**
 * * Represents the state necessary for the MSAL (Microsoft Authentication Library) client to operate.
 * * This includes the MSAL configuration, cached account information, Azure region, and a flag to disable automatic authentication.
 */
public open class MsalClientState(
    public var msalConfig: Value,
    public var cachedAccount: Value,
    public var pluginConfiguration: Value,
    public var cachedClaims: RustAllocString?,
    public var logger: Value,
) {
    public open fun clone(): MsalClientState = MsalClientState(msalConfig, cachedAccount, pluginConfiguration, cachedClaims, logger)

    override fun toString(): String = "MsalClientState(msalConfig=$msalConfig, cachedAccount=$cachedAccount, pluginConfiguration=$pluginConfiguration, cachedClaims=$cachedClaims, logger=$logger)"

    public companion object
}

/**
 * * Creates an instance of the MSAL (Microsoft Authentication Library) client.
 * *
 * * @param clientId - The client ID of the application.
 * * @param tenantId - The tenant ID of the Azure Active Directory.
 * * @param createMsalClientOptions - Optional. Additional options for creating the MSAL client.
 * * @returns An instance of the MSAL client.
 * *
 * * @public
 */
public fun createMsalClient(clientId: Value, tenantId: Value, createMsalClientOptions: Value): Value {
    var createMsalClientOptions1 = createMsalClientOptions
    if (isNull(createMsalClientOptions1)) {
        createMsalClientOptions1 = Value.from(Value.mapNew())
    }
    var getPublicApp: Value = Value.Null
    var getConfidentialApp: Value = Value.Null
    var getTokenSilent: Value = Value.Null
    var calculateRequestAuthority: Value = Value.Null
    var withSilentAuthentication: Value = Value.Null
    var getTokenByClientSecret: Value = Value.Null
    var getTokenByClientAssertion: Value = Value.Null
    var getTokenByClientCertificate: Value = Value.Null
    var getTokenByDeviceCode: Value = Value.Null
    var getTokenByUsernamePassword: Value = Value.Null
    var getActiveAccount: Value = Value.Null
    var getTokenByAuthorizationCode: Value = Value.Null
    var getTokenOnBehalfOf: Value = Value.Null
    var createBaseInteractiveRequest: Value = Value.Null
    var getBrokeredTokenInternal: Value = Value.Null
    var getBrokeredToken: Value = Value.Null
    var getTokenByInteractiveRequest: Value = Value.Null
    var state: Value = run {
        val m206 = Value.mapNew()
        setValue(m206, Value.Str("msalConfig"), Value.from(generateMsalConfiguration(clientId, tenantId, createMsalClientOptions1)))
        setValue(m206, Value.Str("cachedAccount"), Value.from((if (isTrue(getValue(createMsalClientOptions1, Value.Str("authenticationRecord")))) {
            publicToMsal(getValue(createMsalClientOptions1, Value.Str("authenticationRecord")))
        } else {
            Value.Null
        })))
        setValue(m206, Value.Str("pluginConfiguration"), Value.from(invokeMethod((MSAL_PLUGINS), "generatePluginConfiguration", listOf(Value.from(createMsalClientOptions1)))))
        setValue(m206, Value.Str("logger"), Value.from(coalesce(getValue(createMsalClientOptions1, Value.Str("logger")), MSAL_LOGGER)))
        m206
    }
    val publicApps = Value.mapNew()
    getPublicApp = Value.from(closure@{ options: Value ->
        var options1: Value =
            if (isNull(options)) {
                Value.from(Value.mapNew())
            } else {
                options
            }
        var appKey: Value =
            (if (isTrue(getValue(options1, Value.Str("enableCae")))) {
                Value.Str("CAE")
            } else {
                Value.Str("default")
            })
        var publicClientApp: Value = publicApps.get(appKey)
        if (isTrue(publicClientApp)) {
            getValue(getValue(state, Value.Str("logger")), Value.Str("getToken")).info(Value.Str("Existing PublicClientApplication found in cache, returning it."))
            return@closure publicClientApp
        }
        // Initialize a new app and cache it
        getValue(getValue(state, Value.Str("logger")), Value.Str("getToken")).info(
            Value.strFrom(RustAllocString.from("Creating new PublicClientApplication with CAE " + ((if (isTrue(getValue(options1, Value.Str("enableCae")))) {
                Value.Str("enabled")
            } else {
                Value.Str("disabled")
            })) + ".")),
        )
        var cachePlugin: Value =
            (if (isTrue(getValue(options1, Value.Str("enableCae")))) {
                getValue(getValue(getValue(state, Value.Str("pluginConfiguration")), Value.Str("cache")), Value.Str("cachePluginCae"))
            } else {
                getValue(getValue(getValue(state, Value.Str("pluginConfiguration")), Value.Str("cache")), Value.Str("cachePlugin"))
            })
        setValue(getValue(getValue(state, Value.Str("msalConfig")), Value.Str("auth")), Value.Str("clientCapabilities"), (if (isTrue(getValue(options1, Value.Str("enableCae")))) {
            Value.arrayFrom(listOf(Value.from(Value.Str("cp1"))))
        } else {
            Value.Null
        }))
        publicClientApp = PublicClientApplication.new(listOf(Value.from(run {
            val m222 = Value.mapNew()
            mergeObject(m222, (getValue(state, Value.Str("msalConfig"))))
            setValue(m222, Value.Str("broker"), Value.from(run {
                val m223 = Value.mapNew()
                setValue(m223, Value.Str("nativeBrokerPlugin"), Value.from(getValue(getValue(getValue(state, Value.Str("pluginConfiguration")), Value.Str("broker")), Value.Str("nativeBrokerPlugin"))))
                m223
            }))
            setValue(m222, Value.Str("cache"), Value.from(run {
                val m224 = Value.mapNew()
                setValue(m224, Value.Str("cachePlugin"), Value.from(cachePlugin))
                m224
            }))
            m222
        })))
        publicApps.set(appKey, publicClientApp)
        return@closure publicClientApp
    })
    val confidentialApps = Value.mapNew()
    getConfidentialApp = Value.from(closure1@{ options: Value ->
        var options1: Value =
            if (isNull(options)) {
                Value.from(Value.mapNew())
            } else {
                options
            }
        var appKey: Value =
            (if (isTrue(getValue(options1, Value.Str("enableCae")))) {
                Value.Str("CAE")
            } else {
                Value.Str("default")
            })
        var confidentialClientApp: Value = confidentialApps.get(appKey)
        if (isTrue(confidentialClientApp)) {
            getValue(getValue(state, Value.Str("logger")), Value.Str("getToken")).info(Value.Str("Existing ConfidentialClientApplication found in cache, returning it."))
            return@closure1 confidentialClientApp
        }
        // Initialize a new app and cache it
        getValue(getValue(state, Value.Str("logger")), Value.Str("getToken")).info(
            Value.strFrom(RustAllocString.from("Creating new ConfidentialClientApplication with CAE " + ((if (isTrue(getValue(options1, Value.Str("enableCae")))) {
                Value.Str("enabled")
            } else {
                Value.Str("disabled")
            })) + ".")),
        )
        var cachePlugin: Value =
            (if (isTrue(getValue(options1, Value.Str("enableCae")))) {
                getValue(getValue(getValue(state, Value.Str("pluginConfiguration")), Value.Str("cache")), Value.Str("cachePluginCae"))
            } else {
                getValue(getValue(getValue(state, Value.Str("pluginConfiguration")), Value.Str("cache")), Value.Str("cachePlugin"))
            })
        setValue(getValue(getValue(state, Value.Str("msalConfig")), Value.Str("auth")), Value.Str("clientCapabilities"), (if (isTrue(getValue(options1, Value.Str("enableCae")))) {
            Value.arrayFrom(listOf(Value.from(Value.Str("cp1"))))
        } else {
            Value.Null
        }))
        confidentialClientApp = ConfidentialClientApplication.new(listOf(Value.from(run {
            val m240 = Value.mapNew()
            mergeObject(m240, (getValue(state, Value.Str("msalConfig"))))
            setValue(m240, Value.Str("broker"), Value.from(run {
                val m241 = Value.mapNew()
                setValue(m241, Value.Str("nativeBrokerPlugin"), Value.from(getValue(getValue(getValue(state, Value.Str("pluginConfiguration")), Value.Str("broker")), Value.Str("nativeBrokerPlugin"))))
                m241
            }))
            setValue(m240, Value.Str("cache"), Value.from(run {
                val m242 = Value.mapNew()
                setValue(m242, Value.Str("cachePlugin"), Value.from(cachePlugin))
                m242
            }))
            m240
        })))
        confidentialApps.set(appKey, confidentialClientApp)
        return@closure1 confidentialClientApp
    })
    getTokenSilent = Value.from(closure2@{ app: Value, scopes: Value, options: Value ->
        var options1: Value =
            if (isNull(options)) {
                Value.from(Value.mapNew())
            } else {
                options
            }
        if ((getValue(state, Value.Str("cachedAccount")) == Value.Null)) {
            getValue(getValue(state, Value.Str("logger")), Value.Str("getToken")).info(Value.Str("No cached account found in local state."))
            jsThrow(Value.from(AuthenticationRequiredError.new(listOf(Value.from(run {
                val m245 = Value.mapNew()
                setValue(m245, Value.Str("scopes"), Value.from(scopes.clone()))
                m245
            })))))
        }
        // Keep track and reuse the claims we received across challenges
        if (isTrue(getValue(options1, Value.Str("claims")))) {
            setValue(state, Value.Str("cachedClaims"), getValue(options1, Value.Str("claims")))
        }
        var silentRequest: Value = run {
            val m246 = Value.mapNew()
            setValue(m246, Value.Str("account"), Value.from(getValue(state, Value.Str("cachedAccount"))))
            setValue(m246, Value.Str("scopes"), Value.from(scopes.clone()))
            setValue(m246, Value.Str("claims"), Value.from(getValue(state, Value.Str("cachedClaims"))))
            m246
        }
        if (isTrue(getValue(getValue(getValue(state, Value.Str("pluginConfiguration")), Value.Str("broker")), Value.Str("isEnabled")))) {
            if (!isTrue(getValue(silentRequest, Value.Str("extraQueryParameters")))) {
                setValue(silentRequest, Value.Str("extraQueryParameters"), Value.mapNew())
            }
            if (isTrue(getValue(getValue(getValue(state, Value.Str("pluginConfiguration")), Value.Str("broker")), Value.Str("enableMsaPassthrough")))) {
                addElementToObject(getValue(silentRequest, Value.Str("extraQueryParameters")), Value.Str("msal_request_type"), Value.Str("consumer_passthrough"))
            }
        }
        if (isTrue(getValue(options1, Value.Str("proofOfPossessionOptions")))) {
            setValue(silentRequest, Value.Str("shrNonce"), getValue(getValue(options1, Value.Str("proofOfPossessionOptions")), Value.Str("nonce")))
            setValue(silentRequest, Value.Str("authenticationScheme"), Value.Str("pop"))
            setValue(silentRequest, Value.Str("resourceRequestMethod"), getValue(getValue(options1, Value.Str("proofOfPossessionOptions")), Value.Str("resourceRequestMethod")))
            setValue(silentRequest, Value.Str("resourceRequestUri"), getValue(getValue(options1, Value.Str("proofOfPossessionOptions")), Value.Str("resourceRequestUrl")))
        }
        getValue(getValue(state, Value.Str("logger")), Value.Str("getToken")).info(Value.Str("Attempting to acquire token silently"))
        var tryRet26: Value = Value.Null
        var tryDidRet26: Boolean = false
        val tryResult =
            tsTry(closure3@{
                tryRet26 = Value.from(invokeMethod((app), "acquireTokenSilent", listOf(Value.from(silentRequest))))
                tryDidRet26 = true
                return@closure3 Value.Null
            })
        if (tryResult != null) {
            val tryErr = tryResult
            val err: Value = tryErr.clone()
            jsThrow(handleMsalError(scopes, err, options1))
        }
        if (tryDidRet26) {
            return@closure2 tryRet26
        }
        return@closure2 Value.Null
    })
    calculateRequestAuthority = Value.from(closure4@{ options: Value ->
        if (isTrue(getValue(options, Value.Str("tenantId")))) {
            return@closure4 getAuthority(getValue(options, Value.Str("tenantId")), getAuthorityHost(createMsalClientOptions1))
        }
        return@closure4 getValue(getValue(getValue(state, Value.Str("msalConfig")), Value.Str("auth")), Value.Str("authority"))
    })
    withSilentAuthentication = Value.from(closure5@{ msalApp: Value, scopes: Value, options: Value, onAuthenticationRequired: Value ->
        var response: Value = Value.Null
        val tryResult =
            tsTry({
                response = getTokenSilent(msalApp, scopes, options)
            })
        if (tryResult != null) {
            val tryErr = tryResult
            val e: Value = tryErr.clone()
            if (!isEqual(getValue(e, Value.Str("name")), Value.Str("AuthenticationRequiredError"))) {
                jsThrow(e)
            }
            if (isTrue(getValue(options, Value.Str("disableAutomaticAuthentication")))) {
                jsThrow(Value.from(AuthenticationRequiredError.new(listOf(Value.from(run {
                    val m249 = Value.mapNew()
                    setValue(m249, Value.Str("scopes"), Value.from(scopes.clone()))
                    setValue(m249, Value.Str("getTokenOptions"), Value.from(options.clone()))
                    setValue(m249, Value.Str("message"), Value.from(Value.Str("Automatic authentication has been disabled. You may call the authentication() method.")))
                    m249
                })))))
            }
        }
        // Silent authentication failed
        if ((response == Value.Null)) {
            val tryResult1 =
                tsTry({
                    response = onAuthenticationRequired()
                })
            if (tryResult1 != null) {
                val tryErr1 = tryResult1
                val err: Value = tryErr1.clone()
                jsThrow(handleMsalError(scopes, err, options))
            }
        }
        // At this point we should have a token, process it
        ensureValidMsalToken(scopes, response, options)
        setValue(state, Value.Str("cachedAccount"), coalesce(getValue(response, Value.Str("account")), Value.Null))
        getValue(getValue(state, Value.Str("logger")), Value.Str("getToken")).info(formatSuccess(scopes))
        return@closure5 run {
            val m250 = Value.mapNew()
            setValue(m250, Value.Str("token"), Value.from(getValue(response, Value.Str("accessToken"))))
            setValue(m250, Value.Str("expiresOnTimestamp"), Value.from(getValue(response, Value.Str("expiresOn")).getTime()))
            setValue(m250, Value.Str("refreshAfterTimestamp"), Value.from(getValue(response, Value.Str("refreshOn")).getTime()))
            setValue(m250, Value.Str("tokenType"), Value.from(getValue(response, Value.Str("tokenType"))))
            m250
        }
    })
    getTokenByClientSecret = Value.from(closure6@{ scopes: Value, clientSecret: Value, options: Value ->
        var options1: Value =
            if (isNull(options)) {
                Value.from(Value.mapNew())
            } else {
                options
            }
        getValue(getValue(state, Value.Str("logger")), Value.Str("getToken")).info(Value.Str("Attempting to acquire token using client secret"))
        setValue(getValue(getValue(state, Value.Str("msalConfig")), Value.Str("auth")), Value.Str("clientSecret"), clientSecret)
        var msalApp: Value = getConfidentialApp(options1)
        var tryRet28: Value = Value.Null
        var tryDidRet28: Boolean = false
        val tryResult =
            tsTry(closure7@{
                var response: Value =
                    invokeMethod((msalApp), "acquireTokenByClientCredential", listOf(Value.from(run {
                        val m253 = Value.mapNew()
                        setValue(m253, Value.Str("scopes"), Value.from(scopes.clone()))
                        setValue(m253, Value.Str("authority"), Value.from(calculateRequestAuthority(options1)))
                        setValue(m253, Value.Str("azureRegion"), Value.from(calculateRegionalAuthority(Value.Null)))
                        setValue(m253, Value.Str("claims"), Value.from(getValue(options1, Value.Str("claims"))))
                        m253
                    })))
                ensureValidMsalToken(scopes, response, options1)
                getValue(getValue(state, Value.Str("logger")), Value.Str("getToken")).info(formatSuccess(scopes))
                tryRet28 = Value.from(run {
                    val m254 = Value.mapNew()
                    setValue(m254, Value.Str("token"), Value.from(getValue(response, Value.Str("accessToken"))))
                    setValue(m254, Value.Str("expiresOnTimestamp"), Value.from(getValue(response, Value.Str("expiresOn")).getTime()))
                    setValue(m254, Value.Str("refreshAfterTimestamp"), Value.from(getValue(response, Value.Str("refreshOn")).getTime()))
                    setValue(m254, Value.Str("tokenType"), Value.from(getValue(response, Value.Str("tokenType"))))
                    m254
                })
                tryDidRet28 = true
                return@closure7 Value.Null
            })
        if (tryResult != null) {
            val tryErr = tryResult
            val err: Value = tryErr.clone()
            jsThrow(handleMsalError(scopes, err, options1))
        }
        if (tryDidRet28) {
            return@closure6 tryRet28
        }
        return@closure6 Value.Null
    })
    getTokenByClientAssertion = Value.from(closure8@{ scopes: Value, clientAssertion: Value, options: Value ->
        var options1: Value =
            if (isNull(options)) {
                Value.from(Value.mapNew())
            } else {
                options
            }
        getValue(getValue(state, Value.Str("logger")), Value.Str("getToken")).info(Value.Str("Attempting to acquire token using client assertion"))
        setValue(getValue(getValue(state, Value.Str("msalConfig")), Value.Str("auth")), Value.Str("clientAssertion"), clientAssertion)
        var msalApp: Value = getConfidentialApp(options1)
        var tryRet30: Value = Value.Null
        var tryDidRet30: Boolean = false
        val tryResult =
            tsTry(closure9@{
                var response: Value =
                    invokeMethod((msalApp), "acquireTokenByClientCredential", listOf(Value.from(run {
                        val m257 = Value.mapNew()
                        setValue(m257, Value.Str("scopes"), Value.from(scopes.clone()))
                        setValue(m257, Value.Str("authority"), Value.from(calculateRequestAuthority(options1)))
                        setValue(m257, Value.Str("azureRegion"), Value.from(calculateRegionalAuthority(Value.Null)))
                        setValue(m257, Value.Str("claims"), Value.from(getValue(options1, Value.Str("claims"))))
                        setValue(m257, Value.Str("clientAssertion"), Value.from(clientAssertion.clone()))
                        m257
                    })))
                ensureValidMsalToken(scopes, response, options1)
                getValue(getValue(state, Value.Str("logger")), Value.Str("getToken")).info(formatSuccess(scopes))
                tryRet30 = Value.from(run {
                    val m258 = Value.mapNew()
                    setValue(m258, Value.Str("token"), Value.from(getValue(response, Value.Str("accessToken"))))
                    setValue(m258, Value.Str("expiresOnTimestamp"), Value.from(getValue(response, Value.Str("expiresOn")).getTime()))
                    setValue(m258, Value.Str("refreshAfterTimestamp"), Value.from(getValue(response, Value.Str("refreshOn")).getTime()))
                    setValue(m258, Value.Str("tokenType"), Value.from(getValue(response, Value.Str("tokenType"))))
                    m258
                })
                tryDidRet30 = true
                return@closure9 Value.Null
            })
        if (tryResult != null) {
            val tryErr = tryResult
            val err: Value = tryErr.clone()
            jsThrow(handleMsalError(scopes, err, options1))
        }
        if (tryDidRet30) {
            return@closure8 tryRet30
        }
        return@closure8 Value.Null
    })
    getTokenByClientCertificate = Value.from(closure10@{ scopes: Value, certificate: Value, options: Value ->
        var options1: Value =
            if (isNull(options)) {
                Value.from(Value.mapNew())
            } else {
                options
            }
        getValue(getValue(state, Value.Str("logger")), Value.Str("getToken")).info(Value.Str("Attempting to acquire token using client certificate"))
        setValue(getValue(getValue(state, Value.Str("msalConfig")), Value.Str("auth")), Value.Str("clientCertificate"), certificate)
        var msalApp: Value = getConfidentialApp(options1)
        var tryRet32: Value = Value.Null
        var tryDidRet32: Boolean = false
        val tryResult =
            tsTry(closure11@{
                var response: Value =
                    invokeMethod((msalApp), "acquireTokenByClientCredential", listOf(Value.from(run {
                        val m261 = Value.mapNew()
                        setValue(m261, Value.Str("scopes"), Value.from(scopes.clone()))
                        setValue(m261, Value.Str("authority"), Value.from(calculateRequestAuthority(options1)))
                        setValue(m261, Value.Str("azureRegion"), Value.from(calculateRegionalAuthority(Value.Null)))
                        setValue(m261, Value.Str("claims"), Value.from(getValue(options1, Value.Str("claims"))))
                        m261
                    })))
                ensureValidMsalToken(scopes, response, options1)
                getValue(getValue(state, Value.Str("logger")), Value.Str("getToken")).info(formatSuccess(scopes))
                tryRet32 = Value.from(run {
                    val m262 = Value.mapNew()
                    setValue(m262, Value.Str("token"), Value.from(getValue(response, Value.Str("accessToken"))))
                    setValue(m262, Value.Str("expiresOnTimestamp"), Value.from(getValue(response, Value.Str("expiresOn")).getTime()))
                    setValue(m262, Value.Str("refreshAfterTimestamp"), Value.from(getValue(response, Value.Str("refreshOn")).getTime()))
                    setValue(m262, Value.Str("tokenType"), Value.from(getValue(response, Value.Str("tokenType"))))
                    m262
                })
                tryDidRet32 = true
                return@closure11 Value.Null
            })
        if (tryResult != null) {
            val tryErr = tryResult
            val err: Value = tryErr.clone()
            jsThrow(handleMsalError(scopes, err, options1))
        }
        if (tryDidRet32) {
            return@closure10 tryRet32
        }
        return@closure10 Value.Null
    })
    getTokenByDeviceCode = Value.from(closure12@{ scopes: Value, deviceCodeCallback: Value, options: Value ->
        var options1: Value =
            if (isNull(options)) {
                Value.from(Value.mapNew())
            } else {
                options
            }
        getValue(getValue(state, Value.Str("logger")), Value.Str("getToken")).info(Value.Str("Attempting to acquire token using device code"))
        var msalApp: Value = getPublicApp(options1)
        return@closure12 withSilentAuthentication(msalApp, scopes, options1, Value.from(closure13@{
            var requestOptions: Value = run {
                val m264 = Value.mapNew()
                setValue(m264, Value.Str("scopes"), Value.from(scopes.clone()))
                setValue(m264, Value.Str("cancel"), Value.from(coalesce(getValue(getValue(options1, Value.Str("abortSignal")), Value.Str("aborted")), Value.Bool(false))))
                setValue(m264, Value.Str("deviceCodeCallback"), Value.from(deviceCodeCallback.clone()))
                setValue(m264, Value.Str("authority"), Value.from(calculateRequestAuthority(options1)))
                setValue(m264, Value.Str("claims"), Value.from(getValue(options1, Value.Str("claims"))))
                m264
            }
            var deviceCodeRequest: Value = invokeMethod((msalApp), "acquireTokenByDeviceCode", listOf(Value.from(requestOptions)))
            if (isTrue(getValue(options1, Value.Str("abortSignal")))) {
                invokeMethod((getValue(options1, Value.Str("abortSignal"))), "addEventListener", listOf(Value.from(Value.Str("abort")), Value.from(Value.from({
                    setValue(requestOptions, Value.Str("cancel"), Value.Bool(true))
                }))))
            }
            return@closure13 deviceCodeRequest
        }))
    })
    getTokenByUsernamePassword = Value.from(closure14@{ scopes: Value, username: Value, password: Value, options: Value ->
        var options1: Value =
            if (isNull(options)) {
                Value.from(Value.mapNew())
            } else {
                options
            }
        getValue(getValue(state, Value.Str("logger")), Value.Str("getToken")).info(Value.Str("Attempting to acquire token using username and password"))
        var msalApp: Value = getPublicApp(options1)
        return@closure14 withSilentAuthentication(msalApp, scopes, options1, Value.from(closure15@{
            var requestOptions: Value = run {
                val m266 = Value.mapNew()
                setValue(m266, Value.Str("scopes"), Value.from(scopes.clone()))
                setValue(m266, Value.Str("username"), Value.from(username.clone()))
                setValue(m266, Value.Str("password"), Value.from(password.clone()))
                setValue(m266, Value.Str("authority"), Value.from(calculateRequestAuthority(options1)))
                setValue(m266, Value.Str("claims"), Value.from(getValue(options1, Value.Str("claims"))))
                m266
            }
            return@closure15 invokeMethod((msalApp), "acquireTokenByUsernamePassword", listOf(Value.from(requestOptions)))
        }))
    })
    getActiveAccount = Value.from(closure16@{
        if (!isTrue(getValue(state, Value.Str("cachedAccount")))) {
            return@closure16 Value.Null
        }
        return@closure16 msalToPublic(clientId, getValue(state, Value.Str("cachedAccount")))
    })
    getTokenByAuthorizationCode = Value.from(closure17@{ scopes: Value, redirectUri: Value, authorizationCode: Value, clientSecret: Value, options: Value ->
        var options1: Value =
            if (isNull(options)) {
                Value.from(Value.mapNew())
            } else {
                options
            }
        getValue(getValue(state, Value.Str("logger")), Value.Str("getToken")).info(Value.Str("Attempting to acquire token using authorization code"))
        var msalApp: Value = Value.Null
        if (isTrue(clientSecret)) {
            // If a client secret is provided, we need to use a confidential client application
            // See https://learn.microsoft.com/entra/identity-platform/v2-oauth2-auth-code-flow#request-an-access-token-with-a-clientSecret
            setValue(getValue(getValue(state, Value.Str("msalConfig")), Value.Str("auth")), Value.Str("clientSecret"), clientSecret)
            msalApp = getConfidentialApp(options1)
        } else {
            msalApp = getPublicApp(options1)
        }
        return@closure17 withSilentAuthentication(msalApp, scopes, options1, Value.from(closure18@{
            return@closure18 invokeMethod((msalApp), "acquireTokenByCode", listOf(Value.from(run {
                val m268 = Value.mapNew()
                setValue(m268, Value.Str("scopes"), Value.from(scopes.clone()))
                setValue(m268, Value.Str("redirectUri"), Value.from(redirectUri.clone()))
                setValue(m268, Value.Str("code"), Value.from(authorizationCode.clone()))
                setValue(m268, Value.Str("authority"), Value.from(calculateRequestAuthority(options1)))
                setValue(m268, Value.Str("claims"), Value.from(getValue(options1, Value.Str("claims"))))
                m268
            })))
        }))
    })
    getTokenOnBehalfOf = Value.from(closure19@{ scopes: Value, userAssertionToken: Value, clientCredentials: Value, options: Value ->
        var options1: Value =
            if (isNull(options)) {
                Value.from(Value.mapNew())
            } else {
                options
            }
        getValue(MSAL_LOGGER, Value.Str("getToken")).info(Value.Str("Attempting to acquire token on behalf of another user"))
        if (
            when (clientCredentials) {
                is Value.Str -> true
                else -> false
            }
        ) {
            // Client secret
            getValue(MSAL_LOGGER, Value.Str("getToken")).info(Value.Str("Using client secret for on behalf of flow"))
            setValue(getValue(getValue(state, Value.Str("msalConfig")), Value.Str("auth")), Value.Str("clientSecret"), clientCredentials)
        } else if (false) {
            // Client Assertion
            getValue(MSAL_LOGGER, Value.Str("getToken")).info(Value.Str("Using client assertion callback for on behalf of flow"))
            setValue(getValue(getValue(state, Value.Str("msalConfig")), Value.Str("auth")), Value.Str("clientAssertion"), clientCredentials)
        } else {
            // Client certificate
            getValue(MSAL_LOGGER, Value.Str("getToken")).info(Value.Str("Using client certificate for on behalf of flow"))
            setValue(getValue(getValue(state, Value.Str("msalConfig")), Value.Str("auth")), Value.Str("clientCertificate"), clientCredentials)
        }
        var msalApp: Value = getConfidentialApp(options1)
        var tryRet34: Value = Value.Null
        var tryDidRet34: Boolean = false
        val tryResult =
            tsTry(closure20@{
                var response: Value =
                    invokeMethod((msalApp), "acquireTokenOnBehalfOf", listOf(Value.from(run {
                        val m271 = Value.mapNew()
                        setValue(m271, Value.Str("scopes"), Value.from(scopes.clone()))
                        setValue(m271, Value.Str("authority"), Value.from(calculateRequestAuthority(options1)))
                        setValue(m271, Value.Str("claims"), Value.from(getValue(options1, Value.Str("claims"))))
                        setValue(m271, Value.Str("oboAssertion"), Value.from(userAssertionToken.clone()))
                        m271
                    })))
                ensureValidMsalToken(scopes, response, options1)
                getValue(MSAL_LOGGER, Value.Str("getToken")).info(formatSuccess(scopes))
                tryRet34 = Value.from(run {
                    val m272 = Value.mapNew()
                    setValue(m272, Value.Str("token"), Value.from(getValue(response, Value.Str("accessToken"))))
                    setValue(m272, Value.Str("expiresOnTimestamp"), Value.from(getValue(response, Value.Str("expiresOn")).getTime()))
                    setValue(m272, Value.Str("refreshAfterTimestamp"), Value.from(getValue(response, Value.Str("refreshOn")).getTime()))
                    setValue(m272, Value.Str("tokenType"), Value.from(getValue(response, Value.Str("tokenType"))))
                    m272
                })
                tryDidRet34 = true
                return@closure20 Value.Null
            })
        if (tryResult != null) {
            val tryErr = tryResult
            val err: Value = tryErr.clone()
            jsThrow(handleMsalError(scopes, err, options1))
        }
        if (tryDidRet34) {
            return@closure19 tryRet34
        }
        return@closure19 Value.Null
    })
    createBaseInteractiveRequest = Value.from(closure21@{ scopes: Value, options: Value ->
        return@closure21 run {
            val m274 = Value.mapNew()
            setValue(m274, Value.Str("openBrowser"), Value.from({ url: Value ->
                var open: Value = (Value.Str("open"))
                invokeMethod((open), "default", listOf(Value.from(url)))
            }))
            setValue(m274, Value.Str("scopes"), Value.from(scopes.clone()))
            setValue(m274, Value.Str("authority"), Value.from(calculateRequestAuthority(options)))
            setValue(m274, Value.Str("claims"), Value.from(getValue(options, Value.Str("claims"))))
            setValue(m274, Value.Str("loginHint"), Value.from(getValue(options, Value.Str("loginHint"))))
            setValue(m274, Value.Str("errorTemplate"), Value.from(getValue(getValue(options, Value.Str("browserCustomizationOptions")), Value.Str("errorMessage"))))
            setValue(m274, Value.Str("successTemplate"), Value.from(getValue(getValue(options, Value.Str("browserCustomizationOptions")), Value.Str("successMessage"))))
            setValue(m274, Value.Str("prompt"), Value.from((if (isTrue(getValue(options, Value.Str("loginHint")))) {
                Value.Str("login")
            } else {
                Value.Str("select_account")
            })))
            m274
        }
    })
    getBrokeredTokenInternal = Value.from(closure22@{ scopes: Value, useDefaultBrokerAccount: Value, options: Value ->
        var options1: Value =
            if (isNull(options)) {
                Value.from(Value.mapNew())
            } else {
                options
            }
        MSAL_LOGGER.verbose(Value.Str("Authentication will resume through the broker"))
        var app: Value = getPublicApp(options1)
        var interactiveRequest: Value = createBaseInteractiveRequest(scopes, options1)
        if (isTrue(getValue(getValue(getValue(state, Value.Str("pluginConfiguration")), Value.Str("broker")), Value.Str("parentWindowHandle")))) {
            setValue(interactiveRequest, Value.Str("windowHandle"), Buffer.from(getValue(getValue(getValue(state, Value.Str("pluginConfiguration")), Value.Str("broker")), Value.Str("parentWindowHandle"))))
        } else {
            // this is a bug, as the pluginConfiguration handler should validate this case.
            MSAL_LOGGER.warning(Value.Str("Parent window handle is not specified for the broker. This may cause unexpected behavior. Please provide the parentWindowHandle."))
        }
        if (isTrue(getValue(getValue(getValue(state, Value.Str("pluginConfiguration")), Value.Str("broker")), Value.Str("enableMsaPassthrough")))) {
            addElementToObject((setValue(interactiveRequest, Value.Str("extraQueryParameters"), coalesce(getValue(interactiveRequest, Value.Str("extraQueryParameters")), Value.mapNew()))), Value.Str("msal_request_type"), Value.Str("consumer_passthrough"))
        }
        if (useDefaultBrokerAccount.asBool() == true) {
            setValue(interactiveRequest, Value.Str("prompt"), Value.Str("none"))
            MSAL_LOGGER.verbose(Value.Str("Attempting broker authentication using the default broker account"))
        } else {
            MSAL_LOGGER.verbose(Value.Str("Attempting broker authentication without the default broker account"))
        }
        if (isTrue(getValue(options1, Value.Str("proofOfPossessionOptions")))) {
            setValue(interactiveRequest, Value.Str("shrNonce"), getValue(getValue(options1, Value.Str("proofOfPossessionOptions")), Value.Str("nonce")))
            setValue(interactiveRequest, Value.Str("authenticationScheme"), Value.Str("pop"))
            setValue(interactiveRequest, Value.Str("resourceRequestMethod"), getValue(getValue(options1, Value.Str("proofOfPossessionOptions")), Value.Str("resourceRequestMethod")))
            setValue(interactiveRequest, Value.Str("resourceRequestUri"), getValue(getValue(options1, Value.Str("proofOfPossessionOptions")), Value.Str("resourceRequestUrl")))
        }
        var tryRet36: Value = Value.Null
        var tryDidRet36: Boolean = false
        val tryResult =
            tsTry(closure23@{
                tryRet36 = Value.from(invokeMethod((app), "acquireTokenInteractive", listOf(Value.from(interactiveRequest))))
                tryDidRet36 = true
                return@closure23 Value.Null
            })
        if (tryResult != null) {
            val tryErr = tryResult
            val e: Value = tryErr.clone()
            MSAL_LOGGER.verbose(Value.strFrom(RustAllocString.from("Failed to authenticate through the broker: " + (getValue(e, Value.Str("message"))))))
            if (isTrue(getValue(options1, Value.Str("disableAutomaticAuthentication")))) {
                jsThrow(Value.from(AuthenticationRequiredError.new(listOf(Value.from(run {
                    val m276 = Value.mapNew()
                    setValue(m276, Value.Str("scopes"), Value.from(scopes.clone()))
                    setValue(m276, Value.Str("getTokenOptions"), Value.from(options1.clone()))
                    setValue(m276, Value.Str("message"), Value.from(Value.Str("Cannot silently authenticate with default broker account.")))
                    m276
                })))))
            }
            // If we tried to use the default broker account and failed, fall back to interactive authentication
            if (useDefaultBrokerAccount.asBool() == true) {
                return@closure22 getBrokeredTokenInternal(scopes, Value.Bool(false), options1)
            } else {
                jsThrow(e)
            }
        }
        if (tryDidRet36) {
            return@closure22 tryRet36
        }
        return@closure22 Value.Null
    })
    getBrokeredToken = Value.from(closure24@{ scopes: Value, useDefaultBrokerAccount: Value, options: Value ->
        var options1: Value =
            if (isNull(options)) {
                Value.from(Value.mapNew())
            } else {
                options
            }
        getValue(MSAL_LOGGER, Value.Str("getToken")).info(Value.strFrom(RustAllocString.from("Attempting to acquire token using brokered authentication with useDefaultBrokerAccount: $useDefaultBrokerAccount")))
        var response: Value = getBrokeredTokenInternal(scopes, useDefaultBrokerAccount, options1)
        ensureValidMsalToken(scopes, response, options1)
        setValue(state, Value.Str("cachedAccount"), coalesce(getValue(response, Value.Str("account")), Value.Null))
        getValue(getValue(state, Value.Str("logger")), Value.Str("getToken")).info(formatSuccess(scopes))
        return@closure24 run {
            val m278 = Value.mapNew()
            setValue(m278, Value.Str("token"), Value.from(getValue(response, Value.Str("accessToken"))))
            setValue(m278, Value.Str("expiresOnTimestamp"), Value.from(getValue(response, Value.Str("expiresOn")).getTime()))
            setValue(m278, Value.Str("refreshAfterTimestamp"), Value.from(getValue(response, Value.Str("refreshOn")).getTime()))
            setValue(m278, Value.Str("tokenType"), Value.from(getValue(response, Value.Str("tokenType"))))
            m278
        }
    })
    getTokenByInteractiveRequest = Value.from(closure25@{ scopes: Value, options: Value ->
        var options1: Value =
            if (isNull(options)) {
                Value.from(Value.mapNew())
            } else {
                options
            }
        getValue(MSAL_LOGGER, Value.Str("getToken")).info(Value.Str("Attempting to acquire token interactively"))
        var app: Value = getPublicApp(options1)
        return@closure25 withSilentAuthentication(app, scopes, options1, Value.from(closure26@{
            var interactiveRequest: Value = createBaseInteractiveRequest(scopes, options1)
            if (isTrue(getValue(getValue(getValue(state, Value.Str("pluginConfiguration")), Value.Str("broker")), Value.Str("isEnabled")))) {
                return@closure26 getBrokeredTokenInternal(scopes, coalesce(getValue(getValue(getValue(state, Value.Str("pluginConfiguration")), Value.Str("broker")), Value.Str("useDefaultBrokerAccount")), Value.Bool(false)), options1)
            }
            if (isTrue(getValue(options1, Value.Str("proofOfPossessionOptions")))) {
                setValue(interactiveRequest, Value.Str("shrNonce"), getValue(getValue(options1, Value.Str("proofOfPossessionOptions")), Value.Str("nonce")))
                setValue(interactiveRequest, Value.Str("authenticationScheme"), Value.Str("pop"))
                setValue(interactiveRequest, Value.Str("resourceRequestMethod"), getValue(getValue(options1, Value.Str("proofOfPossessionOptions")), Value.Str("resourceRequestMethod")))
                setValue(interactiveRequest, Value.Str("resourceRequestUri"), getValue(getValue(options1, Value.Str("proofOfPossessionOptions")), Value.Str("resourceRequestUrl")))
            }
            return@closure26 invokeMethod((app), "acquireTokenInteractive", listOf(Value.from(interactiveRequest)))
        }))
    })
    return run {
        val m279 = Value.mapNew()
        setValue(m279, Value.Str("getActiveAccount"), Value.from(getActiveAccount.clone()))
        setValue(m279, Value.Str("getBrokeredToken"), Value.from(getBrokeredToken.clone()))
        setValue(m279, Value.Str("getTokenByClientSecret"), Value.from(getTokenByClientSecret.clone()))
        setValue(m279, Value.Str("getTokenByClientAssertion"), Value.from(getTokenByClientAssertion.clone()))
        setValue(m279, Value.Str("getTokenByClientCertificate"), Value.from(getTokenByClientCertificate.clone()))
        setValue(m279, Value.Str("getTokenByDeviceCode"), Value.from(getTokenByDeviceCode.clone()))
        setValue(m279, Value.Str("getTokenByUsernamePassword"), Value.from(getTokenByUsernamePassword.clone()))
        setValue(m279, Value.Str("getTokenByAuthorizationCode"), Value.from(getTokenByAuthorizationCode.clone()))
        setValue(m279, Value.Str("getTokenOnBehalfOf"), Value.from(getTokenOnBehalfOf.clone()))
        setValue(m279, Value.Str("getTokenByInteractiveRequest"), Value.from(getTokenByInteractiveRequest.clone()))
        m279
    }
}
