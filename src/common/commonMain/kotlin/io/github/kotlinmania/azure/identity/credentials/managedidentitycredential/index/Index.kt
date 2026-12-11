// port-lint: source credentials/managedIdentityCredential/index.rs
package io.github.kotlinmania.azure.identity.credentials.managedidentitycredential.index

import io.github.kotlinmania.azure.identity.client.identityclient.IdentityClient
import io.github.kotlinmania.azure.identity.credentials.managedidentitycredential.imdsmsi.IMDS_MSI
import io.github.kotlinmania.azure.identity.credentials.managedidentitycredential.imdsretrypolicy.imdsRetryPolicy
import io.github.kotlinmania.azure.identity.credentials.managedidentitycredential.tokenexchangemsi.TOKEN_EXCHANGE_MSI
import io.github.kotlinmania.azure.identity.credentials.managedidentitycredential.utils.SERVICE_FABRIC_ERROR_MESSAGE
import io.github.kotlinmania.azure.identity.credentials.managedidentitycredential.utils.mapScopesToResource
import io.github.kotlinmania.azure.identity.errors.AuthenticationRequiredError
import io.github.kotlinmania.azure.identity.errors.CredentialUnavailableError
import io.github.kotlinmania.azure.identity.msal.utils.defaultLoggerCallback
import io.github.kotlinmania.azure.identity.msal.utils.getMSALLogLevel
import io.github.kotlinmania.azure.identity.util.logging.credentialLogger
import io.github.kotlinmania.azure.identity.util.logging.formatError
import io.github.kotlinmania.azure.identity.util.logging.formatSuccess
import io.github.kotlinmania.azure.identity.util.tracing.TRACING_CLIENT
import io.github.kotlinmania.msal.node.client.managedidentityapplication.ManagedIdentityApplication
import io.github.kotlinmania.rustlang.alloc.string.RustAllocString
import io.github.kotlinmania.rustlang.core.clone.clone
import io.github.kotlinmania.rustlang.core.slice.asArray
import io.github.kotlinmania.rustlang.core.slice.len
import io.github.kotlinmania.rustlang.core.str.len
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

public val LOGGER: Value = credentialLogger(Value.Str("ManagedIdentityCredential"), Value.Null)

public open class ManagedIdentityCredential(
    public var managedIdentityApp: Value,
    public var identityClient: Value,
    public var clientId: Value,
    public var resourceId: Value,
    public var objectId: Value,
    public var msiRetryConfig: Value,
    public var isAvailableIdentityClient: Value,
    public var sendProbeRequest: Value,
) {
    public open fun clone(): ManagedIdentityCredential = ManagedIdentityCredential(managedIdentityApp, identityClient, clientId, resourceId, objectId, msiRetryConfig, isAvailableIdentityClient, sendProbeRequest)

    override fun toString(): String = "ManagedIdentityCredential(managedIdentityApp=$managedIdentityApp, identityClient=$identityClient, clientId=$clientId, resourceId=$resourceId, objectId=$objectId, msiRetryConfig=$msiRetryConfig, isAvailableIdentityClient=$isAvailableIdentityClient, sendProbeRequest=$sendProbeRequest)"

    public open fun constructor(ctorArgs: List<Value>) {
        val clientIdOrOptions: Value = getArg(ctorArgs, 0, Value.Null)
        val options: Value = getArg(ctorArgs, 1, Value.Null)
        var options1: Value = Value.Null
        if (
            when (clientIdOrOptions) {
                is Value.Str -> true
                else -> false
            }
        ) {
            this.clientId = clientIdOrOptions
            options1 = coalesce(options, Value.mapNew())
        } else {
            this.clientId = getValue(clientIdOrOptions, Value.Str("clientId"))
            options1 = coalesce(clientIdOrOptions, Value.mapNew())
        }
        this.resourceId = getValue(options1, Value.Str("resourceId"))
        this.objectId = getValue(options1, Value.Str("objectId"))
        this.sendProbeRequest = coalesce(getValue(options1, Value.Str("sendProbeRequest")), Value.Bool(false))
        // For JavaScript users.
        var providedIds: Value =
            Value.arrayFrom(listOf(Value.from(run {
                val m108 = Value.mapNew()
                setValue(m108, Value.Str("key"), Value.from(Value.Str("clientId")))
                setValue(m108, Value.Str("value"), Value.from(this.clientId))
                m108
            }), Value.from(run {
                val m109 = Value.mapNew()
                setValue(m109, Value.Str("key"), Value.from(Value.Str("resourceId")))
                setValue(m109, Value.Str("value"), Value.from(this.resourceId))
                m109
            }), Value.from(run {
                val m110 = Value.mapNew()
                setValue(m110, Value.Str("key"), Value.from(Value.Str("objectId")))
                setValue(m110, Value.Str("value"), Value.from(this.objectId))
                m110
            }))).filter({ id: Value -> getValue(id, Value.Str("value")) })
        if (isGreaterThan(Value.Int(providedIds.len().toLong()), Value.Int(1L))) {
            jsThrow(Value.strFrom(RustAllocString.from("ManagedIdentityCredential: only one of 'clientId', 'resourceId', or 'objectId' can be provided. Received values: " + (jsonStringify(run {
                val m112 = Value.mapNew()
                setValue(m112, Value.Str("clientId"), Value.from(this.clientId))
                setValue(m112, Value.Str("resourceId"), Value.from(this.resourceId))
                setValue(m112, Value.Str("objectId"), Value.from(this.objectId))
                m112
            })))))
        }
        // ManagedIdentity uses http for local requests
        setValue(options1, Value.Str("allowInsecureConnection"), Value.Bool(true))
        if ((getValue(getValue(options1, Value.Str("retryOptions")), Value.Str("maxRetries")) != Value.Null)) {
            setValue(this.msiRetryConfig, Value.Str("maxRetries"), getValue(getValue(options1, Value.Str("retryOptions")), Value.Str("maxRetries")))
        }
        this.identityClient = Value.from(IdentityClient.new(listOf(Value.from(run {
            val m113 = Value.mapNew()
            mergeObject(m113, (options1))
            setValue(m113, Value.Str("additionalPolicies"), Value.from(Value.arrayFrom(listOf(Value.from(run {
                val m114 = Value.mapNew()
                setValue(m114, Value.Str("policy"), Value.from(imdsRetryPolicy(this.msiRetryConfig)))
                setValue(m114, Value.Str("position"), Value.from(Value.Str("perCall")))
                m114
            })))))
            m113
        }))))
        this.managedIdentityApp = Value.from(ManagedIdentityApplication.new(listOf(Value.from(run {
            val m115 = Value.mapNew()
            setValue(m115, Value.Str("managedIdentityIdParams"), Value.from(run {
                val m116 = Value.mapNew()
                setValue(m116, Value.Str("userAssignedClientId"), Value.from(this.clientId))
                setValue(m116, Value.Str("userAssignedResourceId"), Value.from(this.resourceId))
                setValue(m116, Value.Str("userAssignedObjectId"), Value.from(this.objectId))
                m116
            }))
            setValue(m115, Value.Str("system"), Value.from(run {
                val m117 = Value.mapNew()
                setValue(m117, Value.Str("disableInternalRetries"), Value.from(Value.Bool(true)))
                setValue(m117, Value.Str("networkClient"), Value.from(this.identityClient))
                setValue(m117, Value.Str("loggerOptions"), Value.from(run {
                    val m118 = Value.mapNew()
                    setValue(m118, Value.Str("logLevel"), Value.from(getMSALLogLevel(getLogLevel())))
                    setValue(m118, Value.Str("piiLoggingEnabled"), Value.from(getValue(getValue(options1, Value.Str("loggingOptions")), Value.Str("enableUnsafeSupportLogging"))))
                    setValue(m118, Value.Str("loggerCallback"), Value.from(defaultLoggerCallback(LOGGER, Value.Null)))
                    m118
                }))
                m117
            }))
            m115
        }))))
        this.isAvailableIdentityClient = Value.from(IdentityClient.new(listOf(Value.from(run {
            val m119 = Value.mapNew()
            mergeObject(m119, (options1))
            setValue(m119, Value.Str("retryOptions"), Value.from(run {
                val m120 = Value.mapNew()
                setValue(m120, Value.Str("maxRetries"), Value.from(Value.Int(0L)))
                m120
            }))
            m119
        }))))
        val managedIdentitySource: Value = invokeMethod((this.managedIdentityApp), "getManagedIdentitySource", listOf())
        // CloudShell MSI will ignore any user-assigned identity passed as parameters. To avoid confusion, we prevent this from happening as early as possible.
        if (isEqual(managedIdentitySource, Value.Str("CloudShell"))) {
            if (isTrue(this.clientId) || isTrue(this.resourceId) || isTrue(this.objectId)) {
                LOGGER.warning(
                    Value.strFrom(RustAllocString.from("CloudShell MSI detected with user-provided IDs - throwing. Received values: " + (jsonStringify(run {
                        val m122 = Value.mapNew()
                        setValue(m122, Value.Str("clientId"), Value.from(this.clientId))
                        setValue(m122, Value.Str("resourceId"), Value.from(this.resourceId))
                        setValue(m122, Value.Str("objectId"), Value.from(this.objectId))
                        m122
                    })) + ".")),
                )
                jsThrow(Value.from(CredentialUnavailableError.new(listOf(Value.from(Value.Str("ManagedIdentityCredential: Specifying a user-assigned managed identity is not supported for CloudShell at runtime. When using Managed Identity in CloudShell, omit the clientId, resourceId, and objectId parameters."))))))
            }
        }
        // ServiceFabric does not support specifying user-assigned managed identity by client ID or resource ID. The managed identity selected is based on the resource configuration.
        if (isEqual(managedIdentitySource, Value.Str("ServiceFabric"))) {
            if (isTrue(this.clientId) || isTrue(this.resourceId) || isTrue(this.objectId)) {
                LOGGER.warning(
                    Value.strFrom(RustAllocString.from("Service Fabric detected with user-provided IDs - throwing. Received values: " + (jsonStringify(run {
                        val m128 = Value.mapNew()
                        setValue(m128, Value.Str("clientId"), Value.from(this.clientId))
                        setValue(m128, Value.Str("resourceId"), Value.from(this.resourceId))
                        setValue(m128, Value.Str("objectId"), Value.from(this.objectId))
                        m128
                    })) + ".")),
                )
                jsThrow(Value.from(CredentialUnavailableError.new(listOf(Value.from(Value.strFrom(RustAllocString.from("ManagedIdentityCredential: $SERVICE_FABRIC_ERROR_MESSAGE")))))))
            }
        }
        LOGGER.info(Value.strFrom(RustAllocString.from("Using $managedIdentitySource managed identity.")))
        // Check if either clientId, resourceId or objectId was provided and log the value used
        if (isEqual(Value.Int(providedIds.len().toLong()), Value.Int(1L))) {
            val objDestr133: Value =
                ((providedIds
                    .asArray())?.let({ arr -> arr.get(0) }) ?: Value.Null)
            val key: Value = getValue(objDestr133, Value.Str("key"))
            val value: Value = getValue(objDestr133, Value.Str("value"))
            LOGGER.info(Value.strFrom(RustAllocString.from("$managedIdentitySource with $key: $value")))
        }
    }

    /**
     * * Authenticates with Microsoft Entra ID and returns an access token if successful.
     * * If authentication fails, a (@link CredentialUnavailableError) will be thrown with the details of the failure.
     * * If an unexpected error occurs, an (@link AuthenticationError) will be thrown with the details of the failure.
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
        getValue(LOGGER, Value.Str("getToken")).info(Value.Str("Using the MSAL provider for Managed Identity."))
        val resource: Value = mapScopesToResource(scopes)
        if (!isTrue(resource)) {
            jsThrow(Value.from(CredentialUnavailableError.new(listOf(Value.from(Value.strFrom(RustAllocString.from("ManagedIdentityCredential: Multiple scopes are not supported. Scopes: ${jsonStringify(scopes)}")))))))
        }
        return Value.from(invokeMethod((TRACING_CLIENT), "withSpan", listOf(Value.from(Value.Str("ManagedIdentityCredential.getToken")), Value.from(options1), Value.from(Value.from(closure@{
            var tryRet16: Value = Value.Null
            var tryDidRet16: Boolean = false
            val tryResult =
                tsTry(closure1@{
                    var isTokenExchangeMsi: Value = invokeMethod((TOKEN_EXCHANGE_MSI), "isAvailable", listOf(Value.from(this.clientId)))
                    // Most scenarios are handled by MSAL except for two:
                    // AKS pod identity - MSAL does not implement the token exchange flow.
                    // IMDS Endpoint probing - MSAL does not do any probing before trying to get a token.
                    // As a DefaultAzureCredential optimization we probe the IMDS endpoint with a short timeout and no retries before actually trying to get a token
                    // We will continue to implement these features in the Identity library.
                    var identitySource: Value = invokeMethod((this.managedIdentityApp), "getManagedIdentitySource", listOf())
                    var isImdsMsi: Value = run {
                        val orL = Value.from(isEqual(identitySource, Value.Str("DefaultToImds")))
                        if (isTrue(orL)) {
                            orL
                        } else {
                            Value.from(isEqual(identitySource, Value.Str("Imds")))
                        }
                    }
                    // Neither actually checks that IMDS endpoint is available, just that it's the source the MSAL _would_ try to use.
                    getValue(LOGGER, Value.Str("getToken")).info(Value.strFrom(RustAllocString.from("MSAL Identity source: $identitySource")))
                    if (isTrue(isTokenExchangeMsi)) {
                        // In the AKS scenario we will use the existing tokenExchangeMsi indefinitely.
                        getValue(LOGGER, Value.Str("getToken")).info(Value.Str("Using the token exchange managed identity."))
                        var result: Value =
                            invokeMethod((TOKEN_EXCHANGE_MSI), "getToken", listOf(Value.from(run {
                                val m134 = Value.mapNew()
                                setValue(m134, Value.Str("scopes"), Value.from(scopes.clone()))
                                setValue(m134, Value.Str("clientId"), Value.from(this.clientId))
                                setValue(m134, Value.Str("identityClient"), Value.from(this.identityClient))
                                setValue(m134, Value.Str("retryConfig"), Value.from(this.msiRetryConfig))
                                setValue(m134, Value.Str("resourceId"), Value.from(this.resourceId))
                                m134
                            })))
                        if ((result == Value.Null)) {
                            jsThrow(Value.from(CredentialUnavailableError.new(listOf(Value.from(Value.Str("Attempted to use the token exchange managed identity, but received a null response."))))))
                        }
                        tryRet16 = Value.from(result)
                        tryDidRet16 = true
                        return@closure1 Value.Null
                    } else if (isTrue(isImdsMsi) && isTrue(this.sendProbeRequest)) {
                        // In the IMDS scenario we will probe the IMDS endpoint to ensure it's available before trying to get a token.
                        // If the IMDS endpoint is not available and this is the source that MSAL will use, we will fail-fast with an error that tells DAC to move to the next credential.
                        getValue(LOGGER, Value.Str("getToken")).info(Value.Str("Using the IMDS endpoint to probe for availability."))
                        var isAvailable: Value =
                            invokeMethod((IMDS_MSI), "isAvailable", listOf(Value.from(run {
                                val m135 = Value.mapNew()
                                setValue(m135, Value.Str("scopes"), Value.from(scopes.clone()))
                                setValue(m135, Value.Str("clientId"), Value.from(this.clientId))
                                setValue(m135, Value.Str("getTokenOptions"), Value.from(options1.clone()))
                                setValue(m135, Value.Str("identityClient"), Value.from(this.isAvailableIdentityClient))
                                setValue(m135, Value.Str("resourceId"), Value.from(this.resourceId))
                                m135
                            })))
                        if (!(isAvailable.asBool() == true)) {
                            jsThrow(Value.from(CredentialUnavailableError.new(listOf(Value.from(Value.Str("Attempted to use the IMDS endpoint, but it is not available."))))))
                        }
                    }
                    // If we got this far, it means:
                    // - This is not a tokenExchangeMsi,
                    // - We already probed for IMDS endpoint availability and failed-fast if it's unreachable,
                    // or we skip probing because the credential is set in DAC.
                    // We can proceed normally by calling MSAL for a token.
                    getValue(LOGGER, Value.Str("getToken")).info(Value.Str("Calling into MSAL for managed identity token."))
                    var token: Value =
                        invokeMethod((this.managedIdentityApp), "acquireToken", listOf(Value.from(run {
                            val m136 = Value.mapNew()
                            setValue(m136, Value.Str("resource"), Value.from(resource.clone()))
                            m136
                        })))
                    this.ensureValidMsalToken(scopes.clone(), token.clone(), options1.clone())
                    getValue(LOGGER, Value.Str("getToken")).info(formatSuccess(scopes))
                    tryRet16 = Value.from(run {
                        val m137 = Value.mapNew()
                        setValue(m137, Value.Str("expiresOnTimestamp"), Value.from(getValue(token, Value.Str("expiresOn")).getTime()))
                        setValue(m137, Value.Str("token"), Value.from(getValue(token, Value.Str("accessToken"))))
                        setValue(m137, Value.Str("refreshAfterTimestamp"), Value.from(getValue(token, Value.Str("refreshOn")).getTime()))
                        setValue(m137, Value.Str("tokenType"), Value.from(Value.Str("Bearer")))
                        m137
                    })
                    tryDidRet16 = true
                    return@closure1 Value.Null
                })
            if (tryResult != null) {
                val tryErr = tryResult
                val err: Value = tryErr.clone()
                getValue(LOGGER, Value.Str("getToken")).error(formatError(scopes, err))
                // AuthenticationRequiredError described as Error to enforce authentication after trying to retrieve a token silently.
                // Note: why would this _ever_ happen considering we're not trying the silent request in this flow?
                if (isEqual(getValue(err, Value.Str("name")), Value.Str("AuthenticationRequiredError"))) {
                    jsThrow(err)
                }
                if (isTrue(isNetworkError(err))) {
                    jsThrow(Value.from(CredentialUnavailableError.new(listOf(Value.from(Value.strFrom(RustAllocString.from("ManagedIdentityCredential: Network unreachable. Message: " + (getValue(err, Value.Str("message")))))), Value.from(run {
                        val m138 = Value.mapNew()
                        setValue(m138, Value.Str("cause"), Value.from(err.clone()))
                        m138
                    })))))
                }
                jsThrow(Value.from(CredentialUnavailableError.new(listOf(Value.from(Value.strFrom(RustAllocString.from("ManagedIdentityCredential: Authentication failed. Message " + (getValue(err, Value.Str("message")))))), Value.from(run {
                    val m139 = Value.mapNew()
                    setValue(m139, Value.Str("cause"), Value.from(err.clone()))
                    m139
                })))))
            }
            if (tryDidRet16) {
                return@closure tryRet16
            }
        })))))
    }

    /**
     * * Ensures the validity of the MSAL token
     */
    public open fun ensureValidMsalToken(scopes: Value, msalToken: Value, getTokenOptions: Value) {
        var createError: Value =
            Value.from(closure2@{ message: Value ->
                getValue(LOGGER, Value.Str("getToken")).info(message)
                return@closure2 Value.from(Value.from(AuthenticationRequiredError.new(listOf(Value.from(run {
                    val m140 = Value.mapNew()
                    setValue(m140, Value.Str("scopes"), Value.from((if (
                        when (scopes) {
                            is Value.Array -> true
                            else -> false
                        }
                    ) {
                        scopes.clone()
                    } else {
                        Value.arrayFrom(listOf(Value.from(scopes)))
                    })))
                    setValue(m140, Value.Str("getTokenOptions"), Value.from(getTokenOptions.clone()))
                    setValue(m140, Value.Str("message"), Value.from(message.clone()))
                    m140
                })))))
            })
        if (!isTrue(msalToken)) {
            jsThrow(createError(Value.Str("No response.")))
        }
        if (!isTrue(getValue(msalToken, Value.Str("expiresOn")))) {
            jsThrow(createError(Value.Str("Response had no \"expiresOn\" property.")))
        }
        if (!isTrue(getValue(msalToken, Value.Str("accessToken")))) {
            jsThrow(createError(Value.Str("Response had no \"accessToken\" property.")))
        }
    }

    public companion object {
        public fun newInstance(args: List<Value>): ManagedIdentityCredential {
            var instance =
                ManagedIdentityCredential(managedIdentityApp = Value.Null, identityClient = Value.Null, clientId = Value.Null, resourceId = Value.Null, objectId = Value.Null, msiRetryConfig = run {
                    val m101 = Value.mapNew()
                    setValue(m101, Value.Str("maxRetries"), Value.from(Value.Int(5L)))
                    setValue(m101, Value.Str("startDelayInMs"), Value.from(Value.Int(800L)))
                    setValue(m101, Value.Str("intervalIncrement"), Value.from(Value.Int(2L)))
                    m101
                }, isAvailableIdentityClient = Value.Null, sendProbeRequest = Value.Null)
            instance.constructor(args)
            return instance
        }

        public fun new(args: List<Value>): Value {
            val instance = ManagedIdentityCredential.newInstance(args)
            val inv =
                { m: Value, a: Value ->
                    when (m.toJsString()) {
                        "getToken" -> Value.from(instance.getToken(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        "ensureValidMsalToken" -> {
                            instance.ensureValidMsalToken(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L)), getValue(a, Value.Int(2L)))
                            Value.Null
                        }
                        else -> Value.Null
                    }
                }
            val get =
                { k: Value ->
                    when (k.toJsString()) {
                        "managedIdentityApp" -> instance.managedIdentityApp.clone()
                        "identityClient" -> instance.identityClient.clone()
                        "clientId" -> instance.clientId.clone()
                        "resourceId" -> instance.resourceId.clone()
                        "objectId" -> instance.objectId.clone()
                        "msiRetryConfig" -> instance.msiRetryConfig.clone()
                        "isAvailableIdentityClient" -> instance.isAvailableIdentityClient.clone()
                        "sendProbeRequest" -> instance.sendProbeRequest.clone()
                        else -> Value.Null
                    }
                }
            val set =
                { k: Value, v: Value ->
                    when (k.toJsString()) {
                        "managedIdentityApp" -> {
                            instance.managedIdentityApp = v
                        }
                        "identityClient" -> {
                            instance.identityClient = v
                        }
                        "clientId" -> {
                            instance.clientId = v
                        }
                        "resourceId" -> {
                            instance.resourceId = v
                        }
                        "objectId" -> {
                            instance.objectId = v
                        }
                        "msiRetryConfig" -> {
                            instance.msiRetryConfig = v
                        }
                        "isAvailableIdentityClient" -> {
                            instance.isAvailableIdentityClient = v
                        }
                        "sendProbeRequest" -> {
                            instance.sendProbeRequest = v
                        }
                        else -> {}
                    }
                }
            return makeTsObject(instance, inv, get, set)
        }
    }
}

public fun isNetworkError(err: Value): Value {
    // MSAL error
    if (isEqual(getValue(err, Value.Str("errorCode")), Value.Str("network_error"))) {
        return Value.Bool(true)
    }
    // Probe errors
    if (isEqual(getValue(err, Value.Str("code")), Value.Str("ENETUNREACH")) || isEqual(getValue(err, Value.Str("code")), Value.Str("EHOSTUNREACH"))) {
        return Value.Bool(true)
    }
    // This is a special case for Docker Desktop which responds with a 403 with a message that contains "A socket operation was attempted to an unreachable network" or "A socket operation was attempted to an unreachable host"
    // rather than just timing out, as expected.
    if (isEqual(getValue(err, Value.Str("statusCode")), Value.Int(403L)) || isEqual(getValue(err, Value.Str("code")), Value.Int(403L))) {
        if ((tsContains(getValue(err, Value.Str("message")), Value.Str("unreachable")))) {
            return Value.Bool(true)
        }
    }
    return Value.Bool(false)
}
