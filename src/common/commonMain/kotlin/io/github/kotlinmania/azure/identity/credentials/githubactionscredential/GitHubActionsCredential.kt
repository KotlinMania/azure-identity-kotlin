// port-lint: source credentials/gitHubActionsCredential.rs
package io.github.kotlinmania.azure.identity.credentials.githubactionscredential

import io.github.kotlinmania.azure.identity.client.identityclient.IdentityClient
import io.github.kotlinmania.azure.identity.credentials.clientassertioncredential.ClientAssertionCredential
import io.github.kotlinmania.azure.identity.errors.AuthenticationError
import io.github.kotlinmania.azure.identity.errors.CredentialUnavailableError
import io.github.kotlinmania.azure.identity.util.authorityhost.getAuthorityHost
import io.github.kotlinmania.azure.identity.util.logging.credentialLogger
import io.github.kotlinmania.azure.identity.util.tenantidutils.checkTenantId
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

public val CREDENTIAL_NAME: Value = Value.Str("GitHubActionsCredential")

public val LOGGER: Value = credentialLogger(CREDENTIAL_NAME, Value.Null)

public val TROUBLESHOOTING_GUIDE: Value = Value.Str("https://aka.ms/azsdk/js/identity/troubleshoot")

public val ERROR_MESSAGES: Value =
    run {
        val m80 = Value.mapNew()
        setValue(m80, Value.Str("TENANT_ID_REQUIRED"), Value.from(Value.strFrom(RustAllocString.from("$CREDENTIAL_NAME: is unavailable. Set the AZURE_TENANT_ID environment variable to use this credential."))))
        setValue(m80, Value.Str("CLIENT_ID_REQUIRED"), Value.from(Value.strFrom(RustAllocString.from("$CREDENTIAL_NAME: is unavailable. Set the AZURE_CLIENT_ID environment variable to use this credential."))))
        setValue(m80, Value.Str("GITHUB_ENV_VARS_REQUIRED"), Value.from({ missing: Value -> Value.strFrom(RustAllocString.from("$CREDENTIAL_NAME: is unavailable. Ensure that you're running this task in a GitHub Actions workflow with 'permissions: id-token: write' so that the following missing system variable(s) can be defined: $missing. See the troubleshooting guide for more information: $TROUBLESHOOTING_GUIDE")) }))
        setValue(m80, Value.Str("UNSUPPORTED_AUTHORITY_HOST"), Value.from({ authorityHost: Value -> Value.strFrom(RustAllocString.from("$CREDENTIAL_NAME: is unavailable. The authority host \"$authorityHost\" is not supported.")) }))
        setValue(m80, Value.Str("NULL_OIDC_TOKEN"), Value.from(Value.strFrom(RustAllocString.from("$CREDENTIAL_NAME: Authentication Failed. Received null token from OIDC request."))))
        setValue(m80, Value.Str("OIDC_REQUEST_FAILED"), Value.from({ status: Value -> Value.strFrom(RustAllocString.from("$CREDENTIAL_NAME: Authentication Failed. OIDC request returned status code $status.")) }))
        setValue(m80, Value.Str("OIDC_VALUE_MISSING"), Value.from(Value.strFrom(RustAllocString.from("$CREDENTIAL_NAME: Authentication Failed. \"value\" field not detected in the response."))))
        setValue(m80, Value.Str("OIDC_RESPONSE_PARSE_FAILED"), Value.from(Value.strFrom(RustAllocString.from("$CREDENTIAL_NAME: Authentication Failed. Failed to parse OIDC response."))))
        m80
    }

public val AUDIENCE_BY_AUTHORITY_HOST: Value =
    run {
        val m81 = Value.mapNew()
        setValue(m81, Value.Str("login.microsoftonline.com"), Value.from(Value.Str("api://AzureADTokenExchange")))
        setValue(m81, Value.Str("login.chinacloudapi.cn"), Value.from(Value.Str("api://AzureADTokenExchangeChina")))
        setValue(m81, Value.Str("login.microsoftonline.us"), Value.from(Value.Str("api://AzureADTokenExchangeUSGov")))
        setValue(m81, Value.Str("login.sovcloud-identity.fr"), Value.from(Value.Str("api://AzureADTokenExchangeFrance")))
        setValue(m81, Value.Str("login.sovcloud-identity.de"), Value.from(Value.Str("api://AzureADTokenExchangeGermany")))
        setValue(m81, Value.Str("login.sovcloud-identity.sg"), Value.from(Value.Str("api://AzureADTokenExchangeGovSG")))
        m81
    }

/**
 * * Derives the OIDC audience from the authority host for sovereign cloud support.
 * * @internal
 */
public fun deriveAudience(authorityHost: Value): Value {
    var hostname: Value = Value.Null
    val tryResult =
        tsTry({
            hostname = toLowerCase(getValue(Value.urlNew(listOf(Value.from(authorityHost))), Value.Str("hostname")))
        })
    if (tryResult != null) {
        jsThrow(Value.from(CredentialUnavailableError.new(listOf(Value.from(invokeMethod((ERROR_MESSAGES), "UNSUPPORTED_AUTHORITY_HOST", listOf(Value.from(authorityHost))))))))
    }
    val audience: Value = getValue(AUDIENCE_BY_AUTHORITY_HOST, hostname)
    if (!isTrue(audience)) {
        jsThrow(Value.from(CredentialUnavailableError.new(listOf(Value.from(invokeMethod((ERROR_MESSAGES), "UNSUPPORTED_AUTHORITY_HOST", listOf(Value.from(authorityHost))))))))
    }
    return audience
}

public open class GitHubActionsCredential(
    public var clientAssertionCredential: Value,
    public var identityClient: Value,
) {
    public open fun clone(): GitHubActionsCredential = GitHubActionsCredential(clientAssertionCredential, identityClient)

    override fun toString(): String = "GitHubActionsCredential(clientAssertionCredential=$clientAssertionCredential, identityClient=$identityClient)"

    public open fun constructor(ctorArgs: List<Value>) {
        val options: Value = getArg(ctorArgs, 0, Value.mapNew())
        val tenantId: Value = getValue(process.env, Value.Str("AZURE_TENANT_ID"))
        val clientId: Value = getValue(process.env, Value.Str("AZURE_CLIENT_ID"))
        if (!isTrue(tenantId)) {
            jsThrow(Value.from(CredentialUnavailableError.new(listOf(Value.from(getValue(ERROR_MESSAGES, Value.Str("TENANT_ID_REQUIRED")))))))
        }
        if (!isTrue(clientId)) {
            jsThrow(Value.from(CredentialUnavailableError.new(listOf(Value.from(getValue(ERROR_MESSAGES, Value.Str("CLIENT_ID_REQUIRED")))))))
        }
        this.identityClient = Value.from(IdentityClient.new(listOf(Value.from(options))))
        checkTenantId(LOGGER, tenantId)
        val oidcRequestUrl: Value = getValue(process.env, Value.Str("ACTIONS_ID_TOKEN_REQUEST_URL"))
        val oidcRequestToken: Value = getValue(process.env, Value.Str("ACTIONS_ID_TOKEN_REQUEST_TOKEN"))
        if (!isTrue(oidcRequestUrl) || !isTrue(oidcRequestToken)) {
            var missing: Value =
                join(Value.arrayFrom(listOf(Value.from((if (!isTrue(oidcRequestUrl)) {
                    Value.Str("ACTIONS_ID_TOKEN_REQUEST_URL")
                } else {
                    Value.Str("")
                })), Value.from((if (!isTrue(oidcRequestToken)) {
                    Value.Str("ACTIONS_ID_TOKEN_REQUEST_TOKEN")
                } else {
                    Value.Str("")
                })))).filter({ x: Value -> Value.Bool(isTrue(x)) }), Value.Str(", "))
            jsThrow(Value.from(CredentialUnavailableError.new(listOf(Value.from(invokeMethod((ERROR_MESSAGES), "GITHUB_ENV_VARS_REQUIRED", listOf(Value.from(missing))))))))
        }
        val authorityHost: Value = getAuthorityHost(options)
        val audience: Value = deriveAudience(authorityHost)
        LOGGER.info(Value.strFrom(RustAllocString.from("Invoking GitHubActionsCredential with tenant ID: $tenantId, client ID: $clientId")))
        this.clientAssertionCredential = Value.from(ClientAssertionCredential.new(listOf(
            Value.from(tenantId),
            Value.from(clientId),
            Value.from(Value.from({ boundArg: Value -> Value.from(this.requestOidcToken(oidcRequestUrl.clone(), oidcRequestToken.clone(), audience.clone())) })),
            Value.from(options),
        )))
    }

    /**
     * * Authenticates with Microsoft Entra ID and returns an access token if successful.
     * * If authentication fails, a (@link CredentialUnavailableError) or
     * * (@link AuthenticationError) will be thrown with the details of the failure.
     * *
     * * @param scopes - The list of scopes for which the token will have access.
     * * @param options - The options used to configure any requests this
     * *                TokenCredential implementation might make.
     */
    public open fun getToken(scopes: Value, options: Value): Value {
        getValue(LOGGER, Value.Str("getToken")).info(
            Value.strFrom(RustAllocString.from("Using the scopes " + ((if (
                when (scopes) {
                    is Value.Array -> true
                    else -> false
                }
            ) {
                join(scopes, Value.Str(", "))
            } else {
                scopes.clone()
            })))),
        )
        return invokeMethod((this.clientAssertionCredential), "getToken", listOf(Value.from(scopes), Value.from(options)))
    }

    /**
     * * Requests an OIDC token from the GitHub Actions OIDC provider.
     */
    public open fun requestOidcToken(oidcRequestUrl: Value, oidcRequestToken: Value, audience: Value): Value {
        LOGGER.info(Value.Str("Requesting OIDC token from GitHub Actions..."))
        // GitHub OIDC endpoint uses GET (not POST like Azure Pipelines).
        // Audience is appended as a query parameter.
        val url = Value.urlNew(listOf(Value.from(oidcRequestUrl)))
        getValue(url, Value.Str("searchParams")).set(Value.Str("audience"), audience)
        var request: Value =
            createPipelineRequest(run {
                val m82 = Value.mapNew()
                setValue(m82, Value.Str("url"), Value.from(Value.strFrom(RustAllocString.from("$url"))))
                setValue(m82, Value.Str("method"), Value.from(Value.Str("GET")))
                setValue(m82, Value.Str("headers"), Value.from(createHttpHeaders(run {
                    val m83 = Value.mapNew()
                    setValue(m83, Value.Str("Authorization"), Value.from(Value.strFrom(RustAllocString.from("Bearer $oidcRequestToken"))))
                    m83
                })))
                m82
            })
        val response: Value = invokeMethod((this.identityClient), "sendRequest", listOf(Value.from(request)))
        return handleOidcResponse(response)
    }

    public companion object {
        public fun newInstance(args: List<Value>): GitHubActionsCredential {
            val instance = GitHubActionsCredential(clientAssertionCredential = Value.Null, identityClient = Value.Null)
            instance.constructor(args)
            return instance
        }

        public fun new(args: List<Value>): Value {
            val instance = GitHubActionsCredential.newInstance(args)
            val inv =
                { m: Value, a: Value ->
                    when (m.toJsString()) {
                        "getToken" -> Value.from(instance.getToken(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        "requestOidcToken" -> Value.from(instance.requestOidcToken(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L)), getValue(a, Value.Int(2L))))
                        else -> Value.Null
                    }
                }
            val get =
                { k: Value ->
                    when (k.toJsString()) {
                        "clientAssertionCredential" -> instance.clientAssertionCredential.clone()
                        "identityClient" -> instance.identityClient.clone()
                        else -> Value.Null
                    }
                }
            val set =
                { k: Value, v: Value ->
                    when (k.toJsString()) {
                        "clientAssertionCredential" -> {
                            instance.clientAssertionCredential = v
                        }
                        "identityClient" -> {
                            instance.identityClient = v
                        }
                        else -> {}
                    }
                }
            return makeTsObject(instance, inv, get, set)
        }
    }
}

/**
 * * Parses the OIDC token response from GitHub's OIDC provider.
 * * @internal
 */
public fun handleOidcResponse(response: Value): Value {
    val text: Value = getValue(response, Value.Str("bodyAsText"))
    if (!isTrue(text)) {
        LOGGER.error(Value.strFrom(RustAllocString.from((getValue(ERROR_MESSAGES, Value.Str("NULL_OIDC_TOKEN"))).toString() + " Status code: " + (getValue(response, Value.Str("status"))) + ".")))
        jsThrow(Value.from(AuthenticationError.new(listOf(Value.from(getValue(response, Value.Str("status"))), Value.from(run {
            val m84 = Value.mapNew()
            setValue(m84, Value.Str("error"), Value.from(getValue(ERROR_MESSAGES, Value.Str("NULL_OIDC_TOKEN"))))
            setValue(m84, Value.Str("error_description"), Value.from(Value.strFrom(RustAllocString.from("Status code: " + (getValue(response, Value.Str("status"))) + ". See the troubleshooting guide for more information: " + TROUBLESHOOTING_GUIDE))))
            m84
        })))))
    }
    if (!isEqual(getValue(response, Value.Str("status")), Value.Int(200L))) {
        val errorMessage: Value = invokeMethod((ERROR_MESSAGES), "OIDC_REQUEST_FAILED", listOf(Value.from(getValue(response, Value.Str("status")))))
        LOGGER.error(errorMessage)
        jsThrow(Value.from(AuthenticationError.new(listOf(Value.from(getValue(response, Value.Str("status"))), Value.from(run {
            val m85 = Value.mapNew()
            setValue(m85, Value.Str("error"), Value.from(errorMessage.clone()))
            setValue(m85, Value.Str("error_description"), Value.from(Value.strFrom(RustAllocString.from("See the troubleshooting guide for more information: $TROUBLESHOOTING_GUIDE"))))
            m85
        })))))
    }
    var result: Value = Value.Null
    val tryResult =
        tsTry({
            result = jsonParse(text)
        })
    if (tryResult != null) {
        LOGGER.error(getValue(ERROR_MESSAGES, Value.Str("OIDC_RESPONSE_PARSE_FAILED")))
        jsThrow(Value.from(AuthenticationError.new(listOf(Value.from(getValue(response, Value.Str("status"))), Value.from(run {
            val m86 = Value.mapNew()
            setValue(m86, Value.Str("error"), Value.from(getValue(ERROR_MESSAGES, Value.Str("OIDC_RESPONSE_PARSE_FAILED"))))
            setValue(m86, Value.Str("error_description"), Value.from(Value.strFrom(RustAllocString.from("See the troubleshooting guide for more information: $TROUBLESHOOTING_GUIDE"))))
            m86
        })))))
    }
    if (
        when (result) {
            is Value.Map -> true
            else -> false
        } && (result != Value.Null) && isTrue(inOp(Value.Str("value"), result)) &&
        when (getValue(result, Value.Str("value"))) {
            is Value.Str -> true
            else -> false
        } && isTrue(getValue(result, Value.Str("value")))
    ) {
        return getValue(result, Value.Str("value"))
    }
    val errorMessage1: Value = getValue(ERROR_MESSAGES, Value.Str("OIDC_VALUE_MISSING"))
    LOGGER.error(errorMessage1)
    jsThrow(Value.from(AuthenticationError.new(listOf(Value.from(getValue(response, Value.Str("status"))), Value.from(run {
        val m87 = Value.mapNew()
        setValue(m87, Value.Str("error"), Value.from(errorMessage1.clone()))
        setValue(m87, Value.Str("error_description"), Value.from(Value.strFrom(RustAllocString.from("See the troubleshooting guide for more information: $TROUBLESHOOTING_GUIDE"))))
        m87
    })))))
}
