// port-lint: source client/identityClient.rs
package io.github.kotlinmania.azure.identity.client.identityclient

import io.github.kotlinmania.azure.identity.constants.SDK_VERSION
import io.github.kotlinmania.azure.identity.credentials.managedidentitycredential.utils.parseExpirationTimestamp
import io.github.kotlinmania.azure.identity.credentials.managedidentitycredential.utils.parseRefreshTimestamp
import io.github.kotlinmania.azure.identity.errors.AUTHENTICATION_ERROR_NAME
import io.github.kotlinmania.azure.identity.errors.AuthenticationError
import io.github.kotlinmania.azure.identity.util.authorityhost.getAuthorityHost
import io.github.kotlinmania.azure.identity.util.identitytokenendpoint.getIdentityTokenEndpointSuffix
import io.github.kotlinmania.azure.identity.util.logging.LOGGER
import io.github.kotlinmania.azure.identity.util.tracing.TRACING_CLIENT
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

public val NO_CORRELATION_ID: Value = Value.Str("noCorrelationId")

public val HTTP_STATUS: Value =
    run {
        val m1 = Value.mapNew()
        setValue(m1, Value.Str("CLIENT_ERROR_RANGE_START"), Value.from(Value.Int(400L)))
        setValue(m1, Value.Str("CLIENT_ERROR_RANGE_END"), Value.from(Value.Int(499L)))
        setValue(m1, Value.Str("SERVER_ERROR_RANGE_START"), Value.from(Value.Int(500L)))
        setValue(m1, Value.Str("SERVER_ERROR_RANGE_END"), Value.from(Value.Int(599L)))
        m1
    }

/**
 * * An internal type used to communicate details of a token request's
 * * response that should not be sent back as part of the access token.
 */
public open class TokenResponse(
    public var accessToken: Value,
    public var refreshToken: RustAllocString?,
) {
    public open fun clone(): TokenResponse = TokenResponse(accessToken, refreshToken)

    override fun toString(): String = "TokenResponse(accessToken=$accessToken, refreshToken=$refreshToken)"

    public companion object
}

public open class IdentityClient(
    public var authorityHost: Value,
    public var allowLoggingAccountIdentifiers: Value,
    public var abortControllers: Value,
    public var allowInsecureConnection: Value,
    @get:kotlin.jvm.JvmName("tokenCredentialOptionsField") public var tokenCredentialOptions: Value,
    public var superRef: Value,
) {
    public open fun clone(): IdentityClient = IdentityClient(authorityHost, allowLoggingAccountIdentifiers, abortControllers, allowInsecureConnection, tokenCredentialOptions, superRef)

    override fun toString(): String = "IdentityClient(authorityHost=$authorityHost, allowLoggingAccountIdentifiers=$allowLoggingAccountIdentifiers, abortControllers=$abortControllers, allowInsecureConnection=$allowInsecureConnection, tokenCredentialOptions=$tokenCredentialOptions, superRef=$superRef)"

    public open fun constructor(ctorArgs: List<Value>) {
        val options: Value = getArg(ctorArgs, 0, Value.Null)
        val packageDetails: Value = Value.strFrom(RustAllocString.from("azsdk-js-identity/$SDK_VERSION"))
        var userAgentPrefix: Value =
            (if (isTrue(getValue(getValue(options, Value.Str("userAgentOptions")), Value.Str("userAgentPrefix")))) {
                Value.strFrom(RustAllocString.from((getValue(getValue(options, Value.Str("userAgentOptions")), Value.Str("userAgentPrefix"))).toString() + " " + packageDetails))
            } else {
                Value.strFrom(RustAllocString.from("$packageDetails"))
            })
        val baseUri: Value = getAuthorityHost(options)
        if (!isTrue((startsWith(baseUri, Value.Str("https:"))))) {
            jsThrow(Value.Str("The authorityHost address must use the 'https' protocol."))
        }
        run {
            this.superRef = ServiceClient.new(listOf(Value.from(run {
                val m5 = Value.mapNew()
                setValue(m5, Value.Str("requestContentType"), Value.from(Value.Str("application/json; charset=utf-8")))
                setValue(m5, Value.Str("retryOptions"), Value.from(run {
                    val m6 = Value.mapNew()
                    setValue(m6, Value.Str("maxRetries"), Value.from(Value.Int(3L)))
                    m6
                }))
                mergeObject(m5, (options))
                setValue(m5, Value.Str("userAgentOptions"), Value.from(run {
                    val m7 = Value.mapNew()
                    setValue(m7, Value.Str("userAgentPrefix"), Value.from(userAgentPrefix.clone()))
                    m7
                }))
                setValue(m5, Value.Str("baseUri"), Value.from(baseUri.clone()))
                m5
            })))
            run {
                val sv = getValue(this.superRef, Value.Str("authorityHost"))
                if (!isNull(sv)) {
                    this.authorityHost = sv
                }
            }
            run {
                val sv1 = getValue(this.superRef, Value.Str("allowLoggingAccountIdentifiers"))
                if (!isNull(sv1)) {
                    this.allowLoggingAccountIdentifiers = sv1
                }
            }
            run {
                val sv2 = getValue(this.superRef, Value.Str("abortControllers"))
                if (!isNull(sv2)) {
                    this.abortControllers = sv2
                }
            }
            run {
                val sv3 = getValue(this.superRef, Value.Str("allowInsecureConnection"))
                if (!isNull(sv3)) {
                    this.allowInsecureConnection = sv3
                }
            }
            run {
                val sv4 = getValue(this.superRef, Value.Str("tokenCredentialOptions"))
                if (!isNull(sv4)) {
                    this.tokenCredentialOptions = sv4
                }
            }
        }
        this.authorityHost = baseUri
        this.abortControllers = Value.from(Value.mapNew())
        this.allowLoggingAccountIdentifiers = getValue(getValue(options, Value.Str("loggingOptions")), Value.Str("allowLoggingAccountIdentifiers"))
        // used for WorkloadIdentity
        this.tokenCredentialOptions = run {
            val m8 = Value.mapNew()
            mergeObject(m8, (options))
            m8
        }
        // used for ManagedIdentity
        if (isTrue(getValue(options, Value.Str("allowInsecureConnection")))) {
            this.allowInsecureConnection = getValue(options, Value.Str("allowInsecureConnection"))
        }
    }

    public open fun sendTokenRequest(request: Value): Value {
        LOGGER.info(Value.strFrom(RustAllocString.from("IdentityClient: sending token request to [" + (getValue(request, Value.Str("url"))) + "]")))
        val response: Value = invokeMethod(this.superRef, "sendRequest", listOf(Value.from(request)))
        if (isTrue(getValue(response, Value.Str("bodyAsText"))) && isTrue((isEqual(getValue(response, Value.Str("status")), Value.Int(200L)) || isEqual(getValue(response, Value.Str("status")), Value.Int(201L))))) {
            val parsedBody: Value = jsonParse(getValue(response, Value.Str("bodyAsText")))
            if (!isTrue(getValue(parsedBody, Value.Str("access_token")))) {
                return Value.Null
            }
            this.logIdentifiers(response)
            var token: Value = run {
                val m9 = Value.mapNew()
                setValue(m9, Value.Str("accessToken"), Value.from(run {
                    val m10 = Value.mapNew()
                    setValue(m10, Value.Str("token"), Value.from(getValue(parsedBody, Value.Str("access_token"))))
                    setValue(m10, Value.Str("expiresOnTimestamp"), Value.from(parseExpirationTimestamp(parsedBody)))
                    setValue(m10, Value.Str("refreshAfterTimestamp"), Value.from(parseRefreshTimestamp(parsedBody)))
                    setValue(m10, Value.Str("tokenType"), Value.from(Value.Str("Bearer")))
                    m10
                }))
                setValue(m9, Value.Str("refreshToken"), Value.from(getValue(parsedBody, Value.Str("refresh_token"))))
                m9
            }
            LOGGER.info(Value.strFrom(RustAllocString.from("IdentityClient: [" + (getValue(request, Value.Str("url"))) + "] token acquired, expires on " + (getValue(getValue(token, Value.Str("accessToken")), Value.Str("expiresOnTimestamp"))))))
            return token
        } else {
            val error = Value.from(AuthenticationError.new(listOf(Value.from(getValue(response, Value.Str("status"))), Value.from(getValue(response, Value.Str("bodyAsText"))))))
            LOGGER.warning(Value.strFrom(RustAllocString.from("IdentityClient: authentication error. HTTP status: " + (getValue(response, Value.Str("status"))) + ", " + (getValue(getValue(error, Value.Str("errorResponse")), Value.Str("errorDescription"))))))
            jsThrow(error)
        }
        return Value.Null
    }

    public open fun refreshAccessToken(tenantId: Value, clientId: Value, scopes: Value, refreshToken: Value, clientSecret: Value, options: Value): Value {
        var options1 = options
        if (isNull(options1)) {
            options1 = Value.from(Value.mapNew())
        }
        if ((refreshToken == Value.Null)) {
            return Value.Null
        }
        LOGGER.info(Value.strFrom(RustAllocString.from("IdentityClient: refreshing access token with client ID: $clientId, scopes: $scopes started")))
        var refreshParams: Value = run {
            val m11 = Value.mapNew()
            setValue(m11, Value.Str("grant_type"), Value.from(Value.Str("refresh_token")))
            setValue(m11, Value.Str("client_id"), Value.from(clientId.clone()))
            setValue(m11, Value.Str("refresh_token"), Value.from(refreshToken.clone()))
            setValue(m11, Value.Str("scope"), Value.from(scopes.clone()))
            m11
        }
        if ((clientSecret != Value.Null)) {
            setValue(refreshParams, Value.Str("client_secret"), clientSecret)
        }
        val query = URLSearchParams.new(listOf(Value.from(refreshParams)))
        return Value.from(invokeMethod((TRACING_CLIENT), "withSpan", listOf(Value.from(Value.Str("IdentityClient.refreshAccessToken")), Value.from(options1), Value.from(Value.from(closure@{ updatedOptions: Value ->
            var tryRet1: Value = Value.Null
            var tryDidRet1: Boolean = false
            val tryResult =
                tsTry(closure1@{
                    var urlSuffix: Value = getIdentityTokenEndpointSuffix(tenantId)
                    var request: Value =
                        createPipelineRequest(run {
                            val m12 = Value.mapNew()
                            setValue(m12, Value.Str("url"), Value.from(Value.strFrom(RustAllocString.from("${this.authorityHost}/$tenantId/$urlSuffix"))))
                            setValue(m12, Value.Str("method"), Value.from(Value.Str("POST")))
                            setValue(m12, Value.Str("body"), Value.from(Value.strFrom(RustAllocString.from("$query"))))
                            setValue(m12, Value.Str("abortSignal"), Value.from(getValue(options1, Value.Str("abortSignal"))))
                            setValue(m12, Value.Str("headers"), Value.from(createHttpHeaders(run {
                                val m13 = Value.mapNew()
                                setValue(m13, Value.Str("Accept"), Value.from(Value.Str("application/json")))
                                setValue(m13, Value.Str("Content-Type"), Value.from(Value.Str("application/x-www-form-urlencoded")))
                                m13
                            })))
                            setValue(m12, Value.Str("tracingOptions"), Value.from(getValue(updatedOptions, Value.Str("tracingOptions"))))
                            m12
                        })
                    var response: Value = this.sendTokenRequest(request)
                    LOGGER.info(Value.strFrom(RustAllocString.from("IdentityClient: refreshed token for client ID: $clientId")))
                    tryRet1 = Value.from(response)
                    tryDidRet1 = true
                    return@closure1 Value.Null
                })
            if (tryResult != null) {
                val tryErr = tryResult
                val err: Value = tryErr.clone()
                if (isEqual(getValue(err, Value.Str("name")), AUTHENTICATION_ERROR_NAME) && isEqual(getValue(getValue(err, Value.Str("errorResponse")), Value.Str("error")), Value.Str("interaction_required"))) {
                    // It's likely that the refresh token has expired, so
                    // return null so that the credential implementation will
                    // initiate the authentication flow again.
                    LOGGER.info(Value.strFrom(RustAllocString.from("IdentityClient: interaction required for client ID: $clientId")))
                    return@closure Value.Null
                } else {
                    LOGGER.warning(Value.strFrom(RustAllocString.from("IdentityClient: failed refreshing token for client ID: $clientId: $err")))
                    jsThrow(err)
                }
            }
            if (tryDidRet1) {
                return@closure tryRet1
            }
        })))))
    }

    // Here is a custom layer that allows us to abort requests that go through MSAL,
    // since MSAL doesn't allow us to pass options all the way through.
    public open fun generateAbortSignal(correlationId: Value): Value {
        val controller = AbortController.new(listOf())
        var controllers: Value = run {
            val orL = Value.from(this.abortControllers.get(correlationId))
            if (isTrue(orL)) {
                orL
            } else {
                Value.from(Value.arrayNew())
            }
        }
        appendToArray(controllers, controller.clone())
        this.abortControllers.set(correlationId, controllers)
        val existingOnAbort: Value = getValue(getValue(controller, Value.Str("signal")), Value.Str("onabort"))
        setValue(getValue(controller, Value.Str("signal")), Value.Str("onabort"), { params: Value ->
            this.abortControllers.set(correlationId, Value.Null)
            if (isTrue(existingOnAbort)) {
                invokeMethod((existingOnAbort), "apply", listOf(Value.from(getValue(controller, Value.Str("signal"))), Value.from(params)))
            }
        })
        return getValue(controller, Value.Str("signal"))
    }

    public open fun abortRequests(correlationId: Value) {
        var key: Value = run {
            val orL = Value.from(correlationId)
            if (isTrue(orL)) {
                orL
            } else {
                Value.from(NO_CORRELATION_ID)
            }
        }
        var controllers: Value =
            Value.arrayFrom(listOf(Value.from((run {
                val orL1 = Value.from(this.abortControllers.get(key))
                if (isTrue(orL1)) {
                    orL1
                } else {
                    Value.from(Value.arrayNew())
                }
            })), Value.from((run {
                val orL2 = Value.from(this.abortControllers.get(NO_CORRELATION_ID))
                if (isTrue(orL2)) {
                    orL2
                } else {
                    Value.from(Value.arrayNew())
                }
            }))))
        if (!isTrue(Value.Int(controllers.len().toLong()))) {
            return
        }
        for (controller in iterValues((controllers))) {
            invokeMethod((controller), "abort", listOf())
        }
        this.abortControllers.set(key, Value.Null)
    }

    public open fun getCorrelationId(options: Value): Value {
        var parameter: Value =
            split(getValue(options, Value.Str("body")), Value.Str("&")).map({ part: Value -> split(part, Value.Str("=")) }).find({ p0: Value ->
                var key: Value = getValue(p0, Value.Int(0L))
                isEqual(key, Value.Str("client-request-id"))
            })
        return Value.from((if (isTrue(parameter) && isTrue(Value.Int(parameter.len().toLong()))) {
            run {
                val orL =
                    Value.from(((parameter
                        .asArray())?.let({ arr -> arr.get(1) }) ?: Value.Null))
                if (isTrue(orL)) {
                    orL
                } else {
                    Value.from(NO_CORRELATION_ID)
                }
            }
        } else {
            NO_CORRELATION_ID.clone()
        }))
    }

    // The MSAL network module methods follow
    public open fun sendGetRequestAsync(url: Value, options: Value): Value {
        var request: Value =
            createPipelineRequest(run {
                val m14 = Value.mapNew()
                setValue(m14, Value.Str("url"), Value.from(url.clone()))
                setValue(m14, Value.Str("method"), Value.from(Value.Str("GET")))
                setValue(m14, Value.Str("body"), Value.from(getValue(options, Value.Str("body"))))
                setValue(m14, Value.Str("allowInsecureConnection"), Value.from(this.allowInsecureConnection))
                setValue(m14, Value.Str("headers"), Value.from(createHttpHeaders(getValue(options, Value.Str("headers")))))
                setValue(m14, Value.Str("abortSignal"), Value.from(this.generateAbortSignal(NO_CORRELATION_ID.clone())))
                m14
            })
        val response: Value = invokeMethod(this.superRef, "sendRequest", listOf(Value.from(request)))
        this.logIdentifiers(response.clone())
        return run {
            val m15 = Value.mapNew()
            setValue(m15, Value.Str("body"), Value.from(this.parseResponseBody(response.clone())))
            setValue(m15, Value.Str("headers"), Value.from(invokeMethod((getValue(response, Value.Str("headers"))), "toJSON", listOf())))
            setValue(m15, Value.Str("status"), Value.from(getValue(response, Value.Str("status"))))
            m15
        }
    }

    public open fun sendPostRequestAsync(url: Value, options: Value): Value {
        var request: Value =
            createPipelineRequest(run {
                val m16 = Value.mapNew()
                setValue(m16, Value.Str("url"), Value.from(url.clone()))
                setValue(m16, Value.Str("method"), Value.from(Value.Str("POST")))
                setValue(m16, Value.Str("body"), Value.from(getValue(options, Value.Str("body"))))
                setValue(m16, Value.Str("headers"), Value.from(createHttpHeaders(getValue(options, Value.Str("headers")))))
                setValue(m16, Value.Str("allowInsecureConnection"), Value.from(this.allowInsecureConnection))
                setValue(m16, Value.Str("abortSignal"), Value.from(this.generateAbortSignal(this.getCorrelationId(options))))
                m16
            })
        val response: Value = invokeMethod(this.superRef, "sendRequest", listOf(Value.from(request)))
        this.logIdentifiers(response.clone())
        return run {
            val m17 = Value.mapNew()
            setValue(m17, Value.Str("body"), Value.from(this.parseResponseBody(response.clone())))
            setValue(m17, Value.Str("headers"), Value.from(invokeMethod((getValue(response, Value.Str("headers"))), "toJSON", listOf())))
            setValue(m17, Value.Str("status"), Value.from(getValue(response, Value.Str("status"))))
            m17
        }
    }

    /**
     * *
     * * @internal
     */
    public open fun getTokenCredentialOptions(): Value = this.tokenCredentialOptions

    /**
     * * If allowLoggingAccountIdentifiers was set on the constructor options
     * * we try to log the account identifiers by parsing the received access token.
     * *
     * * The account identifiers we try to log are:
     * * - `appid`: The application or Client Identifier.
     * * - `upn`: User Principal Name.
     * *   - It might not be available in some authentication scenarios.
     * *   - If it's not available, we put a Note: "No User Principal Name available".
     * * - `tid`: Tenant Identifier.
     * * - `oid`: Object Identifier of the authenticated user.
     */
    public open fun logIdentifiers(response: Value) {
        if (!isTrue(this.allowLoggingAccountIdentifiers) || !isTrue(getValue(response, Value.Str("bodyAsText")))) {
            return
        }
        val unavailableUpn: Value = Value.Str("No User Principal Name available")
        run<Value> { Value.Null }
        var tryDidRet2: Boolean = false
        val tryResult =
            tsTry(closure2@{
                var parsed: Value = run {
                    val orL = Value.from(getValue(response, Value.Str("parsedBody")))
                    if (isTrue(orL)) {
                        orL
                    } else {
                        Value.from(jsonParse(getValue(response, Value.Str("bodyAsText"))))
                    }
                }
                var accessToken: Value = getValue(parsed, Value.Str("access_token"))
                if (!isTrue(accessToken)) {
                    tryDidRet2 = true
                    return@closure2 Value.Null
                }
                var base64Metadata: Value = getValue(split(accessToken, Value.Str(".")), Value.Int(1L))
                val objDestr18: Value = jsonParse(uint8ArrayToString(stringToUint8Array(base64Metadata, Value.Str("base64url")), Value.Str("utf-8")))
                var appid: Value = getValue(objDestr18, Value.Str("appid"))
                var upn: Value = getValue(objDestr18, Value.Str("upn"))
                var tid: Value = getValue(objDestr18, Value.Str("tid"))
                var oid: Value = getValue(objDestr18, Value.Str("oid"))
                LOGGER.info(
                    Value.strFrom(RustAllocString.from("[Authenticated account] Client ID: $appid. Tenant ID: $tid. User Principal Name: ${run {
                        val orL1 = Value.from(upn)
                        if (isTrue(orL1)) {
                            orL1
                        } else {
                            Value.from(unavailableUpn)
                        }
                    }}. Object ID (user): $oid")),
                )
            })
        if (tryResult != null) {
            val tryErr = tryResult
            val e: Value = tryErr.clone()
            LOGGER.warning(Value.Str("allowLoggingAccountIdentifiers was set, but we couldn't log the account information. Error:"), getValue(e, Value.Str("message")))
        }
        if (tryDidRet2) {
            return
        }
    }

    /**
     * * Parses the response body if possible. Add error properties if parsing fails.
     * * This follows MSAL INetworkModule behavior so the response is in expected format.
     */
    public open fun parseResponseBody(response: Value): Value {
        var parsedBody: Value = Value.Null
        val tryResult =
            tsTry({
                parsedBody = jsonParse(run {
                    val orL = Value.from(getValue(response, Value.Str("bodyAsText")))
                    if (isTrue(orL)) {
                        orL
                    } else {
                        Value.from(Value.Str(""))
                    }
                })
            })
        if (tryResult != null) {
            val tryErr = tryResult
            val error: Value = tryErr.clone()
            LOGGER.info(Value.strFrom(RustAllocString.from("IdentityClient: Could not parse response body: $error")))
            var errorType: Value = Value.Null
            var errorDescriptionHelper: Value = Value.Null
            if (isGreaterThanOrEqual(getValue(response, Value.Str("status")), getValue(HTTP_STATUS, Value.Str("CLIENT_ERROR_RANGE_START"))) && isLessThanOrEqual(getValue(response, Value.Str("status")), getValue(HTTP_STATUS, Value.Str("CLIENT_ERROR_RANGE_END")))) {
                errorType = Value.Str("client_error")
                errorDescriptionHelper = Value.Str("A client")
            } else if (isGreaterThanOrEqual(getValue(response, Value.Str("status")), getValue(HTTP_STATUS, Value.Str("SERVER_ERROR_RANGE_START"))) && isLessThanOrEqual(getValue(response, Value.Str("status")), getValue(HTTP_STATUS, Value.Str("SERVER_ERROR_RANGE_END")))) {
                errorType = Value.Str("server_error")
                errorDescriptionHelper = Value.Str("A server")
            } else {
                errorType = Value.Str("unknown_error")
                errorDescriptionHelper = Value.Str("An unknown")
            }
            var errorDescriptionLines: Value =
                Value.arrayFrom(listOf(Value.from(Value.strFrom(RustAllocString.from("$errorDescriptionHelper error occured."))), Value.from(Value.strFrom(RustAllocString.from("Http status code: " + (getValue(response, Value.Str("status")))))), Value.from(Value.strFrom(RustAllocString.from("Http status message: " + (run {
                    val orL = Value.from(getValue(response, Value.Str("bodyAsText")))
                    if (isTrue(orL)) {
                        orL
                    } else {
                        Value.from(Value.Str("Unknown"))
                    }
                })))), Value.from(Value.strFrom(RustAllocString.from("Headers: " + (jsonStringify(getValue(response, Value.Str("headers")))))))))
            parsedBody = run {
                val m21 = Value.mapNew()
                setValue(m21, Value.Str("error"), Value.from(errorType.clone()))
                setValue(m21, Value.Str("error_description"), Value.from(join(errorDescriptionLines, Value.Str("\n"))))
                m21
            }
        }
        return parsedBody
    }

    public companion object {
        public fun newInstance(args: List<Value>): IdentityClient {
            val instance = IdentityClient(authorityHost = Value.Null, allowLoggingAccountIdentifiers = Value.Null, abortControllers = Value.Null, allowInsecureConnection = Value.Bool(false), tokenCredentialOptions = Value.Null, superRef = Value.Null)
            instance.constructor(args)
            return instance
        }

        public fun new(args: List<Value>): Value {
            val instance = IdentityClient.newInstance(args)
            val inv =
                { m: Value, a: Value ->
                    when (m.toJsString()) {
                        "sendTokenRequest" -> Value.from(instance.sendTokenRequest(getValue(a, Value.Int(0L))))
                        "refreshAccessToken" -> Value.from(instance.refreshAccessToken(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L)), getValue(a, Value.Int(2L)), getValue(a, Value.Int(3L)), getValue(a, Value.Int(4L)), getValue(a, Value.Int(5L))))
                        "generateAbortSignal" -> Value.from(instance.generateAbortSignal(getValue(a, Value.Int(0L))))
                        "abortRequests" -> {
                            instance.abortRequests(getValue(a, Value.Int(0L)))
                            Value.Null
                        }
                        "getCorrelationId" -> Value.from(instance.getCorrelationId(getValue(a, Value.Int(0L))))
                        "sendGetRequestAsync" -> Value.from(instance.sendGetRequestAsync(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        "sendPostRequestAsync" -> Value.from(instance.sendPostRequestAsync(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        "getTokenCredentialOptions" -> Value.from(instance.getTokenCredentialOptions())
                        "logIdentifiers" -> {
                            instance.logIdentifiers(getValue(a, Value.Int(0L)))
                            Value.Null
                        }
                        "parseResponseBody" -> Value.from(instance.parseResponseBody(getValue(a, Value.Int(0L))))
                        else -> invokeMethodArr(instance.superRef, m, a)
                    }
                }
            val get =
                { k: Value ->
                    when (k.toJsString()) {
                        "authorityHost" -> instance.authorityHost.clone()
                        "allowLoggingAccountIdentifiers" -> instance.allowLoggingAccountIdentifiers.clone()
                        "abortControllers" -> instance.abortControllers.clone()
                        "allowInsecureConnection" -> instance.allowInsecureConnection.clone()
                        "tokenCredentialOptions" -> instance.tokenCredentialOptions.clone()
                        else -> getValue(instance.superRef, k)
                    }
                }
            val set =
                { k: Value, v: Value ->
                    when (k.toJsString()) {
                        "authorityHost" -> {
                            instance.authorityHost = v
                        }
                        "allowLoggingAccountIdentifiers" -> {
                            instance.allowLoggingAccountIdentifiers = v
                        }
                        "abortControllers" -> {
                            instance.abortControllers = v
                        }
                        "allowInsecureConnection" -> {
                            instance.allowInsecureConnection = v
                        }
                        "tokenCredentialOptions" -> {
                            instance.tokenCredentialOptions = v
                        }
                        else -> {
                            setValue(instance.superRef, k, v)
                        }
                    }
                }
            val obj = makeTsObject(instance.clone(), inv, get, set)
            setValue(instance.superRef, Value.Str("__self"), obj.clone())
            return obj
        }
    }
}
