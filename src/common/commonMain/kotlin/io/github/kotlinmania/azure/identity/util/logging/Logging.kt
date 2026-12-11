// port-lint: source util/logging.rs
package io.github.kotlinmania.azure.identity.util.logging

import io.github.kotlinmania.rustlang.alloc.alloc.Global
import io.github.kotlinmania.rustlang.alloc.string.RustAllocString
import io.github.kotlinmania.rustlang.alloc.vec.Vec
import io.github.kotlinmania.rustlang.core.clone.clone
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

/**
 * * The AzureLogger used for all clients within the identity package
 */
public val LOGGER: Value = createClientLogger(Value.Str("identity"))

public open class EnvironmentAccumulator internal constructor(
    missingCtorArg: Vec<RustAllocString, Global>,
    assignedCtorArg: Vec<RustAllocString, Global>,
    public var tsData: Value,
) {
    public var missing: Vec<RustAllocString, Global> = missingCtorArg
        internal set

    public var assigned: Vec<RustAllocString, Global> = assignedCtorArg
        internal set

    public open fun clone(): EnvironmentAccumulator = EnvironmentAccumulator(missing, assigned, tsData)

    override fun toString(): String = "EnvironmentAccumulator(missing=$missing, assigned=$assigned, tsData=$tsData)"

    public companion object {
        public operator fun invoke(
            missing: Vec<RustAllocString, Global>,
            assigned: Vec<RustAllocString, Global>,
            tsData: Value,
        ): EnvironmentAccumulator = EnvironmentAccumulator(
            missingCtorArg = missing,
            assignedCtorArg = assigned,
            tsData = tsData,
        )
    }
}

/**
 * * Separates a list of environment variable names into a plain object with two arrays: an array of missing environment variables and another array with assigned environment variables.
 * * @param supportedEnvVars - List of environment variable names
 */
public fun processEnvVars(supportedEnvVars: Value): Value {
    return invokeMethod((supportedEnvVars), "reduce", listOf(Value.from(Value.from(closure@{ acc: Value, envVariable: Value ->
        if (isTrue(getValue(process.env, envVariable))) {
            appendToArray(getValue(acc, Value.Str("assigned")), envVariable)
        } else {
            appendToArray(getValue(acc, Value.Str("missing")), envVariable)
        }
        return@closure acc
    })), Value.from(run {
        val m310 = Value.mapNew()
        setValue(m310, Value.Str("missing"), Value.from(Value.arrayNew()))
        setValue(m310, Value.Str("assigned"), Value.from(Value.arrayNew()))
        m310
    })))
}

/**
 * * Based on a given list of environment variable names,
 * * logs the environment variables currently assigned during the usage of a credential that goes by the given name.
 * * @param credentialName - Name of the credential in use
 * * @param supportedEnvVars - List of environment variables supported by that credential
 */
public fun logEnvVars(credentialName: Value, supportedEnvVars: Value) {
    val objDestr311: Value = processEnvVars(supportedEnvVars)
    val assigned: Value = getValue(objDestr311, Value.Str("assigned"))
    LOGGER.info(Value.strFrom(RustAllocString.from((credentialName).toString() + " => Found the following environment variables: " + (join(assigned, Value.Str(", "))))))
}

/**
 * * Formatting the success event on the credentials
 */
public fun formatSuccess(scope: Value): Value =
    Value.strFrom(RustAllocString.from("SUCCESS. Scopes: " + ((if (
        when (scope) {
            is Value.Array -> true
            else -> false
        }
    ) {
        join(scope, Value.Str(", "))
    } else {
        scope.clone()
    })) + "."))

/**
 * * Formatting the success event on the credentials
 */
public fun formatError(scope: Value, error: Value): Value {
    var message: Value = Value.Str("ERROR.")
    if (isTrue(Value.Int(scope.len().toLong()))) {
        message = add(message, Value.strFrom(RustAllocString.from(" Scopes: " + ((if (
            when (scope) {
                is Value.Array -> true
                else -> false
            }
        ) {
            join(scope, Value.Str(", "))
        } else {
            scope.clone()
        })) + ".")))
    }
    return Value.strFrom(RustAllocString.from((message).toString() + " Error message: " + ((if (
        when (error) {
            is Value.Str -> true
            else -> false
        }
    ) {
        error.clone()
    } else {
        getValue(error, Value.Str("message"))
    })) + "."))
}

/**
 * * A CredentialLoggerInstance is a logger properly formatted to work in a credential's constructor, and its methods.
 */
public open class CredentialLoggerInstance(
    public var title: RustAllocString,
    public var fullTitle: RustAllocString,
    public var tsData: Value,
) {
    public open fun clone(): CredentialLoggerInstance = CredentialLoggerInstance(title, fullTitle, tsData)

    override fun toString(): String = "CredentialLoggerInstance(title=$title, fullTitle=$fullTitle, tsData=$tsData)"

    public companion object
}

public interface CredentialLoggerInstanceMethods {
    public fun info(message: RustAllocString)

    public fun warning(message: RustAllocString)

    public fun verbose(message: RustAllocString)

    public fun error(err: RustAllocString)
}

/**
 * * Generates a CredentialLoggerInstance.
 * *
 * * It logs with the format:
 * *
 * *   `[title] -> [message]`
 * *
 */
public fun credentialLoggerInstance(title: Value, parent: Value, log: Value): Value {
    var log1 = log
    if (isNull(log1)) {
        log1 = Value.from(LOGGER)
    }
    var info: Value = Value.Null
    var warning: Value = Value.Null
    var verbose: Value = Value.Null
    var error: Value = Value.Null
    var fullTitle: Value =
        (if (isTrue(parent)) {
            Value.strFrom(RustAllocString.from((getValue(parent, Value.Str("fullTitle"))).toString() + " " + title))
        } else {
            title.clone()
        })
    info = Value.from({ message: Value ->
        log1.info(Value.strFrom(RustAllocString.from("$fullTitle =>")), message)
    })
    warning = Value.from({ message: Value ->
        log1.warning(Value.strFrom(RustAllocString.from("$fullTitle =>")), message)
    })
    verbose = Value.from({ message: Value ->
        log1.verbose(Value.strFrom(RustAllocString.from("$fullTitle =>")), message)
    })
    error = Value.from({ message: Value ->
        log1.error(Value.strFrom(RustAllocString.from("$fullTitle =>")), message)
    })
    return run {
        val m312 = Value.mapNew()
        setValue(m312, Value.Str("title"), Value.from(title.clone()))
        setValue(m312, Value.Str("fullTitle"), Value.from(fullTitle.clone()))
        setValue(m312, Value.Str("info"), Value.from(info.clone()))
        setValue(m312, Value.Str("warning"), Value.from(warning.clone()))
        setValue(m312, Value.Str("verbose"), Value.from(verbose.clone()))
        setValue(m312, Value.Str("error"), Value.from(error.clone()))
        m312
    }
}

/**
 * * A CredentialLogger is a logger declared at the credential's constructor, and used at any point in the credential.
 * * It has all the properties of a CredentialLoggerInstance, plus other logger instances, one per method.
 */
public open class CredentialLogger(
    public var parent: Value,
    public var getToken: CredentialLoggerInstance,
) {
    public open fun clone(): CredentialLogger = CredentialLogger(parent, getToken)

    override fun toString(): String = "CredentialLogger(parent=$parent, getToken=$getToken)"

    public companion object
}

/**
 * * Generates a CredentialLogger, which is a logger declared at the credential's constructor, and used at any point in the credential.
 * * It has all the properties of a CredentialLoggerInstance, plus other logger instances, one per method.
 * *
 * * It logs with the format:
 * *
 * *   `[title] -> [message]`
 * *   `[title] -> getToken() -> [message]`
 * *
 */
public fun credentialLogger(title: Value, log: Value): Value {
    var log1 = log
    if (isNull(log1)) {
        log1 = Value.from(LOGGER)
    }
    val credLogger: Value = credentialLoggerInstance(title, Value.Null, log1)
    return run {
        val m313 = Value.mapNew()
        mergeObject(m313, (credLogger))
        setValue(m313, Value.Str("parent"), Value.from(log1.clone()))
        setValue(m313, Value.Str("getToken"), Value.from(credentialLoggerInstance(Value.Str("=> getToken()"), credLogger, log1)))
        m313
    }
}
