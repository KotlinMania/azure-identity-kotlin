// port-lint: source credentials/chainedTokenCredential.rs
package io.github.kotlinmania.azure.identity.credentials.chainedtokencredential

import io.github.kotlinmania.azure.identity.errors.AggregateAuthenticationError
import io.github.kotlinmania.azure.identity.errors.CredentialUnavailableError
import io.github.kotlinmania.azure.identity.util.logging.credentialLogger
import io.github.kotlinmania.azure.identity.util.logging.formatError
import io.github.kotlinmania.azure.identity.util.logging.formatSuccess
import io.github.kotlinmania.azure.identity.util.tracing.TRACING_CLIENT
import io.github.kotlinmania.rustlang.alloc.string.RustAllocString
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
 * * @internal
 */
public val LOGGER: Value = credentialLogger(Value.Str("ChainedTokenCredential"), Value.Null)

public open class ChainedTokenCredential(
    public var sources: Value,
) {
    public open fun clone(): ChainedTokenCredential = ChainedTokenCredential(sources)

    override fun toString(): String = "ChainedTokenCredential(sources=$sources)"

    public open fun constructor(ctorArgs: List<Value>) {
        var sources: Value =
            Value.arrayFrom(if (ctorArgs.size > 0) {
                ((ctorArgs).subList(0, (ctorArgs).size))
            } else {
                listOf()
            })
        this.sources = sources
    }

    /**
     * * Returns the first access token returned by one of the chained
     * * `TokenCredential` implementations.  Throws an (@link AggregateAuthenticationError)
     * * when one or more credentials throws an (@link AuthenticationError) and
     * * no credentials have returned an access token.
     * *
     * * This method is called automatically by Azure SDK client libraries. You may call this method
     * * directly, but you must also handle token caching and token refreshing.
     * *
     * * @param scopes - The list of scopes for which the token will have access.
     * * @param options - The options used to configure any requests this
     * *                `TokenCredential` implementation might make.
     */
    public open fun getToken(scopes: Value, options: Value): Value {
        var options1 = options
        if (isNull(options1)) {
            options1 = Value.from(Value.mapNew())
        }
        val objDestr50: Value = this.getTokenInternal(scopes, options1)
        val token: Value = getValue(objDestr50, Value.Str("token"))
        return token
    }

    public open fun getTokenInternal(scopes: Value, options: Value): Value {
        var options1 = options
        if (isNull(options1)) {
            options1 = Value.from(Value.mapNew())
        }
        var token: Value = Value.Null
        var successfulCredential: Value = Value.Null
        val errors: Value = Value.arrayNew()
        return Value.from(invokeMethod((TRACING_CLIENT), "withSpan", listOf(Value.from(Value.Str("ChainedTokenCredential.getToken")), Value.from(options1), Value.from(Value.from(closure@{ updatedOptions: Value ->
            run {
                var i: Value = Value.Int(0L)
                var forFirst0: Boolean = true
                while (run {
                    if (!forFirst0) {
                        i = add(i, Value.Int(1L))
                    }
                    forFirst0 = false
                    isLessThan(i, Value.Int(this.sources.len().toLong())) && (token == Value.Null)
                }) {
                    val tryResult =
                        tsTry({
                            token = invokeMethod((getValue(this.sources, i)), "getToken", listOf(Value.from(scopes), Value.from(updatedOptions)))
                            successfulCredential = getValue((this.sources), (i))
                        })
                    if (tryResult != null) {
                        val tryErr = tryResult
                        val err: Value = tryErr.clone()
                        if (isEqual(getValue(err, Value.Str("name")), Value.Str("CredentialUnavailableError")) || isEqual(getValue(err, Value.Str("name")), Value.Str("AuthenticationRequiredError"))) {
                            appendToArray(errors, err.clone())
                        } else {
                            getValue(LOGGER, Value.Str("getToken")).info(formatError(scopes, err))
                            jsThrow(err)
                        }
                    }
                }
            }
            if (!isTrue(token) && isGreaterThan(Value.Int(errors.len().toLong()), Value.Int(0L))) {
                val err1 = Value.from(AggregateAuthenticationError.new(listOf(Value.from(errors), Value.from(Value.Str("ChainedTokenCredential authentication failed.")))))
                getValue(LOGGER, Value.Str("getToken")).info(formatError(scopes, err1))
                jsThrow(err1)
            }
            getValue(LOGGER, Value.Str("getToken")).info(Value.strFrom(RustAllocString.from("Result for " + (getValue(getValue(successfulCredential, Value.Str("constructor")), Value.Str("name"))) + ": " + (formatSuccess(scopes)))))
            if ((token == Value.Null)) {
                jsThrow(Value.from(CredentialUnavailableError.new(listOf(Value.from(Value.Str("Failed to retrieve a valid token"))))))
            }
            return@closure run {
                val m51 = Value.mapNew()
                setValue(m51, Value.Str("token"), Value.from(token.clone()))
                setValue(m51, Value.Str("successfulCredential"), Value.from(successfulCredential.clone()))
                m51
            }
        })))))
    }

    public companion object {
        public fun newInstance(args: List<Value>): ChainedTokenCredential {
            val instance = ChainedTokenCredential(sources = Value.arrayNew())
            instance.constructor(args)
            return instance
        }

        public fun new(args: List<Value>): Value {
            val instance = ChainedTokenCredential.newInstance(args)
            val inv =
                { m: Value, a: Value ->
                    when (m.toJsString()) {
                        "getToken" -> Value.from(instance.getToken(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        "getTokenInternal" -> Value.from(instance.getTokenInternal(getValue(a, Value.Int(0L)), getValue(a, Value.Int(1L))))
                        else -> Value.Null
                    }
                }
            val get =
                { k: Value ->
                    when (k.toJsString()) {
                        "_sources" -> instance.sources.clone()
                        else -> Value.Null
                    }
                }
            val set =
                { k: Value, v: Value ->
                    when (k.toJsString()) {
                        "_sources" -> {
                            instance.sources = v
                        }
                        else -> {}
                    }
                }
            return makeTsObject(instance, inv, get, set)
        }
    }
}
