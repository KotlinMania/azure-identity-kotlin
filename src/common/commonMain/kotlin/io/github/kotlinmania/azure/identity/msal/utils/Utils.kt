// port-lint: source msal/utils.rs
package io.github.kotlinmania.azure.identity.msal.utils

import io.github.kotlinmania.azure.identity.constants.DEFAULT_AUTHORITY
import io.github.kotlinmania.azure.identity.constants.DEFAULT_AUTHORITY_HOST
import io.github.kotlinmania.azure.identity.constants.DEFAULT_TENANT_ID
import io.github.kotlinmania.azure.identity.errors.AuthenticationRequiredError
import io.github.kotlinmania.azure.identity.errors.CredentialUnavailableError
import io.github.kotlinmania.azure.identity.util.logging.credentialLogger
import io.github.kotlinmania.azure.identity.util.logging.formatError
import io.github.kotlinmania.msal.common.logger.logger.LOG_LEVEL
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

public open class ILoggerCallback(
    public var tsData: Value,
) {
    public open fun clone(): ILoggerCallback = ILoggerCallback(tsData)

    override fun toString(): String = "ILoggerCallback(tsData=$tsData)"

    public companion object
}

public val LOGGER: Value = credentialLogger(Value.Str("IdentityUtils"), Value.Null)

/**
 * * Latest AuthenticationRecord version
 */
public val LATEST_AUTHENTICATION_RECORD_VERSION: Value = Value.Str("1.0")

/**
 * * Ensures the validity of the MSAL token
 * * @internal
 */
public fun ensureValidMsalToken(scopes: Value, msalToken: Value, getTokenOptions: Value) {
    var error: Value =
        Value.from(closure@{ message: Value ->
            getValue(LOGGER, Value.Str("getToken")).info(message)
            return@closure Value.from(Value.from(AuthenticationRequiredError.new(listOf(Value.from(run {
                val m293 = Value.mapNew()
                setValue(m293, Value.Str("scopes"), Value.from((if (
                    when (scopes) {
                        is Value.Array -> true
                        else -> false
                    }
                ) {
                    scopes.clone()
                } else {
                    Value.arrayFrom(listOf(Value.from(scopes)))
                })))
                setValue(m293, Value.Str("getTokenOptions"), Value.from(getTokenOptions.clone()))
                setValue(m293, Value.Str("message"), Value.from(message.clone()))
                m293
            })))))
        })
    if (!isTrue(msalToken)) {
        jsThrow(error(Value.Str("No response")))
    }
    if (!isTrue(getValue(msalToken, Value.Str("expiresOn")))) {
        jsThrow(error(Value.Str("Response had no \"expiresOn\" property.")))
    }
    if (!isTrue(getValue(msalToken, Value.Str("accessToken")))) {
        jsThrow(error(Value.Str("Response had no \"accessToken\" property.")))
    }
}

/**
 * * Generates a valid authority by combining a host with a tenantId.
 * * @internal
 */
public fun getAuthority(tenantId: Value, host: Value): Value {
    var host1 = host
    if (!isTrue(host1)) {
        host1 = DEFAULT_AUTHORITY_HOST.clone()
    }
    if (isTrue(Value.regexNew(listOf(Value.from(Value.strFrom(RustAllocString.from("$tenantId/?\$"))))).test(host1))) {
        return host1
    }
    if (isTrue((endsWith(host1, Value.Str("/"))))) {
        return add(host1, tenantId)
    } else {
        return Value.strFrom(RustAllocString.from("$host1/$tenantId"))
    }
    return Value.Null
}

/**
 * * Generates the known authorities.
 * * If the Tenant Id is `adfs`, the authority can't be validated since the format won't match the expected one.
 * * For that reason, we have to force MSAL to disable validating the authority
 * * by sending it within the known authorities in the MSAL configuration.
 * * @internal
 */
public fun getKnownAuthorities(tenantId: Value, authorityHost: Value, disableInstanceDiscovery: Value): Value {
    if (isTrue((isEqual(tenantId, Value.Str("adfs")) && isTrue(authorityHost))) || disableInstanceDiscovery.asBool() == true) {
        return Value.arrayFrom(listOf(Value.from(authorityHost)))
    }
    return Value.arrayNew()
}

/**
 * * Generates a logger that can be passed to the MSAL clients.
 * * @param credLogger - The logger of the credential.
 * * @internal
 */
public fun defaultLoggerCallback(credLogger: Value, platform: Value): Value {
    var platform1 = platform
    if (isNull(platform1)) {
        platform1 = Value.from((if (isTrue(isNodeLike)) {
            Value.Str("Node")
        } else {
            Value.Str("Browser")
        }))
    }
    return Value.from(closure1@{ level: Value, message: Value, containsPii: Value ->
        if (containsPii.asBool() == true) {
            return@closure1
        }
        run {
            val matchVal = (level)
            when {
                matchVal == (getValue(LOG_LEVEL, Value.Str("Error"))) -> {
                    credLogger.info(Value.strFrom(RustAllocString.from("MSAL $platform1 V2 error: $message")))
                    return@closure1
                }
                matchVal == (getValue(LOG_LEVEL, Value.Str("Info"))) -> {
                    credLogger.info(Value.strFrom(RustAllocString.from("MSAL $platform1 V2 info message: $message")))
                    return@closure1
                }
                matchVal == (getValue(LOG_LEVEL, Value.Str("Verbose"))) -> {
                    credLogger.info(Value.strFrom(RustAllocString.from("MSAL $platform1 V2 verbose message: $message")))
                    return@closure1
                }
                matchVal == (getValue(LOG_LEVEL, Value.Str("Warning"))) -> {
                    credLogger.info(Value.strFrom(RustAllocString.from("MSAL $platform1 V2 warning: $message")))
                    return@closure1
                }
                else -> {}
            }
        }
    })
}

/**
 * * @internal
 */
public fun getMSALLogLevel(logLevel: Value): Value {
    run {
        val matchVal = (logLevel)
        when {
            matchVal == (Value.Str("error")) -> {
                return getValue(LOG_LEVEL, Value.Str("Error"))
            }
            matchVal == (Value.Str("info")) -> {
                return getValue(LOG_LEVEL, Value.Str("Info"))
            }
            matchVal == (Value.Str("verbose")) -> {
                return getValue(LOG_LEVEL, Value.Str("Verbose"))
            }
            matchVal == (Value.Str("warning")) -> {
                return getValue(LOG_LEVEL, Value.Str("Warning"))
            }
            else -> {
                return getValue(LOG_LEVEL, Value.Str("Info"))
            }
        }
    }
    return Value.Null
}

/**
 * * Wraps core-util's randomUUID in order to allow for mocking in tests.
 * * This prepares the library for the upcoming core-util update to ESM.
 * *
 * * @internal
 * * @returns A string containing a random UUID
 */
public fun randomUUID(): Value = coreRandomUUID()

/**
 * * Handles MSAL errors.
 */
public fun handleMsalError(scopes: Value, error: Value, getTokenOptions: Value): Value {
    if (isEqual(getValue(error, Value.Str("name")), Value.Str("AuthError")) || isEqual(getValue(error, Value.Str("name")), Value.Str("ClientAuthError")) || isEqual(getValue(error, Value.Str("name")), Value.Str("BrowserAuthError"))) {
        val msalError: Value = error.clone()
        run {
            val matchVal = (getValue(msalError, Value.Str("errorCode")))
            when {
                matchVal == (Value.Str("endpoints_resolution_error")) -> {
                    LOGGER.info(formatError(scopes, getValue(error, Value.Str("message"))))
                    return Value.from(Value.from(CredentialUnavailableError.new(listOf(Value.from(getValue(error, Value.Str("message")))))))
                }
                matchVal == (Value.Str("device_code_polling_cancelled")) -> {
                    return Value.from(Value.from(AbortError.new(listOf(Value.from(Value.Str("The authentication has been aborted by the caller."))))))
                }
                matchVal == (Value.Str("consent_required")) -> {}
                matchVal == (Value.Str("interaction_required")) -> {}
                matchVal == (Value.Str("login_required")) -> {
                    LOGGER.info(formatError(scopes, Value.strFrom(RustAllocString.from("Authentication returned errorCode " + (getValue(msalError, Value.Str("errorCode")))))))
                }
                else -> {
                    LOGGER.info(formatError(scopes, Value.strFrom(RustAllocString.from("Failed to acquire token: " + (getValue(error, Value.Str("message")))))))
                }
            }
        }
    }
    if (isEqual(getValue(error, Value.Str("name")), Value.Str("ClientConfigurationError")) || isEqual(getValue(error, Value.Str("name")), Value.Str("BrowserConfigurationAuthError")) || isEqual(getValue(error, Value.Str("name")), Value.Str("AbortError")) || isEqual(getValue(error, Value.Str("name")), Value.Str("AuthenticationError"))) {
        return error
    }
    if (isEqual(getValue(error, Value.Str("name")), Value.Str("NativeAuthError"))) {
        LOGGER.info(formatError(scopes, Value.strFrom(RustAllocString.from("Error from the native broker: " + (getValue(error, Value.Str("message"))) + " with status code: " + (getValue(error, Value.Str("statusCode")))))))
        return error
    }
    return Value.from(Value.from(AuthenticationRequiredError.new(listOf(Value.from(run {
        val m294 = Value.mapNew()
        setValue(m294, Value.Str("scopes"), Value.from(scopes.clone()))
        setValue(m294, Value.Str("getTokenOptions"), Value.from(getTokenOptions.clone()))
        setValue(m294, Value.Str("message"), Value.from(getValue(error, Value.Str("message"))))
        setValue(m294, Value.Str("cause"), Value.from(error.clone()))
        m294
    })))))
}

// transformations
public fun publicToMsal(account: Value): Value =
    run {
        val m295 = Value.mapNew()
        setValue(m295, Value.Str("localAccountId"), Value.from(getValue(account, Value.Str("homeAccountId"))))
        setValue(m295, Value.Str("environment"), Value.from(getValue(account, Value.Str("authority"))))
        setValue(m295, Value.Str("username"), Value.from(getValue(account, Value.Str("username"))))
        setValue(m295, Value.Str("homeAccountId"), Value.from(getValue(account, Value.Str("homeAccountId"))))
        setValue(m295, Value.Str("tenantId"), Value.from(getValue(account, Value.Str("tenantId"))))
        m295
    }

public fun msalToPublic(clientId: Value, account: Value): Value {
    var record: Value = run {
        val m296 = Value.mapNew()
        setValue(m296, Value.Str("authority"), Value.from(coalesce(getValue(account, Value.Str("environment")), DEFAULT_AUTHORITY)))
        setValue(m296, Value.Str("homeAccountId"), Value.from(getValue(account, Value.Str("homeAccountId"))))
        setValue(m296, Value.Str("tenantId"), Value.from(run {
            val orL = Value.from(getValue(account, Value.Str("tenantId")))
            if (isTrue(orL)) {
                orL
            } else {
                Value.from(DEFAULT_TENANT_ID)
            }
        }))
        setValue(m296, Value.Str("username"), Value.from(getValue(account, Value.Str("username"))))
        setValue(m296, Value.Str("clientId"), Value.from(clientId.clone()))
        setValue(m296, Value.Str("version"), Value.from(LATEST_AUTHENTICATION_RECORD_VERSION.clone()))
        m296
    }
    return Value.Map(record)
}

/**
 * * Serializes an `AuthenticationRecord` into a string.
 * *
 * * The output of a serialized authentication record will contain the following properties:
 * *
 * * - "authority"
 * * - "homeAccountId"
 * * - "clientId"
 * * - "tenantId"
 * * - "username"
 * * - "version"
 * *
 * * To later convert this string to a serialized `AuthenticationRecord`, please use the exported function `deserializeAuthenticationRecord()`.
 */
public fun serializeAuthenticationRecord(record: Value): Value = jsonStringify(record)

/**
 * * Deserializes a previously serialized authentication record from a string into an object.
 * *
 * * The input string must contain the following properties:
 * *
 * * - "authority"
 * * - "homeAccountId"
 * * - "clientId"
 * * - "tenantId"
 * * - "username"
 * * - "version"
 * *
 * * If the version we receive is unsupported, an error will be thrown.
 * *
 * * At the moment, the only available version is: "1.0", which is always set when the authentication record is serialized.
 * *
 * * @param serializedRecord - Authentication record previously serialized into string.
 * * @returns AuthenticationRecord.
 */
public fun deserializeAuthenticationRecord(serializedRecord: Value): Value {
    val parsed: Value = jsonParse(serializedRecord)
    if (isTrue(getValue(parsed, Value.Str("version"))) && !isEqual(getValue(parsed, Value.Str("version")), LATEST_AUTHENTICATION_RECORD_VERSION)) {
        jsThrow(Error(Value.Str("Unsupported AuthenticationRecord version")))
    }
    return parsed
}
