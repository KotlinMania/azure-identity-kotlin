// port-lint: source credentials/azureDeveloperCliCredential.rs
package io.github.kotlinmania.azure.identity.credentials.azuredeveloperclicredential

import io.github.kotlinmania.azure.identity.errors.CredentialUnavailableError
import io.github.kotlinmania.azure.identity.util.logging.credentialLogger
import io.github.kotlinmania.azure.identity.util.logging.formatError
import io.github.kotlinmania.azure.identity.util.logging.formatSuccess
import io.github.kotlinmania.azure.identity.util.processmultitenantrequest.processMultiTenantRequest
import io.github.kotlinmania.azure.identity.util.scopeutils.ensureValidScopeForDevTimeCreds
import io.github.kotlinmania.azure.identity.util.tenantidutils.checkTenantId
import io.github.kotlinmania.azure.identity.util.tenantidutils.resolveAdditionallyAllowedTenantIds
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

public val LOGGER: Value = credentialLogger(Value.Str("AzureDeveloperCliCredential"), Value.Null)

/**
 * * Messages to use when throwing in this credential.
 * * @internal
 */
public val AZURE_DEVELOPER_CLI_PUBLIC_ERROR_MESSAGES: Value =
    run {
        val m28 = Value.mapNew()
        setValue(m28, Value.Str("notInstalled"), Value.from(Value.Str("Azure Developer CLI couldn't be found. To mitigate this issue, see the troubleshooting guidelines at https://aka.ms/azsdk/js/identity/azdevclicredential/troubleshoot.")))
        setValue(m28, Value.Str("login"), Value.from(Value.Str("Please run 'azd auth login' from a command prompt to authenticate before using this credential. For more information, see the troubleshooting guidelines at https://aka.ms/azsdk/js/identity/azdevclicredential/troubleshoot.")))
        setValue(m28, Value.Str("unknown"), Value.from(Value.Str("Unknown error while trying to retrieve the access token")))
        setValue(m28, Value.Str("claim"), Value.from(Value.Str("This credential doesn't support claims challenges. To authenticate with the required claims, please run the following command:")))
        m28
    }

/**
 * * Mockable reference to the Developer CLI credential cliCredentialFunctions
 * * @internal
 */
public val DEVELOPER_CLI_CREDENTIAL_INTERNALS: Value =
    run {
        val m29 = Value.mapNew()
        setValue(m29, Value.Str("parseAzdStderr"), Value.Null)
        setValue(m29, Value.Str("getSafeWorkingDir"), Value.Null)
        setValue(m29, Value.Str("getAzdAccessToken"), Value.Null)
        m29
    }

public open class AzureDeveloperCliCredential(
    public var tenantId: Value,
    public var additionallyAllowedTenantIds: Value,
    public var timeout: Value,
    internal var constructor: Value,
) {
    public open fun clone(): AzureDeveloperCliCredential = AzureDeveloperCliCredential(tenantId, additionallyAllowedTenantIds, timeout, constructor)

    override fun toString(): String = "AzureDeveloperCliCredential(tenantId=$tenantId, additionallyAllowedTenantIds=$additionallyAllowedTenantIds, timeout=$timeout, constructor=$constructor)"

    public open fun constructor(ctorArgs: List<Value>) {
        val options: Value = getArg(ctorArgs, 0, Value.Null)
        if (isTrue(getValue(options, Value.Str("tenantId")))) {
            checkTenantId(LOGGER, getValue(options, Value.Str("tenantId")))
            this.tenantId = getValue(options, Value.Str("tenantId"))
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
        val tenantId: Value = processMultiTenantRequest(this.tenantId, options1, this.additionallyAllowedTenantIds, Value.Null)
        if (isTrue(tenantId)) {
            checkTenantId(LOGGER, tenantId)
        }
        var scopeList: Value = Value.Null
        if (
            when (scopes) {
                is Value.Str -> true
                else -> false
            }
        ) {
            scopeList = Value.arrayFrom(listOf(Value.from(scopes)))
        } else {
            scopeList = scopes.clone()
        }
        getValue(LOGGER, Value.Str("getToken")).info(Value.strFrom(RustAllocString.from("Using the scopes $scopes")))
        return Value.from(invokeMethod((TRACING_CLIENT), "withSpan", listOf(Value.from(Value.strFrom(RustAllocString.from((getValue(this.constructor, Value.Str("name"))).toString() + ".getToken"))), Value.from(options1), Value.from(Value.from(closure@{
            var tryRet5: Value = Value.Null
            var tryDidRet5: Boolean = false
            val tryResult =
                tsTry(closure1@{
                    scopeList.forEach({ scope: Value ->
                        ensureValidScopeForDevTimeCreds(scope, LOGGER)
                    })
                    var obj: Value = invokeMethod((DEVELOPER_CLI_CREDENTIAL_INTERNALS), "getAzdAccessToken", listOf(Value.from(scopeList), Value.from(tenantId), Value.from(this.timeout), Value.from(getValue(options1, Value.Str("claims")))))
                    var isMFARequiredError: Value = run {
                        val orL = Value.from(getValue(obj, Value.Str("stderr")).match(Value.Str("must use multi-factor authentication")))
                        if (isTrue(orL)) {
                            orL
                        } else {
                            Value.from(getValue(obj, Value.Str("stderr")).match(Value.Str("reauthentication required")))
                        }
                    }
                    var isNotLoggedInError: Value = run {
                        val orL1 = Value.from(getValue(obj, Value.Str("stderr")).match(Value.Str("not logged in, run `azd login` to login")))
                        if (isTrue(orL1)) {
                            orL1
                        } else {
                            Value.from(getValue(obj, Value.Str("stderr")).match(Value.Str("not logged in, run `azd auth login` to login")))
                        }
                    }
                    var isNotInstallError: Value = run {
                        val orL2 = Value.from(getValue(obj, Value.Str("stderr")).match(Value.Str("azd:(.*)not found")))
                        if (isTrue(orL2)) {
                            orL2
                        } else {
                            Value.from(Value.Bool(startsWith(getValue(obj, Value.Str("stderr")), Value.Str("'azd' is not recognized"))))
                        }
                    }
                    if (isTrue(isNotInstallError) || isTrue((isTrue(getValue(obj, Value.Str("error"))) && isEqual(getValue(getValue(obj, Value.Str("error")), Value.Str("code")), Value.Str("ENOENT"))))) {
                        val error = Value.from(CredentialUnavailableError.new(listOf(Value.from(getValue(AZURE_DEVELOPER_CLI_PUBLIC_ERROR_MESSAGES, Value.Str("notInstalled"))))))
                        getValue(LOGGER, Value.Str("getToken")).info(formatError(scopes, error))
                        jsThrow(error)
                    }
                    if (isTrue(isNotLoggedInError)) {
                        val error1 = Value.from(CredentialUnavailableError.new(listOf(Value.from(getValue(AZURE_DEVELOPER_CLI_PUBLIC_ERROR_MESSAGES, Value.Str("login"))))))
                        getValue(LOGGER, Value.Str("getToken")).info(formatError(scopes, error1))
                        jsThrow(error1)
                    }
                    if (isTrue(isMFARequiredError)) {
                        var scope: Value = Value.Null
                        scope = join(invokeMethod((scopeList), "reduce", listOf(Value.from(Value.from({ previous: Value, current: Value -> concat(previous.clone(), Value.Str("--scope").clone()) })), Value.from(Value.arrayNew()))), Value.Str(" "))
                        val loginCmd: Value = Value.strFrom(RustAllocString.from("azd auth login $scope"))
                        val error2 = Value.from(CredentialUnavailableError.new(listOf(Value.from(Value.strFrom(RustAllocString.from((getValue(AZURE_DEVELOPER_CLI_PUBLIC_ERROR_MESSAGES, Value.Str("claim"))).toString() + " " + loginCmd))))))
                        getValue(LOGGER, Value.Str("getToken")).info(formatError(scopes, error2))
                        jsThrow(error2)
                    }
                    var tryRet6: Value = Value.Null
                    var tryDidRet6: Boolean = false
                    val tryResult =
                        tsTry(closure2@{
                            var resp: Value = jsonParse(getValue(obj, Value.Str("stdout")))
                            getValue(LOGGER, Value.Str("getToken")).info(formatSuccess(scopes))
                            tryRet6 = Value.from(run {
                                val m30 = Value.mapNew()
                                setValue(m30, Value.Str("token"), Value.from(getValue(resp, Value.Str("token"))))
                                setValue(m30, Value.Str("expiresOnTimestamp"), Value.from(Value.dateNew(listOf(Value.from(getValue(resp, Value.Str("expiresOn"))))).getTime()))
                                setValue(m30, Value.Str("tokenType"), Value.from(Value.Str("Bearer")))
                                m30
                            })
                            tryDidRet6 = true
                            return@closure2 Value.Null
                        })
                    if (tryResult != null) {
                        val tryErr = tryResult
                        val e: Value = tryErr.clone()
                        if (isTrue(getValue(obj, Value.Str("stderr")))) {
                            val errorMessage: Value = invokeMethod((DEVELOPER_CLI_CREDENTIAL_INTERNALS), "parseAzdStderr", listOf(Value.from(getValue(obj, Value.Str("stderr")))))
                            jsThrow(Value.from(CredentialUnavailableError.new(listOf(Value.from(errorMessage)))))
                        }
                        jsThrow(e)
                    }
                    if (tryDidRet6) {
                        run {
                            tryRet5 = tryRet6
                            tryDidRet5 = true
                            return@closure1 Value.Null
                        }
                    }
                })
            if (tryResult != null) {
                val tryErr = tryResult
                val err: Value = tryErr.clone()
                var error: Value =
                    (if (isEqual(getValue(err, Value.Str("name")), Value.Str("CredentialUnavailableError"))) {
                        err.clone()
                    } else {
                        Value.from(CredentialUnavailableError.new(listOf(Value.from(run {
                            val orL = Value.from(getValue(err, Value.Str("message")))
                            if (isTrue(orL)) {
                                orL
                            } else {
                                Value.from(getValue(AZURE_DEVELOPER_CLI_PUBLIC_ERROR_MESSAGES, Value.Str("unknown")))
                            }
                        }))))
                    })
                getValue(LOGGER, Value.Str("getToken")).info(formatError(scopes, error))
                jsThrow(error)
            }
            if (tryDidRet5) {
                return@closure tryRet5
            }
        })))))
    }

    public companion object {
        public fun newInstance(args: List<Value>): AzureDeveloperCliCredential {
            val instance = AzureDeveloperCliCredential(tenantId = Value.Null, additionallyAllowedTenantIds = Value.Null, timeout = Value.Null, constructor = Value.Null)
            instance.constructor(args)
            return instance
        }

        public fun new(args: List<Value>): Value {
            val instance = AzureDeveloperCliCredential.newInstance(args)
            val inv =
                { m: Value, a: Value ->
                    when (m.toJsString()) {
                        "getToken" -> Value.from(instance.getToken(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        else -> Value.Null
                    }
                }
            val get =
                { k: Value ->
                    when (k.toJsString()) {
                        "tenantId" -> instance.tenantId.clone()
                        "additionallyAllowedTenantIds" -> instance.additionallyAllowedTenantIds.clone()
                        "timeout" -> instance.timeout.clone()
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
