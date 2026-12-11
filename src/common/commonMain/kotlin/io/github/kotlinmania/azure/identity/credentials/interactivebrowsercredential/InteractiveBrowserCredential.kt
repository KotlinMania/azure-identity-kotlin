// port-lint: source credentials/interactiveBrowserCredential.rs
package io.github.kotlinmania.azure.identity.credentials.interactivebrowsercredential

import io.github.kotlinmania.azure.identity.constants.DEVELOPER_SIGN_ON_CLIENT_ID
import io.github.kotlinmania.azure.identity.msal.nodeflows.msalclient.createMsalClient
import io.github.kotlinmania.azure.identity.util.logging.credentialLogger
import io.github.kotlinmania.azure.identity.util.processmultitenantrequest.processMultiTenantRequest
import io.github.kotlinmania.azure.identity.util.scopeutils.ensureScopes
import io.github.kotlinmania.azure.identity.util.tenantidutils.resolveAdditionallyAllowedTenantIds
import io.github.kotlinmania.azure.identity.util.tenantidutils.resolveTenantId
import io.github.kotlinmania.azure.identity.util.tracing.TRACING_CLIENT
import io.github.kotlinmania.rustlang.alloc.string.RustAllocString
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

public val LOGGER: Value = credentialLogger(Value.Str("InteractiveBrowserCredential"), Value.Null)

public open class InteractiveBrowserCredential(
    public var tenantId: Value,
    public var additionallyAllowedTenantIds: Value,
    public var msalClient: Value,
    public var disableAutomaticAuthentication: Value,
    public var browserCustomizationOptions: Value,
    public var loginHint: Value,
    internal var constructor: Value,
) {
    public open fun clone(): InteractiveBrowserCredential = InteractiveBrowserCredential(tenantId, additionallyAllowedTenantIds, msalClient, disableAutomaticAuthentication, browserCustomizationOptions, loginHint, constructor)

    override fun toString(): String = "InteractiveBrowserCredential(tenantId=$tenantId, additionallyAllowedTenantIds=$additionallyAllowedTenantIds, msalClient=$msalClient, disableAutomaticAuthentication=$disableAutomaticAuthentication, browserCustomizationOptions=$browserCustomizationOptions, loginHint=$loginHint, constructor=$constructor)"

    public open fun constructor(ctorArgs: List<Value>) {
        val options: Value = getArg(ctorArgs, 0, Value.Null)
        this.tenantId = resolveTenantId(LOGGER, getValue(options, Value.Str("tenantId")), getValue(options, Value.Str("clientId")))
        this.additionallyAllowedTenantIds = resolveAdditionallyAllowedTenantIds(getValue(options, Value.Str("additionallyAllowedTenants")))
        var msalClientOptions: Value = run {
            val m88 = Value.mapNew()
            mergeObject(m88, (options))
            setValue(m88, Value.Str("logger"), Value.from(LOGGER.clone()))
            m88
        }
        val ibcNodeOptions: Value = options.clone()
        this.browserCustomizationOptions = getValue(ibcNodeOptions, Value.Str("browserCustomizationOptions"))
        this.loginHint = getValue(ibcNodeOptions, Value.Str("loginHint"))
        if (isTrue(getValue(getValue(ibcNodeOptions, Value.Str("brokerOptions")), Value.Str("enabled")))) {
            if (!isTrue(getValue(getValue(ibcNodeOptions, Value.Str("brokerOptions")), Value.Str("parentWindowHandle")))) {
                jsThrow(Value.Str("In order to do WAM authentication, `parentWindowHandle` under `brokerOptions` is a required parameter"))
            } else {
                setValue(msalClientOptions, Value.Str("brokerOptions"), run {
                    val m89 = Value.mapNew()
                    setValue(m89, Value.Str("enabled"), Value.from(Value.Bool(true)))
                    setValue(m89, Value.Str("parentWindowHandle"), Value.from(getValue(getValue(ibcNodeOptions, Value.Str("brokerOptions")), Value.Str("parentWindowHandle"))))
                    setValue(m89, Value.Str("legacyEnableMsaPassthrough"), Value.from(getValue(getValue(ibcNodeOptions, Value.Str("brokerOptions")), Value.Str("legacyEnableMsaPassthrough"))))
                    setValue(m89, Value.Str("useDefaultBrokerAccount"), Value.from(getValue(getValue(ibcNodeOptions, Value.Str("brokerOptions")), Value.Str("useDefaultBrokerAccount"))))
                    m89
                })
            }
        }
        this.msalClient = createMsalClient(coalesce(getValue(options, Value.Str("clientId")), DEVELOPER_SIGN_ON_CLIENT_ID), this.tenantId, msalClientOptions)
        this.disableAutomaticAuthentication = getValue(options, Value.Str("disableAutomaticAuthentication"))
    }

    /**
     * * Authenticates with Microsoft Entra ID and returns an access token if successful.
     * * If authentication fails, a (@link CredentialUnavailableError) will be thrown with the details of the failure.
     * *
     * * If the user provided the option `disableAutomaticAuthentication`,
     * * once the token can't be retrieved silently,
     * * this method won't attempt to request user interaction to retrieve the token.
     * *
     * * @param scopes - The list of scopes for which the token will have access.
     * * @param options - The options used to configure any requests this
     * *                TokenCredential implementation might make.
     */
    public open fun getToken(scopes: Value, options: Value): Value {
        var options1 = options
        if (isNull(options1)) {
            options1 = Value.from(Value.mapNew())
        }
        return invokeMethod((TRACING_CLIENT), "withSpan", listOf(Value.from(Value.strFrom(RustAllocString.from((getValue(this.constructor, Value.Str("name"))).toString() + ".getToken"))), Value.from(options1), Value.from(Value.from(closure@{ newOptions: Value ->
            setValue(newOptions, Value.Str("tenantId"), processMultiTenantRequest(this.tenantId, newOptions, this.additionallyAllowedTenantIds, LOGGER))
            var arrayScopes: Value = ensureScopes(scopes)
            return@closure invokeMethod((this.msalClient), "getTokenByInteractiveRequest", listOf(Value.from(arrayScopes), Value.from(run {
                val m90 = Value.mapNew()
                mergeObject(m90, (newOptions))
                setValue(m90, Value.Str("disableAutomaticAuthentication"), Value.from(this.disableAutomaticAuthentication))
                setValue(m90, Value.Str("browserCustomizationOptions"), Value.from(this.browserCustomizationOptions))
                setValue(m90, Value.Str("loginHint"), Value.from(this.loginHint))
                m90
            })))
        }))))
    }

    /**
     * * Authenticates with Microsoft Entra ID and returns an access token if successful.
     * * If authentication fails, a (@link CredentialUnavailableError) will be thrown with the details of the failure.
     * *
     * * If the token can't be retrieved silently, this method will always generate a challenge for the user.
     * *
     * * On Node.js, this credential has [Proof Key for Code Exchange (PKCE)](https://datatracker.ietf.org/doc/html/rfc7636) enabled by default.
     * * PKCE is a security feature that mitigates authentication code interception attacks.
     * *
     * * @param scopes - The list of scopes for which the token will have access.
     * * @param options - The options used to configure any requests this
     * *                  TokenCredential implementation might make.
     */
    public open fun authenticate(scopes: Value, options: Value): Value {
        var options1 = options
        if (isNull(options1)) {
            options1 = Value.from(Value.mapNew())
        }
        return invokeMethod((TRACING_CLIENT), "withSpan", listOf(Value.from(Value.strFrom(RustAllocString.from((getValue(this.constructor, Value.Str("name"))).toString() + ".authenticate"))), Value.from(options1), Value.from(Value.from(closure1@{ newOptions: Value ->
            var arrayScopes: Value = ensureScopes(scopes)
            invokeMethod((this.msalClient), "getTokenByInteractiveRequest", listOf(Value.from(arrayScopes), Value.from(run {
                val m91 = Value.mapNew()
                mergeObject(m91, (newOptions))
                setValue(m91, Value.Str("disableAutomaticAuthentication"), Value.from(Value.Bool(false)))
                setValue(m91, Value.Str("browserCustomizationOptions"), Value.from(this.browserCustomizationOptions))
                setValue(m91, Value.Str("loginHint"), Value.from(this.loginHint))
                m91
            })))
            return@closure1 invokeMethod((this.msalClient), "getActiveAccount", listOf())
        }))))
    }

    public companion object {
        public fun newInstance(args: List<Value>): InteractiveBrowserCredential {
            val instance = InteractiveBrowserCredential(tenantId = Value.Null, additionallyAllowedTenantIds = Value.Null, msalClient = Value.Null, disableAutomaticAuthentication = Value.Null, browserCustomizationOptions = Value.Null, loginHint = Value.Null, constructor = Value.Null)
            instance.constructor(args)
            return instance
        }

        public fun new(args: List<Value>): Value {
            val instance = InteractiveBrowserCredential.newInstance(args)
            val inv =
                { m: Value, a: Value ->
                    when (m.toJsString()) {
                        "getToken" -> Value.from(instance.getToken(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        "authenticate" -> Value.from(instance.authenticate(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        else -> Value.Null
                    }
                }
            val get =
                { k: Value ->
                    when (k.toJsString()) {
                        "tenantId" -> instance.tenantId.clone()
                        "additionallyAllowedTenantIds" -> instance.additionallyAllowedTenantIds.clone()
                        "msalClient" -> instance.msalClient.clone()
                        "disableAutomaticAuthentication" -> instance.disableAutomaticAuthentication.clone()
                        "browserCustomizationOptions" -> instance.browserCustomizationOptions.clone()
                        "loginHint" -> instance.loginHint.clone()
                        "constructor" -> instance.constructor.clone()
                        else -> Value.Null
                    }
                }
            val set =
                { k: Value, v: Value ->
                    when (k.toJsString()) {
                        "tenantId" -> {
                            instance.tenantId = v
                        }
                        "additionallyAllowedTenantIds" -> {
                            instance.additionallyAllowedTenantIds = v
                        }
                        "msalClient" -> {
                            instance.msalClient = v
                        }
                        "disableAutomaticAuthentication" -> {
                            instance.disableAutomaticAuthentication = v
                        }
                        "browserCustomizationOptions" -> {
                            instance.browserCustomizationOptions = v
                        }
                        "loginHint" -> {
                            instance.loginHint = v
                        }
                        "constructor" -> {
                            instance.constructor = v
                        }
                        else -> {}
                    }
                }
            return makeTsObject(instance, inv, get, set)
        }
    }
}
