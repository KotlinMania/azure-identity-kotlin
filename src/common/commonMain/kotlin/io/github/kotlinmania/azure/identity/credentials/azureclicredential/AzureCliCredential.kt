// port-lint: source credentials/azureCliCredential.rs
package io.github.kotlinmania.azure.identity.credentials.azureclicredential

import io.github.kotlinmania.azure.identity.errors.CredentialUnavailableError
import io.github.kotlinmania.azure.identity.util.logging.credentialLogger
import io.github.kotlinmania.azure.identity.util.logging.formatError
import io.github.kotlinmania.azure.identity.util.logging.formatSuccess
import io.github.kotlinmania.azure.identity.util.processmultitenantrequest.processMultiTenantRequest
import io.github.kotlinmania.azure.identity.util.scopeutils.ensureValidScopeForDevTimeCreds
import io.github.kotlinmania.azure.identity.util.scopeutils.getScopeResource
import io.github.kotlinmania.azure.identity.util.subscriptionutils.checkSubscription
import io.github.kotlinmania.azure.identity.util.tenantidutils.checkTenantId
import io.github.kotlinmania.azure.identity.util.tenantidutils.resolveAdditionallyAllowedTenantIds
import io.github.kotlinmania.azure.identity.util.tracing.TRACING_CLIENT
import io.github.kotlinmania.rustlang.alloc.string.RustAllocString
import io.github.kotlinmania.rustlang.core.clone.clone
import io.github.kotlinmania.rustlang.core.slice.asArray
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

public val LOGGER: Value = credentialLogger(Value.Str("AzureCliCredential"), Value.Null)

/**
 * * Messages to use when throwing in this credential.
 * * @internal
 */
public val AZURE_CLI_PUBLIC_ERROR_MESSAGES: Value =
    run {
        val m24 = Value.mapNew()
        setValue(m24, Value.Str("claim"), Value.from(Value.Str("This credential doesn't support claims challenges. To authenticate with the required claims, please run the following command:")))
        setValue(m24, Value.Str("notInstalled"), Value.from(Value.Str("Azure CLI could not be found. Please visit https://aka.ms/azure-cli for installation instructions and then, once installed, authenticate to your Azure account using 'az login'.")))
        setValue(m24, Value.Str("login"), Value.from(Value.Str("Please run 'az login' from a command prompt to authenticate before using this credential.")))
        setValue(m24, Value.Str("unknown"), Value.from(Value.Str("Unknown error while trying to retrieve the access token")))
        setValue(m24, Value.Str("unexpectedResponse"), Value.from(Value.Str("Unexpected response from Azure CLI when getting token. Expected \"expiresOn\" to be a RFC3339 date string. Got:")))
        m24
    }

/**
 * * Mockable reference to the CLI credential cliCredentialFunctions
 * * @internal
 */
public val CLI_CREDENTIAL_INTERNALS: Value =
    run {
        val m25 = Value.mapNew()
        setValue(m25, Value.Str("getSafeWorkingDir"), Value.Null)
        setValue(m25, Value.Str("getAzureCliAccessToken"), Value.Null)
        m25
    }

public open class AzureCliCredential(
    public var tenantId: Value,
    public var additionallyAllowedTenantIds: Value,
    public var timeout: Value,
    public var subscription: Value,
    internal var constructor: Value,
) {
    public open fun clone(): AzureCliCredential = AzureCliCredential(tenantId, additionallyAllowedTenantIds, timeout, subscription, constructor)

    override fun toString(): String = "AzureCliCredential(tenantId=$tenantId, additionallyAllowedTenantIds=$additionallyAllowedTenantIds, timeout=$timeout, subscription=$subscription, constructor=$constructor)"

    public open fun constructor(ctorArgs: List<Value>) {
        val options: Value = getArg(ctorArgs, 0, Value.Null)
        if (isTrue(getValue(options, Value.Str("tenantId")))) {
            checkTenantId(LOGGER, getValue(options, Value.Str("tenantId")))
            this.tenantId = getValue(options, Value.Str("tenantId"))
        }
        if (isTrue(getValue(options, Value.Str("subscription")))) {
            checkSubscription(LOGGER, getValue(options, Value.Str("subscription")))
            this.subscription = getValue(options, Value.Str("subscription"))
        }
        this.additionallyAllowedTenantIds = resolveAdditionallyAllowedTenantIds(getValue(options, Value.Str("additionallyAllowedTenants")))
        this.timeout = getValue(options, Value.Str("processTimeoutInMs"))
    }

    /**
     * * Authenticates with Microsoft Entra ID and returns an access token if successful.
     * * If authentication fails, a (@link CredentialUnavailableError) will be thrown with the details of the failure.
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
        var scope: Value =
            (if (
                when (scopes) {
                    is Value.Str -> true
                    else -> false
                }
            ) {
                scopes.clone()
            } else {
                ((scopes
                    .asArray())?.let({ arr -> arr.get(0) }) ?: Value.Null)
            })
        val claimsValue: Value = getValue(options1, Value.Str("claims"))
        if (isTrue(claimsValue) && isTrue(trim(claimsValue))) {
            val encodedClaims: Value = uint8ArrayToString(stringToUint8Array(claimsValue, Value.Str("utf-8")), Value.Str("base64"))
            var loginCmd: Value = Value.strFrom(RustAllocString.from("az login --claims-challenge $encodedClaims --scope $scope"))
            val tenantIdFromOptions: Value = getValue(options1, Value.Str("tenantId"))
            if (isTrue(tenantIdFromOptions)) {
                loginCmd = add(loginCmd, Value.strFrom(RustAllocString.from(" --tenant $tenantIdFromOptions")))
            }
            val error = Value.from(CredentialUnavailableError.new(listOf(Value.from(Value.strFrom(RustAllocString.from((getValue(AZURE_CLI_PUBLIC_ERROR_MESSAGES, Value.Str("claim"))).toString() + " " + loginCmd))))))
            getValue(LOGGER, Value.Str("getToken")).info(formatError(scope, error))
            jsThrow(error)
        }
        val tenantId: Value = processMultiTenantRequest(this.tenantId, options1, this.additionallyAllowedTenantIds, Value.Null)
        if (isTrue(tenantId)) {
            checkTenantId(LOGGER, tenantId)
        }
        if (isTrue(this.subscription)) {
            checkSubscription(LOGGER, this.subscription)
        }
        getValue(LOGGER, Value.Str("getToken")).info(Value.strFrom(RustAllocString.from("Using the scope $scope")))
        return Value.from(invokeMethod((TRACING_CLIENT), "withSpan", listOf(Value.from(Value.strFrom(RustAllocString.from((getValue(this.constructor, Value.Str("name"))).toString() + ".getToken"))), Value.from(options1), Value.from(Value.from(closure@{
            var tryRet3: Value = Value.Null
            var tryDidRet3: Boolean = false
            val tryResult =
                tsTry(closure1@{
                    ensureValidScopeForDevTimeCreds(scope, LOGGER)
                    var resource: Value = getScopeResource(scope)
                    var obj: Value = invokeMethod((CLI_CREDENTIAL_INTERNALS), "getAzureCliAccessToken", listOf(Value.from(resource), Value.from(tenantId), Value.from(this.subscription), Value.from(this.timeout)))
                    var specificScope: Value = getValue(obj, Value.Str("stderr")).match(Value.Str("(.*)az login --scope(.*)"))
                    var isLoginError: Value = run {
                        val andL = Value.from(getValue(obj, Value.Str("stderr")).match(Value.Str("(.*)az login(.*)")))
                        if (isTrue(andL)) {
                            Value.from(!isTrue(specificScope))
                        } else {
                            andL
                        }
                    }
                    var isNotInstallError: Value = run {
                        val orL1 =
                            Value.from(run {
                                val orL = Value.from(getValue(obj, Value.Str("stderr")).match(Value.Str("az:(.*)not found")))
                                if (isTrue(orL)) {
                                    orL
                                } else {
                                    Value.from(Value.Bool(startsWith(getValue(obj, Value.Str("stderr")), Value.Str("'az' is not recognized"))))
                                }
                            })
                        if (isTrue(orL1)) {
                            orL1
                        } else {
                            Value.from((run {
                                val andL2 =
                                    Value.from(run {
                                        val andL1 = Value.from(getValue(obj, Value.Str("error")))
                                        if (isTrue(andL1)) {
                                            Value.from(isProcessError(getValue(obj, Value.Str("error"))))
                                        } else {
                                            andL1
                                        }
                                    })
                                if (isTrue(andL2)) {
                                    Value.from(isEqual(getValue(getValue(obj, Value.Str("error")), Value.Str("code")), Value.Str("ENOENT")))
                                } else {
                                    andL2
                                }
                            }))
                        }
                    }
                    if (isTrue(isNotInstallError)) {
                        val error1 = Value.from(CredentialUnavailableError.new(listOf(Value.from(getValue(AZURE_CLI_PUBLIC_ERROR_MESSAGES, Value.Str("notInstalled"))))))
                        getValue(LOGGER, Value.Str("getToken")).info(formatError(scopes, error1))
                        jsThrow(error1)
                    }
                    if (isLoginError.asBool() == true) {
                        val error2 = Value.from(CredentialUnavailableError.new(listOf(Value.from(getValue(AZURE_CLI_PUBLIC_ERROR_MESSAGES, Value.Str("login"))))))
                        getValue(LOGGER, Value.Str("getToken")).info(formatError(scopes, error2))
                        jsThrow(error2)
                    }
                    var tryRet4: Value = Value.Null
                    var tryDidRet4: Boolean = false
                    val tryResult =
                        tsTry(closure2@{
                            var responseData: Value = getValue(obj, Value.Str("stdout"))
                            var response: Value = this.parseRawResponse(responseData)
                            getValue(LOGGER, Value.Str("getToken")).info(formatSuccess(scopes))
                            tryRet4 = Value.from(response)
                            tryDidRet4 = true
                            return@closure2 Value.Null
                        })
                    if (tryResult != null) {
                        val tryErr = tryResult
                        val e: Value = tryErr.clone()
                        if (isTrue(getValue(obj, Value.Str("stderr")))) {
                            jsThrow(Value.from(CredentialUnavailableError.new(listOf(Value.from(getValue(obj, Value.Str("stderr")))))))
                        }
                        jsThrow(e)
                    }
                    if (tryDidRet4) {
                        run {
                            tryRet3 = tryRet4
                            tryDidRet3 = true
                            return@closure1 Value.Null
                        }
                    }
                })
            if (tryResult != null) {
                val tryErr = tryResult
                val err: Value = tryErr.clone()
                var error1: Value =
                    (if (isEqual(getValue(err, Value.Str("name")), Value.Str("CredentialUnavailableError"))) {
                        err.clone()
                    } else {
                        Value.from(CredentialUnavailableError.new(listOf(Value.from(run {
                            val orL = Value.from(getValue(err, Value.Str("message")))
                            if (isTrue(orL)) {
                                orL
                            } else {
                                Value.from(getValue(AZURE_CLI_PUBLIC_ERROR_MESSAGES, Value.Str("unknown")))
                            }
                        }))))
                    })
                getValue(LOGGER, Value.Str("getToken")).info(formatError(scopes, error1))
                jsThrow(error1)
            }
            if (tryDidRet3) {
                return@closure tryRet3
            }
        })))))
    }

    /**
     * * Parses the raw JSON response from the Azure CLI into a usable AccessToken object
     * *
     * * @param rawResponse - The raw JSON response from the Azure CLI
     * * @returns An access token with the expiry time parsed from the raw response
     * *
     * * The expiryTime of the credential's access token, in milliseconds, is calculated as follows:
     * *
     * * When available, expiresOn (introduced in Azure CLI v2.54.0) will be preferred. Otherwise falls back to expiresOn.
     */
    public open fun parseRawResponse(rawResponse: Value): Value {
        val response: Value = jsonParse(rawResponse)
        val token: Value = getValue(response, Value.Str("accessToken"))
        // if available, expiresOn will be a number representing seconds since epoch.
        // ensure it's a number or NaN
        var expiresOnTimestamp: Value = multiply(Number.parseInt(getValue(response, Value.Str("expires_on")), Value.Int(10L)), Value.Int(1000L))
        if (!isTrue(isNaN(expiresOnTimestamp))) {
            getValue(LOGGER, Value.Str("getToken")).info(Value.Str("expires_on is available and is valid, using it"))
            return run {
                val m26 = Value.mapNew()
                setValue(m26, Value.Str("token"), Value.from(token.clone()))
                setValue(m26, Value.Str("expiresOnTimestamp"), Value.from(expiresOnTimestamp.clone()))
                setValue(m26, Value.Str("tokenType"), Value.from(Value.Str("Bearer")))
                m26
            }
        }
        // fallback to the older expiresOn - an RFC3339 date string
        expiresOnTimestamp = Value.dateNew(listOf(Value.from(getValue(response, Value.Str("expiresOn"))))).getTime()
        // ensure expiresOn is well-formatted
        if (isTrue(isNaN(expiresOnTimestamp))) {
            jsThrow(Value.from(CredentialUnavailableError.new(listOf(Value.from(Value.strFrom(RustAllocString.from((getValue(AZURE_CLI_PUBLIC_ERROR_MESSAGES, Value.Str("unexpectedResponse"))).toString() + " \"" + (getValue(response, Value.Str("expiresOn"))) + "\"")))))))
        }
        return run {
            val m27 = Value.mapNew()
            setValue(m27, Value.Str("token"), Value.from(token.clone()))
            setValue(m27, Value.Str("expiresOnTimestamp"), Value.from(expiresOnTimestamp.clone()))
            setValue(m27, Value.Str("tokenType"), Value.from(Value.Str("Bearer")))
            m27
        }
    }

    public companion object {
        public fun newInstance(args: List<Value>): AzureCliCredential {
            val instance = AzureCliCredential(tenantId = Value.Null, additionallyAllowedTenantIds = Value.Null, timeout = Value.Null, subscription = Value.Null, constructor = Value.Null)
            instance.constructor(args)
            return instance
        }

        public fun new(args: List<Value>): Value {
            val instance = AzureCliCredential.newInstance(args)
            val inv =
                { m: Value, a: Value ->
                    when (m.toJsString()) {
                        "getToken" -> Value.from(instance.getToken(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        "parseRawResponse" -> Value.from(instance.parseRawResponse(getValue(a, Value.Int(0L))))
                        else -> Value.Null
                    }
                }
            val get =
                { k: Value ->
                    when (k.toJsString()) {
                        "tenantId" -> instance.tenantId.clone()
                        "additionallyAllowedTenantIds" -> instance.additionallyAllowedTenantIds.clone()
                        "timeout" -> instance.timeout.clone()
                        "subscription" -> instance.subscription.clone()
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
                        "timeout" -> {
                            instance.timeout = v
                        }
                        "subscription" -> {
                            instance.subscription = v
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
