// port-lint: source credentials/defaultAzureCredential.rs
package io.github.kotlinmania.azure.identity.credentials.defaultazurecredential

import io.github.kotlinmania.azure.identity.credentials.chainedtokencredential.ChainedTokenCredential
import io.github.kotlinmania.azure.identity.credentials.defaultazurecredentialfunctions.createDefaultAzureCliCredential
import io.github.kotlinmania.azure.identity.credentials.defaultazurecredentialfunctions.createDefaultAzureDeveloperCliCredential
import io.github.kotlinmania.azure.identity.credentials.defaultazurecredentialfunctions.createDefaultAzurePowershellCredential
import io.github.kotlinmania.azure.identity.credentials.defaultazurecredentialfunctions.createDefaultBrokerCredential
import io.github.kotlinmania.azure.identity.credentials.defaultazurecredentialfunctions.createDefaultEnvironmentCredential
import io.github.kotlinmania.azure.identity.credentials.defaultazurecredentialfunctions.createDefaultManagedIdentityCredential
import io.github.kotlinmania.azure.identity.credentials.defaultazurecredentialfunctions.createDefaultVisualStudioCodeCredential
import io.github.kotlinmania.azure.identity.credentials.defaultazurecredentialfunctions.createDefaultWorkloadIdentityCredential
import io.github.kotlinmania.azure.identity.util.logging.credentialLogger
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

public val LOGGER: Value = credentialLogger(Value.Str("DefaultAzureCredential"), Value.Null)

public open class UnavailableDefaultCredential(
    public var credentialUnavailableErrorMessage: Value,
    public var credentialName: Value,
) {
    public open fun clone(): UnavailableDefaultCredential = UnavailableDefaultCredential(credentialUnavailableErrorMessage, credentialName)

    override fun toString(): String = "UnavailableDefaultCredential(credentialUnavailableErrorMessage=$credentialUnavailableErrorMessage, credentialName=$credentialName)"

    public open fun constructor(ctorArgs: List<Value>) {
        val credentialName: Value = getArg(ctorArgs, 0, Value.Null)
        val message: Value = getArg(ctorArgs, 1, Value.Null)
        this.credentialName = credentialName
        this.credentialUnavailableErrorMessage = message
    }

    public open fun getToken(): Value {
        getValue(LOGGER, Value.Str("getToken")).info(Value.strFrom(RustAllocString.from("Skipping ${this.credentialName}, reason: ${this.credentialUnavailableErrorMessage}")))
        return Promise.resolve(Value.Null)
    }

    public companion object {
        public fun newInstance(args: List<Value>): UnavailableDefaultCredential {
            val instance = UnavailableDefaultCredential(credentialUnavailableErrorMessage = Value.Null, credentialName = Value.Null)
            instance.constructor(args)
            return instance
        }

        public fun new(args: List<Value>): Value {
            val instance = UnavailableDefaultCredential.newInstance(args)
            val inv =
                { m: Value, a: Value ->
                    when (m.toJsString()) {
                        "getToken" -> Value.from(instance.getToken())
                        else -> Value.Null
                    }
                }
            val get =
                { k: Value ->
                    when (k.toJsString()) {
                        "credentialUnavailableErrorMessage" -> instance.credentialUnavailableErrorMessage.clone()
                        "credentialName" -> instance.credentialName.clone()
                        else -> Value.Null
                    }
                }
            val set =
                { k: Value, v: Value ->
                    when (k.toJsString()) {
                        "credentialUnavailableErrorMessage" -> {
                            instance.credentialUnavailableErrorMessage = v
                        }
                        "credentialName" -> {
                            instance.credentialName = v
                        }
                        else -> {}
                    }
                }
            return makeTsObject(instance, inv, get, set)
        }
    }
}

public open class DefaultAzureCredential(
    public var superRef: Value,
) {
    public open fun clone(): DefaultAzureCredential = DefaultAzureCredential(superRef)

    override fun toString(): String = "DefaultAzureCredential(superRef=$superRef)"

    public open fun constructor(ctorArgs: List<Value>) {
        val options: Value = getArg(ctorArgs, 0, Value.Null)
        validateRequiredEnvVars(options)
        // If AZURE_TOKEN_CREDENTIALS is not set, use the default credential chain.
        var azureTokenCredentials: Value =
            (if (isTrue(getValue(process.env, Value.Str("AZURE_TOKEN_CREDENTIALS")))) {
                toLowerCase(trim(getValue(process.env, Value.Str("AZURE_TOKEN_CREDENTIALS"))))
            } else {
                Value.Null
            })
        var devCredentialFunctions: Value =
            Value.arrayFrom(listOf(
                Value.from({ a0: Value -> createDefaultVisualStudioCodeCredential(a0) }),
                Value.from({ a0: Value -> createDefaultAzureCliCredential(a0) }),
                Value.from({ a0: Value -> createDefaultAzurePowershellCredential(a0) }),
                Value.from({ a0: Value -> createDefaultAzureDeveloperCliCredential(a0) }),
                Value.from({ a0: Value -> createDefaultBrokerCredential(a0) }),
            ))
        val prodCredentialFunctions: Value = Value.arrayFrom(listOf(Value.from({ a0: Value -> createDefaultEnvironmentCredential(a0) }), Value.from({ a0: Value -> createDefaultWorkloadIdentityCredential(a0) }), Value.from({ a0: Value -> createDefaultManagedIdentityCredential(a0) })))
        var credentialFunctions: Value = Value.Null
        val validCredentialNames: Value = Value.Str("EnvironmentCredential, WorkloadIdentityCredential, ManagedIdentityCredential, VisualStudioCodeCredential, AzureCliCredential, AzurePowerShellCredential, AzureDeveloperCliCredential")
        // If AZURE_TOKEN_CREDENTIALS is set, use it to determine which credentials to use.
        // The value of AZURE_TOKEN_CREDENTIALS should be either "dev" or "prod" or any one of these credentials - (validCredentialNames).
        if (isTrue(azureTokenCredentials)) {
            run {
                val matchVal = (azureTokenCredentials)
                when {
                    matchVal == (Value.Str("dev")) -> {
                        credentialFunctions = devCredentialFunctions
                    }
                    matchVal == (Value.Str("prod")) -> {
                        credentialFunctions = prodCredentialFunctions
                    }
                    matchVal == (Value.Str("environmentcredential")) -> {
                        credentialFunctions = Value.arrayFrom(listOf(Value.from({ a0: Value -> createDefaultEnvironmentCredential(a0) })))
                    }
                    matchVal == (Value.Str("workloadidentitycredential")) -> {
                        credentialFunctions = Value.arrayFrom(listOf(Value.from({ a0: Value -> createDefaultWorkloadIdentityCredential(a0) })))
                    }
                    matchVal == (Value.Str("managedidentitycredential")) -> {
                        // Setting `sendProbeRequest` to false to ensure ManagedIdentityCredential behavior
                        // is consistent when used standalone in DAC chain or used directly.
                        credentialFunctions = Value.arrayFrom(listOf(Value.from({ createDefaultManagedIdentityCredential(run {
                            val m67 = Value.mapNew()
                            mergeObject(m67, (options))
                            setValue(m67, Value.Str("sendProbeRequest"), Value.from(Value.Bool(false)))
                            m67
                        }) })))
                    }
                    matchVal == (Value.Str("visualstudiocodecredential")) -> {
                        credentialFunctions = Value.arrayFrom(listOf(Value.from({ a0: Value -> createDefaultVisualStudioCodeCredential(a0) })))
                    }
                    matchVal == (Value.Str("azureclicredential")) -> {
                        credentialFunctions = Value.arrayFrom(listOf(Value.from({ a0: Value -> createDefaultAzureCliCredential(a0) })))
                    }
                    matchVal == (Value.Str("azurepowershellcredential")) -> {
                        credentialFunctions = Value.arrayFrom(listOf(Value.from({ a0: Value -> createDefaultAzurePowershellCredential(a0) })))
                    }
                    matchVal == (Value.Str("azuredeveloperclicredential")) -> {
                        credentialFunctions = Value.arrayFrom(listOf(Value.from({ a0: Value -> createDefaultAzureDeveloperCliCredential(a0) })))
                    }
                    else -> {
                        run {
                            // If AZURE_TOKEN_CREDENTIALS is set to an unsupported value, throw an error.
                            // This will prevent the creation of the DefaultAzureCredential.
                            val errorMessage: Value = Value.strFrom(RustAllocString.from("Invalid value for AZURE_TOKEN_CREDENTIALS = " + (getValue(process.env, Value.Str("AZURE_TOKEN_CREDENTIALS"))) + ". Valid values are 'prod' or 'dev' or any of these credentials - " + validCredentialNames + "."))
                            LOGGER.warning(errorMessage)
                            jsThrow(errorMessage)
                        }
                    }
                }
            }
        } else {
            // If AZURE_TOKEN_CREDENTIALS is not set, use the default credential chain.
            credentialFunctions = Value.arrayFrom(listOf(Value.from(prodCredentialFunctions), Value.from(devCredentialFunctions)))
        }
        // Errors from individual credentials should not be thrown in the DefaultAzureCredential constructor, instead throwing on getToken() which is handled by ChainedTokenCredential.
        // When adding new credentials to the default chain, consider:
        // 1. Making the constructor parameters required and explicit
        // 2. Validating any required parameters in the factory function
        // 3. Returning a UnavailableDefaultCredential from the factory function if a credential is unavailable for any reason
        var credentials: Value =
            credentialFunctions.map(
                closure@{ createCredentialFn: Value ->
                    var tryRet12: Value = Value.Null
                    var tryDidRet12: Boolean = false
                    val tryResult =
                        tsTry(closure1@{
                            tryRet12 = Value.from(createCredentialFn(coalesce(options, Value.mapNew())))
                            tryDidRet12 = true
                            return@closure1 Value.Null
                        })
                    if (tryResult != null) {
                        val tryErr = tryResult
                        val err: Value = tryErr.clone()
                        LOGGER.warning(Value.strFrom(RustAllocString.from("Skipped " + (getValue(createCredentialFn, Value.Str("name"))) + " because of an error creating the credential: " + err)))
                        return@closure Value.from(UnavailableDefaultCredential.new(listOf(Value.from(getValue(createCredentialFn, Value.Str("name"))), Value.from(getValue(err, Value.Str("message"))))))
                    }
                    if (tryDidRet12) {
                        return@closure tryRet12
                    }
                },
            )
        run {
            this.superRef = ChainedTokenCredential.new(listOf(Value.from(credentials)))
        }
    }

    public companion object {
        public fun newInstance(args: List<Value>): DefaultAzureCredential {
            val instance = DefaultAzureCredential(superRef = Value.Null)
            instance.constructor(args)
            return instance
        }

        public fun new(args: List<Value>): Value {
            val instance = DefaultAzureCredential.newInstance(args)
            val inv =
                { m: Value, a: Value ->
                    when (m.toJsString()) {
                        else -> invokeMethodArr(instance.superRef, m, a)
                    }
                }
            val get =
                { k: Value ->
                    when (k.toJsString()) {
                        else -> getValue(instance.superRef, k)
                    }
                }
            val set =
                { k: Value, v: Value ->
                    when (k.toJsString()) {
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

/**
 * * This function checks that all environment variables in `options.requiredEnvVars` are set and non-empty.
 * * If any are missing or empty, it throws an error.
 */
public fun validateRequiredEnvVars(options: Value) {
    if (isTrue(getValue(options, Value.Str("requiredEnvVars")))) {
        var requiredVars: Value =
            (if (
                when (getValue(options, Value.Str("requiredEnvVars"))) {
                    is Value.Array -> true
                    else -> false
                }
            ) {
                getValue(options, Value.Str("requiredEnvVars"))
            } else {
                Value.arrayFrom(listOf(Value.from(getValue(options, Value.Str("requiredEnvVars")))))
            })
        val missing: Value = requiredVars.filter({ envVar: Value -> !isTrue(getValue(process.env, envVar)) })
        if (isGreaterThan(Value.Int(missing.len().toLong()), Value.Int(0L))) {
            var errorMessage: Value =
                Value.strFrom(RustAllocString.from("Required environment " + ((if (isEqual(Value.Int(missing.len().toLong()), Value.Int(1L))) {
                    Value.Str("variable")
                } else {
                    Value.Str("variables")
                })) + " '" + (join(missing, Value.Str(", "))) + "' for DefaultAzureCredential " + ((if (isEqual(Value.Int(missing.len().toLong()), Value.Int(1L))) {
                    Value.Str("is")
                } else {
                    Value.Str("are")
                })) + " not set or empty."))
            LOGGER.warning(errorMessage)
            jsThrow(errorMessage)
        }
    }
}
