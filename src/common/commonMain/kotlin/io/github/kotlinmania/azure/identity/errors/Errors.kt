// port-lint: source errors.rs
package io.github.kotlinmania.azure.identity.errors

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
 * * See the official documentation for more details:
 * *
 * * https://learn.microsoft.com/azure/active-directory/develop/v1-protocols-oauth-code#error-response-1
 * *
 * * NOTE: This documentation is for v1 OAuth support but the same error
 * * response details still apply to v2.
 */
public open class ErrorResponse internal constructor(
    public var error: RustAllocString,
    public var errorDescription: RustAllocString,
    errorCodesCtorArg: Vec<Double, Global>?,
    public var timestamp: RustAllocString?,
    public var traceId: RustAllocString?,
    public var correlationId: RustAllocString?,
    public var tsData: Value,
) {
    public var errorCodes: Vec<Double, Global>? = errorCodesCtorArg
        internal set

    public open fun clone(): ErrorResponse = ErrorResponse(error, errorDescription, errorCodes, timestamp, traceId, correlationId, tsData)

    override fun toString(): String = "ErrorResponse(error=$error, errorDescription=$errorDescription, errorCodes=$errorCodes, timestamp=$timestamp, traceId=$traceId, correlationId=$correlationId, tsData=$tsData)"

    public companion object {
        public operator fun invoke(
            error: RustAllocString,
            errorDescription: RustAllocString,
            errorCodes: Vec<Double, Global>?,
            timestamp: RustAllocString?,
            traceId: RustAllocString?,
            correlationId: RustAllocString?,
            tsData: Value,
        ): ErrorResponse = ErrorResponse(
            error = error,
            errorDescription = errorDescription,
            errorCodesCtorArg = errorCodes,
            timestamp = timestamp,
            traceId = traceId,
            correlationId = correlationId,
            tsData = tsData,
        )
    }
}

/**
 * * Used for internal deserialization of OAuth responses. Public model is ErrorResponse
 * * @internal
 */
public open class OAuthErrorResponse internal constructor(
    public var error: RustAllocString,
    public var errorDescription: RustAllocString,
    errorCodesCtorArg: Vec<Double, Global>?,
    public var timestamp: RustAllocString?,
    public var traceId: RustAllocString?,
    public var correlationId: RustAllocString?,
    public var tsData: Value,
) {
    public var errorCodes: Vec<Double, Global>? = errorCodesCtorArg
        internal set

    public open fun clone(): OAuthErrorResponse = OAuthErrorResponse(error, errorDescription, errorCodes, timestamp, traceId, correlationId, tsData)

    override fun toString(): String = "OAuthErrorResponse(error=$error, errorDescription=$errorDescription, errorCodes=$errorCodes, timestamp=$timestamp, traceId=$traceId, correlationId=$correlationId, tsData=$tsData)"

    public companion object {
        public operator fun invoke(
            error: RustAllocString,
            errorDescription: RustAllocString,
            errorCodes: Vec<Double, Global>?,
            timestamp: RustAllocString?,
            traceId: RustAllocString?,
            correlationId: RustAllocString?,
            tsData: Value,
        ): OAuthErrorResponse = OAuthErrorResponse(
            error = error,
            errorDescription = errorDescription,
            errorCodesCtorArg = errorCodes,
            timestamp = timestamp,
            traceId = traceId,
            correlationId = correlationId,
            tsData = tsData,
        )
    }
}

public fun isErrorResponse(errorResponse: Value): Value =
    (run {
        val andL1 =
            Value.from(run {
                val andL = Value.from(errorResponse)
                if (isTrue(andL)) {
                    Value.from(Value.Bool(when (getValue(errorResponse, Value.Str("error"))) {
                        is Value.Str -> true
                        else -> false
                    }))
                } else {
                    andL
                }
            })
        if (isTrue(andL1)) {
            Value.from(Value.Bool(when (getValue(errorResponse, Value.Str("error_description"))) {
                is Value.Str -> true
                else -> false
            }))
        } else {
            andL1
        }
    })

/**
 * * The Error.name value of an CredentialUnavailable
 */
public val CREDENTIAL_UNAVAILABLE_ERROR_NAME: Value = Value.Str("CredentialUnavailableError")

public open class CredentialUnavailableError(
    public var name: Value,
    public var message: Value,
    public var stack: Value,
) {
    public open fun clone(): CredentialUnavailableError = CredentialUnavailableError(name, message, stack)

    override fun toString(): String = "CredentialUnavailableError(name=$name, message=$message, stack=$stack)"

    public open fun constructor(ctorArgs: List<Value>) {
        val message: Value = getArg(ctorArgs, 0, Value.Null)
        getArg(ctorArgs, 1, Value.Null)
        run {
            this.message = Value.from(message)
        }
        this.name = CREDENTIAL_UNAVAILABLE_ERROR_NAME
    }

    public companion object {
        public fun newInstance(args: List<Value>): CredentialUnavailableError {
            val instance = CredentialUnavailableError(name = Value.Null, message = Value.Null, stack = Value.Null)
            instance.constructor(args)
            return instance
        }

        public fun new(args: List<Value>): Value {
            val instance = CredentialUnavailableError.newInstance(args)
            val inv =
                { m: Value, a: Value ->
                    when (m.toJsString()) {
                        else -> Value.Null
                    }
                }
            val get =
                { k: Value ->
                    when (k.toJsString()) {
                        "name" -> instance.name.clone()
                        "message" -> instance.message.clone()
                        "stack" -> instance.stack.clone()
                        else -> Value.Null
                    }
                }
            val set =
                { k: Value, v: Value ->
                    when (k.toJsString()) {
                        "name" -> {
                            instance.name = v
                        }
                        "message" -> {
                            instance.message = v
                        }
                        "stack" -> {
                            instance.stack = v
                        }
                        else -> {}
                    }
                }
            return makeTsObject(instance, inv, get, set)
        }
    }
}

/**
 * * The Error.name value of an AuthenticationError
 */
public val AUTHENTICATION_ERROR_NAME: Value = Value.Str("AuthenticationError")

public open class AuthenticationError(
    public var statusCode: Value,
    public var errorResponse: Value,
    public var name: Value,
    public var message: Value,
    public var stack: Value,
) {
    public open fun clone(): AuthenticationError = AuthenticationError(statusCode, errorResponse, name, message, stack)

    override fun toString(): String = "AuthenticationError(statusCode=$statusCode, errorResponse=$errorResponse, name=$name, message=$message, stack=$stack)"

    public open fun constructor(ctorArgs: List<Value>) {
        val statusCode: Value = getArg(ctorArgs, 0, Value.Null)
        val errorBody: Value = getArg(ctorArgs, 1, Value.Null)
        getArg(ctorArgs, 2, Value.Null)
        var errorResponse: Value = Value.Null
        if (isTrue(isErrorResponse(errorBody))) {
            errorResponse = convertOAuthErrorResponseToErrorResponse(errorBody)
        } else if (
            when (errorBody) {
                is Value.Str -> true
                else -> false
            }
        ) {
            val tryResult =
                tsTry({
                    // Most error responses will contain JSON-formatted error details
                    // in the response body
                    var oauthErrorResponse: Value = jsonParse(errorBody)
                    errorResponse = convertOAuthErrorResponseToErrorResponse(oauthErrorResponse)
                })
            if (tryResult != null) {
                if (isEqual(statusCode, Value.Int(400L))) {
                    errorResponse = run {
                        val m165 = Value.mapNew()
                        setValue(m165, Value.Str("error"), Value.from(Value.Str("invalid_request")))
                        setValue(m165, Value.Str("errorDescription"), Value.from(Value.strFrom(RustAllocString.from("The service indicated that the request was invalid.\n\n$errorBody"))))
                        m165
                    }
                } else {
                    errorResponse = run {
                        val m168 = Value.mapNew()
                        setValue(m168, Value.Str("error"), Value.from(Value.Str("unknown_error")))
                        setValue(m168, Value.Str("errorDescription"), Value.from(Value.strFrom(RustAllocString.from("An unknown error has occurred. Response body:\n\n$errorBody"))))
                        m168
                    }
                }
            }
        } else {
            errorResponse = run {
                val m171 = Value.mapNew()
                setValue(m171, Value.Str("error"), Value.from(Value.Str("unknown_error")))
                setValue(m171, Value.Str("errorDescription"), Value.from(Value.Str("An unknown error occurred and no additional details are available.")))
                m171
            }
        }
        run {
            this.message = Value.from(Value.strFrom(RustAllocString.from((getValue(errorResponse, Value.Str("error"))).toString() + " Status code: " + statusCode + "\nMore details:\n" + (getValue(errorResponse, Value.Str("errorDescription"))) + ",")))
        }
        this.statusCode = statusCode
        this.errorResponse = errorResponse
        // Ensure that this type reports the correct name
        this.name = AUTHENTICATION_ERROR_NAME
    }

    public companion object {
        public fun newInstance(args: List<Value>): AuthenticationError {
            val instance = AuthenticationError(statusCode = Value.Null, errorResponse = Value.Null, name = Value.Null, message = Value.Null, stack = Value.Null)
            instance.constructor(args)
            return instance
        }

        public fun new(args: List<Value>): Value {
            val instance = AuthenticationError.newInstance(args)
            val inv =
                { m: Value, a: Value ->
                    when (m.toJsString()) {
                        else -> Value.Null
                    }
                }
            val get =
                { k: Value ->
                    when (k.toJsString()) {
                        "statusCode" -> instance.statusCode.clone()
                        "errorResponse" -> instance.errorResponse.clone()
                        "name" -> instance.name.clone()
                        "message" -> instance.message.clone()
                        "stack" -> instance.stack.clone()
                        else -> Value.Null
                    }
                }
            val set =
                { k: Value, v: Value ->
                    when (k.toJsString()) {
                        "statusCode" -> {
                            instance.statusCode = v
                        }
                        "errorResponse" -> {
                            instance.errorResponse = v
                        }
                        "name" -> {
                            instance.name = v
                        }
                        "message" -> {
                            instance.message = v
                        }
                        "stack" -> {
                            instance.stack = v
                        }
                        else -> {}
                    }
                }
            return makeTsObject(instance, inv, get, set)
        }
    }
}

/**
 * * The Error.name value of an AggregateAuthenticationError
 */
public val AGGREGATE_AUTHENTICATION_ERROR_NAME: Value = Value.Str("AggregateAuthenticationError")

public open class AggregateAuthenticationError(
    public var errors: Value,
    public var name: Value,
    public var message: Value,
    public var stack: Value,
) {
    public open fun clone(): AggregateAuthenticationError = AggregateAuthenticationError(errors, name, message, stack)

    override fun toString(): String = "AggregateAuthenticationError(errors=$errors, name=$name, message=$message, stack=$stack)"

    public open fun constructor(ctorArgs: List<Value>) {
        val errors: Value = getArg(ctorArgs, 0, Value.Null)
        val errorMessage: Value = getArg(ctorArgs, 1, Value.Null)
        val errorDetail: Value = join(errors, Value.Str("\n"))
        run {
            this.message = Value.from(Value.strFrom(RustAllocString.from("$errorMessage\n$errorDetail")))
        }
        this.errors = errors
        // Ensure that this type reports the correct name
        this.name = AGGREGATE_AUTHENTICATION_ERROR_NAME
    }

    public companion object {
        public fun newInstance(args: List<Value>): AggregateAuthenticationError {
            val instance = AggregateAuthenticationError(errors = Value.Null, name = Value.Null, message = Value.Null, stack = Value.Null)
            instance.constructor(args)
            return instance
        }

        public fun new(args: List<Value>): Value {
            val instance = AggregateAuthenticationError.newInstance(args)
            val inv =
                { m: Value, a: Value ->
                    when (m.toJsString()) {
                        else -> Value.Null
                    }
                }
            val get =
                { k: Value ->
                    when (k.toJsString()) {
                        "errors" -> instance.errors.clone()
                        "name" -> instance.name.clone()
                        "message" -> instance.message.clone()
                        "stack" -> instance.stack.clone()
                        else -> Value.Null
                    }
                }
            val set =
                { k: Value, v: Value ->
                    when (k.toJsString()) {
                        "errors" -> {
                            instance.errors = v
                        }
                        "name" -> {
                            instance.name = v
                        }
                        "message" -> {
                            instance.message = v
                        }
                        "stack" -> {
                            instance.stack = v
                        }
                        else -> {}
                    }
                }
            return makeTsObject(instance, inv, get, set)
        }
    }
}

public fun convertOAuthErrorResponseToErrorResponse(errorBody: Value): Value =
    run {
        val m172 = Value.mapNew()
        setValue(m172, Value.Str("error"), Value.from(getValue(errorBody, Value.Str("error"))))
        setValue(m172, Value.Str("errorDescription"), Value.from(getValue(errorBody, Value.Str("error_description"))))
        setValue(m172, Value.Str("correlationId"), Value.from(getValue(errorBody, Value.Str("correlation_id"))))
        setValue(m172, Value.Str("errorCodes"), Value.from(getValue(errorBody, Value.Str("error_codes"))))
        setValue(m172, Value.Str("timestamp"), Value.from(getValue(errorBody, Value.Str("timestamp"))))
        setValue(m172, Value.Str("traceId"), Value.from(getValue(errorBody, Value.Str("trace_id"))))
        m172
    }

/**
 * * Optional parameters to the (@link AuthenticationRequiredError)
 */
public open class AuthenticationRequiredErrorOptions internal constructor(
    scopesCtorArg: Vec<RustAllocString, Global>,
    public var getTokenOptions: Value,
    public var message: RustAllocString?,
    public var cause: Value,
) {
    public var scopes: Vec<RustAllocString, Global> = scopesCtorArg
        internal set

    public open fun clone(): AuthenticationRequiredErrorOptions = AuthenticationRequiredErrorOptions(scopes, getTokenOptions, message, cause)

    override fun toString(): String = "AuthenticationRequiredErrorOptions(scopes=$scopes, getTokenOptions=$getTokenOptions, message=$message, cause=$cause)"

    public companion object {
        public operator fun invoke(
            scopes: Vec<RustAllocString, Global>,
            getTokenOptions: Value,
            message: RustAllocString?,
            cause: Value,
        ): AuthenticationRequiredErrorOptions = AuthenticationRequiredErrorOptions(
            scopesCtorArg = scopes,
            getTokenOptions = getTokenOptions,
            message = message,
            cause = cause,
        )
    }
}

public open class AuthenticationRequiredError(
    public var scopes: Value,
    public var getTokenOptions: Value,
    public var name: Value,
    public var message: Value,
    public var stack: Value,
) {
    public open fun clone(): AuthenticationRequiredError = AuthenticationRequiredError(scopes, getTokenOptions, name, message, stack)

    override fun toString(): String = "AuthenticationRequiredError(scopes=$scopes, getTokenOptions=$getTokenOptions, name=$name, message=$message, stack=$stack)"

    public open fun constructor(ctorArgs: List<Value>) {
        val options: Value = getArg(ctorArgs, 0, Value.Null)
        run {
            this.message = Value.from(getValue(options, Value.Str("message")))
        }
        this.scopes = getValue(options, Value.Str("scopes"))
        this.getTokenOptions = getValue(options, Value.Str("getTokenOptions"))
        this.name = Value.Str("AuthenticationRequiredError")
    }

    public companion object {
        public fun newInstance(args: List<Value>): AuthenticationRequiredError {
            val instance = AuthenticationRequiredError(scopes = Value.Null, getTokenOptions = Value.Null, name = Value.Null, message = Value.Null, stack = Value.Null)
            instance.constructor(args)
            return instance
        }

        public fun new(args: List<Value>): Value {
            val instance = AuthenticationRequiredError.newInstance(args)
            val inv =
                { m: Value, a: Value ->
                    when (m.toJsString()) {
                        else -> Value.Null
                    }
                }
            val get =
                { k: Value ->
                    when (k.toJsString()) {
                        "scopes" -> instance.scopes.clone()
                        "getTokenOptions" -> instance.getTokenOptions.clone()
                        "name" -> instance.name.clone()
                        "message" -> instance.message.clone()
                        "stack" -> instance.stack.clone()
                        else -> Value.Null
                    }
                }
            val set =
                { k: Value, v: Value ->
                    when (k.toJsString()) {
                        "scopes" -> {
                            instance.scopes = v
                        }
                        "getTokenOptions" -> {
                            instance.getTokenOptions = v
                        }
                        "name" -> {
                            instance.name = v
                        }
                        "message" -> {
                            instance.message = v
                        }
                        "stack" -> {
                            instance.stack = v
                        }
                        else -> {}
                    }
                }
            return makeTsObject(instance, inv, get, set)
        }
    }
}
